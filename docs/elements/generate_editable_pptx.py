from pathlib import Path
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE, MSO_CONNECTOR
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR

OUT = Path(__file__).resolve().parent.parent / 'java-presentation-slides.pptx'

prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)
blank = prs.slide_layouts[6]


def rgb(h):
    h = h.lstrip('#')
    return RGBColor(int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16))

NAVY = '0F172A'
BLUE = '2563EB'
DARKBLUE = '1E3A8A'
LIGHTBLUE = 'EFF6FF'
BORDER = 'DBE4EF'
TEXT = '0F172A'
MUTED = '64748B'
GREEN = '059669'
LIGHTGREEN = 'ECFDF5'
PURPLE = '7C3AED'
LIGHTPURPLE = 'F5F3FF'
ORANGE = 'D97706'
LIGHTORANGE = 'FFF7ED'
RED = 'DC2626'
LIGHTRED = 'FEF2F2'
WHITE = 'FFFFFF'
SLATE = '475569'


def set_bg(slide, color):
    bg = slide.background
    bg.fill.solid()
    bg.fill.fore_color.rgb = rgb(color)


def add_shape(slide, shape_type, x, y, w, h, fill=WHITE, line=BORDER, radius=True):
    shp = slide.shapes.add_shape(shape_type, Inches(x), Inches(y), Inches(w), Inches(h))
    shp.fill.solid()
    shp.fill.fore_color.rgb = rgb(fill)
    shp.line.color.rgb = rgb(line)
    shp.line.width = Pt(1)
    return shp


def set_text(shape, text, size=12, color=TEXT, bold=False, font='Arial', align=PP_ALIGN.LEFT,
             valign=MSO_ANCHOR.TOP, margin=0.10, line_spacing=1.0):
    tf = shape.text_frame
    tf.clear()
    tf.word_wrap = True
    tf.margin_left = Inches(margin)
    tf.margin_right = Inches(margin)
    tf.margin_top = Inches(margin)
    tf.margin_bottom = Inches(margin)
    tf.vertical_anchor = valign
    lines = str(text).split('\n')
    for idx, line in enumerate(lines):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.alignment = align
        p.line_spacing = line_spacing
        p.space_after = Pt(0)
        run = p.add_run()
        run.text = line
        run.font.name = font
        run.font.size = Pt(size)
        run.font.bold = bold
        run.font.color.rgb = rgb(color)
    return shape


def add_text(slide, x, y, w, h, text, size=12, color=TEXT, bold=False, font='Arial',
             align=PP_ALIGN.LEFT, valign=MSO_ANCHOR.TOP, margin=0.02):
    shp = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    return set_text(shp, text, size, color, bold, font, align, valign, margin)


def add_card(slide, x, y, w, h, title, body='', fill=WHITE, line=BORDER, title_color=DARKBLUE,
             body_size=10.5, title_size=12):
    shp = add_shape(slide, MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, h, fill, line)
    tf = shp.text_frame
    tf.clear()
    tf.word_wrap = True
    tf.margin_left = Inches(0.13)
    tf.margin_right = Inches(0.13)
    tf.margin_top = Inches(0.10)
    tf.margin_bottom = Inches(0.08)
    p = tf.paragraphs[0]
    r = p.add_run(); r.text = title
    r.font.name = 'Arial'; r.font.size = Pt(title_size); r.font.bold = True; r.font.color.rgb = rgb(title_color)
    if body:
        for line_txt in body.split('\n'):
            p = tf.add_paragraph()
            p.space_before = Pt(2); p.space_after = Pt(0)
            r = p.add_run(); r.text = line_txt
            r.font.name = 'Arial'; r.font.size = Pt(body_size); r.font.color.rgb = rgb(TEXT)
    return shp


def add_code(slide, x, y, w, h, label, code, font_size=8.6):
    if label:
        add_text(slide, x, y, w, 0.18, label, size=8.5, color=DARKBLUE, bold=True, font='Menlo')
        y += 0.22; h -= 0.22
    shp = add_shape(slide, MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, h, NAVY, NAVY)
    return set_text(shp, code.strip(), size=font_size, color='E2E8F0', font='Menlo', margin=0.12, line_spacing=0.9)


def add_badge(slide, speaker, dark=False):
    fill = '334A75' if dark else 'DBEAFE'
    line = '5570A5' if dark else 'BFDBFE'
    color = WHITE if dark else DARKBLUE
    shp = add_shape(slide, MSO_SHAPE.ROUNDED_RECTANGLE, 10.72, 0.24, 2.05, 0.34, fill, line)
    set_text(shp, speaker, size=9, color=color, bold=True, align=PP_ALIGN.CENTER, valign=MSO_ANCHOR.MIDDLE, margin=0.02)


def add_header(slide, n, title, eyebrow, speaker, dark=False):
    add_text(slide, 0.55, 0.20, 7.5, 0.22, eyebrow.upper(), size=8.5, color='93C5FD' if dark else BLUE, bold=True)
    add_text(slide, 0.55, 0.48, 11.8, 0.50, title, size=28, color=WHITE if dark else TEXT, bold=True)
    add_badge(slide, speaker, dark)
    add_footer(slide, n, dark)


def add_footer(slide, n, dark=False):
    color = 'A9B9D8' if dark else MUTED
    add_text(slide, 0.55, 7.20, 6.5, 0.15, 'Digital Printing Order and Costing System — Java Console', size=7.5, color=color)
    add_text(slide, 12.45, 7.20, 0.3, 0.15, str(n), size=7.5, color=color, align=PP_ALIGN.RIGHT)


def add_watermark(slide, dark=False):
    color = '1E3A8A' if not dark else '142A55'
    add_text(slide, 10.30, 5.35, 2.8, 1.3, '</>', size=90, color=color, bold=True, font='Menlo', align=PP_ALIGN.CENTER)


def add_chip(slide, x, y, text, dark=False, w=None):
    if w is None:
        w = max(0.72, 0.16 + len(text) * 0.075)
    fill = '334A75' if dark else 'DBEAFE'
    line = '536FA6' if dark else 'BFDBFE'
    color = WHITE if dark else DARKBLUE
    shp = add_shape(slide, MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, 0.32, fill, line)
    set_text(shp, text, size=8.5, color=color, bold=True, align=PP_ALIGN.CENTER, valign=MSO_ANCHOR.MIDDLE, margin=0.02)
    return x + w + 0.09


def add_arrow_text(slide, x, y, color=BLUE, size=24):
    add_text(slide, x, y, 0.35, 0.35, '→', size=size, color=color, bold=True, align=PP_ALIGN.CENTER, valign=MSO_ANCHOR.MIDDLE)


def add_flowsteps(slide, y, items, x=0.55, total_w=12.2, h=0.63):
    gap = 0.10
    w = (total_w - gap * (len(items)-1)) / len(items)
    for i, (title, body) in enumerate(items):
        add_card(slide, x + i*(w+gap), y, w, h, title, body, fill='F1F5F9', line=BORDER, title_size=9.5, body_size=8.0)


def add_exampleband(slide, y, items):
    shp = add_shape(slide, MSO_SHAPE.ROUNDED_RECTANGLE, 0.55, y, 12.2, 0.72, 'EFF8FF', 'BFDBFE')
    # invisible container; add individual centered texts
    gap = 0.1
    w = (12.2 - gap*(len(items)+1)) / len(items)
    for i, (calc, cap) in enumerate(items):
        x = 0.55 + gap + i*(w+gap)
        add_text(slide, x, y+0.11, w, 0.22, calc, size=11, color=TEXT, bold=True, font='Menlo', align=PP_ALIGN.CENTER)
        add_text(slide, x, y+0.39, w, 0.18, cap.upper(), size=7.5, color=MUTED, bold=True, align=PP_ALIGN.CENTER)
    return shp


def add_section_label(slide, x, y, text):
    add_text(slide, x, y, 3.5, 0.20, text, size=8.5, color=DARKBLUE, bold=True, font='Menlo')


# Slide 1
slide = prs.slides.add_slide(blank); set_bg(slide, DARKBLUE); add_watermark(slide, True)
add_text(slide, 0.55, 0.22, 6.0, 0.22, 'GROUP 3 • CAPSTONE PROJECT 2', size=8.5, color='93C5FD', bold=True)
add_text(slide, 0.55, 0.58, 10.5, 0.62, 'Digital Printing Order and Costing System', size=28, color=WHITE, bold=True)
add_text(slide, 0.55, 1.25, 8.4, 0.55, 'A Java console application for customer orders, automatic costing, payment tracking, and owner reports.', size=15, color='DBEAFE')
x=0.55
for chip in ['Java 17','JDBC','MySQL/MariaDB','Maven','3-Tier Architecture','BCrypt']:
    x=add_chip(slide,x,2.05,chip,True)
people=[('Lauren','Orders & Pricing'),('Miguel','Reports'),('Jenelyn','Users & Login'),('Janna','Services & Prices'),('Arjay','Payments'),('Errol','Customers')]
for i,(name,topic) in enumerate(people):
    card=add_shape(slide,MSO_SHAPE.ROUNDED_RECTANGLE,0.55+i*1.92,2.67,1.78,0.65,'F8FAFC','CBD5E1')
    set_text(card,name+'\n'+topic,size=9.2,color=DARKBLUE,bold=False,align=PP_ALIGN.CENTER,valign=MSO_ANCHOR.MIDDLE,margin=0.05)
    # emphasize name by keeping compact; individual runs not needed for editability
pipe=[('Customer','record/contact'),('Order','service + options'),('Costing','automatic computation'),('Payment','balance tracking'),('Report','sales + profit')]
px=0.55
for i,(title,sub) in enumerate(pipe):
    box=add_shape(slide,MSO_SHAPE.ROUNDED_RECTANGLE,px,3.85,1.72,0.82,'2C4A82','536FA6')
    set_text(box,title+'\n'+sub,size=9.3,color=WHITE,bold=False,align=PP_ALIGN.CENTER,valign=MSO_ANCHOR.MIDDLE,margin=0.06)
    px += 1.72
    if i < len(pipe)-1:
        add_text(slide,px,4.02,0.35,0.35,'→',size=20,color='93C5FD',bold=True,align=PP_ALIGN.CENTER)
        px += 0.48
add_text(slide,0.55,5.05,9.8,0.40,'Scope note: this presentation focuses on the Java console application. The responsive web app is only a bonus prototype for visualizing the same process.',size=8.5,color='BFDBFE')
add_footer(slide,1,True); add_badge(slide,'Opening / Lauren',True)

# Slide 2
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,2,'System purpose and main flow','Scope overview','Lauren Tejada')
add_card(slide,0.55,1.20,5.85,1.60,'What the system does','✓ Records customers and printing services.\n✓ Computes unit price, cost, total, and balance.\n✓ Tracks order status from PENDING to CLAIMED.\n✓ Records payments and prevents overpayment.\n✓ Gives the owner sales and profit reports.',fill=LIGHTBLUE,line='BFDBFE',body_size=9.6)
add_card(slide,6.65,1.20,6.10,1.60,'Main order flow','Customer + service/options + quantity + down payment\n\nOrder → Computation → Payment → Production → Claiming\n\nCustomers do not log in. Staff or owner/admin encodes the transaction.',fill=LIGHTGREEN,line='BBF7D0',body_size=9.4)
statuses=[('PENDING','encoded'),('PRINTING','in production'),('READY','for pickup'),('CLAIMED','completed')]
for i,(st,cap) in enumerate(statuses):
    x=0.55+i*3.1
    card=add_shape(slide,MSO_SHAPE.ROUNDED_RECTANGLE,x,3.25,2.90,0.78,WHITE,BORDER)
    set_text(card,st+'\n'+cap.upper(),size=10,color=DARKBLUE,bold=True,align=PP_ALIGN.CENTER,valign=MSO_ANCHOR.MIDDLE,margin=0.04)
add_flowsteps(slide,4.55,[('Input','customer, service, options, quantity'),('Validate','active records and payment rules'),('Compute','price, cost, total, balance'),('Track','production status and owner report')],h=0.82)

# Slide 3
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,3,'How one entity passes through the layers','Lauren’s architecture explanation','Lauren Tejada')
add_text(slide,0.55,1.03,8.5,0.25,'Lauren can use the User entity as the clearest example of the 3-tier design:',size=10.5,color=TEXT)
tiers=[('cliview','• UserView.showLogin()\n• asks username/password\n• prints menus/results','2563EB'),('service','• UserServiceImpl.login()\n• validates input\n• checks BCrypt hash','7C3AED'),('repository','• UserRepositoryImpl\n• prepared SQL statement\n• maps row to User','059669')]
xs=[0.55,4.48,8.41]
for idx,(title,body,col) in enumerate(tiers):
    box=add_shape(slide,MSO_SHAPE.ROUNDED_RECTANGLE,xs[idx],1.38,3.55,1.35,col,col)
    set_text(box,title+'\n'+body,size=10,color=WHITE,bold=False,margin=0.13)
    if idx<2: add_arrow_text(slide,xs[idx]+3.60,1.82)
add_code(slide,0.55,3.05,7.25,1.25,'App.java — constructor injection / wiring','''
UserRepositoryImpl userRepository = new UserRepositoryImpl(dbConnection);
UserServiceImpl userService = new UserServiceImpl(userRepository);
this.userView = new UserView(console, userService);
''',font_size=8.3)
add_card(slide,8.05,3.27,4.70,1.05,'Important explanation','App.java does not contain business rules or SQL. It wires repository → service → view so each layer stays focused.',fill=LIGHTPURPLE,line='DDD6FE',title_color=PURPLE,body_size=9.3)
patterns=[('Customer','CustomerView → CustomerService → CustomerRepository'),('Order','OrderView → OrderService → OrderRepository'),('Payment','PaymentView → PaymentService → PaymentRepository'),('Report','ReportView → ReportService → ReportRepository')]
for i,(t,b) in enumerate(patterns):
    add_card(slide,0.55+i*3.08,4.72,2.90,0.78,t,b,fill=WHITE,line=BORDER,title_size=9.5,body_size=7.6)

# Slide 4 ERD
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,4,'Entity Relationship Diagram','Database design','Janna Marie Malunes')
# helper entity boxes
def entity(slide,x,y,w,h,title,lines,fill,line,title_color):
    box=add_shape(slide,MSO_SHAPE.ROUNDED_RECTANGLE,x,y,w,h,fill,line)
    set_text(box,'\n'+lines,size=8.8,color=TEXT,align=PP_ALIGN.LEFT,margin=0.10)
    # overlay title as separate editable text for stronger visual hierarchy
    add_text(slide,x+0.08,y+0.06,w-0.16,0.22,title,size=10,color=title_color,bold=True,align=PP_ALIGN.CENTER)
    return box
# connectors behind boxes drawn first
for x1,y1,x2,y2 in [(2.75,2.10,4.35,2.30),(2.75,4.35,4.35,3.05),(9.65,1.75,8.05,2.15),(9.65,3.65,8.05,2.95),(5.70,3.55,5.70,4.28),(10.15,2.20,10.15,3.05)]:
    conn=slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT,Inches(x1),Inches(y1),Inches(x2),Inches(y2))
    conn.line.color.rgb=rgb(BLUE); conn.line.width=Pt(2)
entity(slide,0.70,1.55,2.05,1.08,'CUSTOMERS','id PK\nname\ncontact_number',LIGHTBLUE,BLUE,DARKBLUE)
entity(slide,0.70,4.03,2.05,1.18,'USERS','id PK\nusername • email\npassword hash • role',LIGHTPURPLE,PURPLE,PURPLE)
entity(slide,9.60,1.18,2.65,1.02,'SERVICES','id PK • name\nbase_price • base_cost',LIGHTGREEN,GREEN,GREEN)
entity(slide,9.60,3.05,2.65,1.35,'SERVICE_OPTIONS','service_id FK • option_type\nSIZE / MATERIAL / PRINT_TYPE\nadd_price • add_cost',LIGHTORANGE,ORANGE,ORANGE)
entity(slide,4.35,1.60,3.70,1.95,'ORDERS','customer_id FK • user_id FK\nservice_id FK + 3 option FKs\nquantity • unit_price • unit_cost\ntotal_amount • status\nNo balance column — computed',WHITE,TEXT,TEXT)
entity(slide,4.35,4.30,3.70,0.90,'PAYMENTS','order_id FK • user_id FK • amount',LIGHTRED,RED,RED)
add_text(slide,4.75,6.00,4.0,0.30,'One order can have many payments; balance is computed from payment rows.',size=9,color=MUTED,align=PP_ALIGN.CENTER)

# Slide 5 use case
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,5,'Use-case diagram','Actors and permissions','Jenelyn Mae Malunes')
# system boundary
boundary=add_shape(slide,MSO_SHAPE.ROUNDED_RECTANGLE,2.30,1.30,8.75,4.75,'F8FAFC','94A3B8')
set_text(boundary,'',size=1)
add_text(slide,4.55,1.42,4.3,0.25,'Digital Printing Order and Costing System',size=10,color=SLATE,bold=True,align=PP_ALIGN.CENTER)
# actors simplified editable shapes
for ax,color,label in [(0.70,BLUE,'Staff'),(11.70,GREEN,'Owner / Admin')]:
    circ=add_shape(slide,MSO_SHAPE.OVAL,ax+0.25,1.55,0.42,0.42,'DBEAFE' if color==BLUE else 'DCFCE7',color)
    conn=slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT,Inches(ax+0.46),Inches(1.97),Inches(ax+0.46),Inches(2.60)); conn.line.color.rgb=rgb(color); conn.line.width=Pt(2)
    conn=slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT,Inches(ax+0.15),Inches(2.20),Inches(ax+0.77),Inches(2.20)); conn.line.color.rgb=rgb(color); conn.line.width=Pt(2)
    conn=slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT,Inches(ax+0.46),Inches(2.60),Inches(ax+0.20),Inches(3.05)); conn.line.color.rgb=rgb(color); conn.line.width=Pt(2)
    conn=slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT,Inches(ax+0.46),Inches(2.60),Inches(ax+0.72),Inches(3.05)); conn.line.color.rgb=rgb(color); conn.line.width=Pt(2)
    add_text(slide,ax-0.05,3.12,1.1,0.28,label,size=9.5,color=color,bold=True,align=PP_ALIGN.CENTER)
# ellipses
left=['Register / login','Manage customers','Create / track orders','Record payments','View payment history']
right=['Manage services/options','Manage user accounts','Correct/delete payments','Archive / restore records','View sales/profit report']
for i,t in enumerate(left):
    e=add_shape(slide,MSO_SHAPE.OVAL,2.85,1.85+i*0.78,2.30,0.48,LIGHTBLUE,BLUE)
    set_text(e,t,size=8.3,color=TEXT,align=PP_ALIGN.CENTER,valign=MSO_ANCHOR.MIDDLE,margin=0.02)
for i,t in enumerate(right):
    e=add_shape(slide,MSO_SHAPE.OVAL,7.85,1.85+i*0.78,2.65,0.48,LIGHTGREEN,GREEN)
    set_text(e,t,size=8.3,color=TEXT,align=PP_ALIGN.CENTER,valign=MSO_ANCHOR.MIDDLE,margin=0.02)
# actor connection lines
for x1,y1,x2,y2,c in [(1.35,2.20,2.85,2.20,BLUE),(1.35,2.45,2.85,3.75,BLUE),(11.75,2.20,10.50,2.20,GREEN),(11.75,2.45,10.50,5.30,GREEN)]:
    conn=slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT,Inches(x1),Inches(y1),Inches(x2),Inches(y2)); conn.line.color.rgb=rgb(c); conn.line.width=Pt(1.5)
add_text(slide,3.05,6.25,7.3,0.28,'Customers are not system users; staff/admin encodes transactions for them.',size=9,color=MUTED,align=PP_ALIGN.CENTER)

# Slide 6
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,6,'Sample run and showcase data','Expected demonstration','Errol Jay De Paz')
add_code(slide,0.55,1.20,7.00,2.25,'','''
Welcome, owner (ADMIN).

SALES AND PROFIT REPORT
Total Orders       : 3
Total Sales        : PHP 4400.00
Payments Collected : PHP 3100.00
Unpaid Balance     : PHP 1300.00
Estimated Cost     : PHP 2680.00
Estimated Profit   : PHP 1720.00
''',font_size=9.2)
add_card(slide,7.85,1.20,4.90,1.30,'Sample orders','• T-Shirt × 10 — total PHP 2000.00, balance PHP 1000.00\n• Mug × 12 — total PHP 1800.00, fully paid\n• Sticker × 200 — total PHP 600.00, balance PHP 300.00',fill=LIGHTGREEN,line='BBF7D0',body_size=8.7)
add_card(slide,7.85,2.72,4.90,0.95,'Demo accounts','owner / admin123 — Admin\nstaff01 / staff123 — Staff',fill=LIGHTBLUE,line='BFDBFE',body_size=9.3)
add_flowsteps(slide,4.10,[('1. Login','show admin and staff role separation'),('2. Catalog','show base price/cost plus option additions'),('3. Order/payment','show computed total, paid amount, and balance'),('4. Report','match displayed totals with sample data')],h=0.82)

# Slide 7
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,7,'Orders and Pricing — order data and flow','Assigned topic 1','Lauren Tejada')
add_code(slide,0.55,1.20,6.00,2.55,'model/Order.java — important fields','''
public static final String STATUS_PENDING = "PENDING";
public static final String STATUS_PRINTING = "PRINTING";
public static final String STATUS_READY = "READY";
public static final String STATUS_CLAIMED = "CLAIMED";

private int customerId;
private int userId;
private int serviceId;
private int sizeOptionId;
private int materialOptionId;
private int printOptionId;
private int quantity;
private BigDecimal unitPrice;
private BigDecimal unitCost;
private BigDecimal totalAmount;
private String status;
''',font_size=8.0)
add_code(slide,6.80,1.20,5.95,2.55,'cliview/OrderView.java — input flow','''
int customerId = console.promptInt("Customer ID");
int serviceId = console.promptInt("Service ID");
int sizeId = chooseOption(serviceId, ServiceOption.TYPE_SIZE);
int materialId = chooseOption(serviceId, ServiceOption.TYPE_MATERIAL);
int printTypeId = chooseOption(serviceId, ServiceOption.TYPE_PRINT_TYPE);
int quantity = console.promptInt("Quantity");
BigDecimal initialPayment = console.promptMoney("Initial payment/down payment");
''',font_size=8.0)
add_card(slide,0.55,3.98,12.20,0.70,'Explanation cue','The view only gathers input. It does not decide final business rules. Validation and computation are passed to the service layer.',fill=LIGHTBLUE,line='BFDBFE',body_size=9.2)
add_flowsteps(slide,4.95,[('1. Input','customer, service, options, quantity, down payment'),('2. Validation','active records, matching options, valid quantity/payment'),('3. Computation','unit price, unit cost, total, starting balance'),('4. Persistence','order + initial payment in one transaction')],h=0.82)

# Slide 8
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,8,'Orders and Pricing — computation and transaction','Assigned topic 1','Lauren Tejada')
add_code(slide,0.55,1.20,6.00,2.45,'service/OrderServiceImpl.java','''
BigDecimal unitPrice = catalogService.computeUnitPrice(
    service, size, material, printType);
BigDecimal unitCost = catalogService.computeUnitCost(
    service, size, material, printType);
BigDecimal totalAmount = unitPrice
    .multiply(BigDecimal.valueOf(quantity)).setScale(2);

if (initialPayment.compareTo(totalAmount) > 0) {
    System.out.println("Validation Error: Initial payment cannot be greater than the total amount.");
    return -1;
}
''',font_size=7.7)
add_code(slide,6.80,1.20,5.95,2.45,'repository/OrderRepositoryImpl.java — transaction','''
conn.setAutoCommit(false);
// insert order
// insert initial payment if greater than zero
conn.commit();

// if either insert fails:
conn.rollback();
''',font_size=8.6)
add_card(slide,0.55,3.90,3.90,0.80,'Unit price','service base price + size + material + print type additions',fill=LIGHTBLUE,line='BFDBFE',body_size=8.8)
add_card(slide,4.65,3.90,3.90,0.80,'Total','unit price × quantity',fill=LIGHTGREEN,line='BBF7D0',body_size=9.2)
add_card(slide,8.75,3.90,4.00,0.80,'Balance','total amount − sum of payments',fill=LIGHTORANGE,line='FED7AA',title_color=ORANGE,body_size=9.2)
add_exampleband(slide,5.05,[('150 + 50 = 200','unit price'),('200 × 10 = 2000','order total'),('2000 − 1000 = 1000','starting balance')])

# Slide 9
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,9,'Reports — SQL totals and computation','Assigned topic 2','JOYSIS Miguel Llanes')
add_code(slide,0.55,1.20,7.05,2.55,'repository/ReportRepositoryImpl.java','''
SELECT COUNT(o.id) AS total_orders,
COALESCE(SUM(o.total_amount), 0) AS total_sales,
COALESCE(SUM(o.unit_cost * o.quantity), 0) AS estimated_cost,
(SELECT COALESCE(SUM(p.amount), 0)
 FROM payments p JOIN orders po ON po.id = p.order_id
 WHERE po.is_archived = 0) AS payments_collected
FROM orders o
WHERE o.is_archived = 0
''',font_size=8.1)
add_code(slide,7.85,1.20,4.90,0.90,'computed in Java','''
unpaidBalance = totalSales - paymentsCollected
estimatedProfit = totalSales - estimatedCost
''',font_size=8.0)
add_card(slide,7.85,2.30,4.90,1.10,'Why SQL + Java?','SQL totals the database rows. Java converts those totals into a SalesReport object for display.',fill=LIGHTGREEN,line='BBF7D0',body_size=9.0)
add_flowsteps(slide,4.10,[('1. Filter','active orders only: is_archived = 0'),('2. Total sales','sum order total amounts'),('3. Total payments','sum payment rows connected to active orders'),('4. Derive','balance and profit in Java')],h=0.82)

# Slide 10
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,10,'Reports — owner output','Assigned topic 2','JOYSIS Miguel Llanes')
add_code(slide,0.55,1.20,6.00,2.25,'cliview/ReportView.java','''
SalesReport report = reportService.generateSalesReport();

System.out.println("Total Orders       : " + report.getTotalOrders());
System.out.println("Total Sales        : " + console.money(report.getTotalSales()));
System.out.println("Payments Collected : " + console.money(report.getPaymentsCollected()));
System.out.println("Unpaid Balance     : " + console.money(report.getUnpaidBalance()));
System.out.println("Estimated Cost     : " + console.money(report.getEstimatedCost()));
System.out.println("Estimated Profit   : " + console.money(report.getEstimatedProfit()));
''',font_size=7.4)
add_code(slide,6.80,1.20,5.95,1.68,'','''
Total Orders       : 3
Total Sales        : PHP 4400.00
Payments Collected : PHP 3100.00
Unpaid Balance     : PHP 1300.00
Estimated Cost     : PHP 2680.00
Estimated Profit   : PHP 1720.00
''',font_size=8.8)
add_text(slide,6.85,3.03,5.6,0.28,'Profit is an estimate because it uses encoded production cost only.',size=8.5,color=MUTED)
add_exampleband(slide,4.05,[('4400 − 3100 = 1300','unpaid balance'),('4400 − 2680 = 1720','estimated profit'),('3100 / 4400 ≈ 70%','collection progress')])

# Slide 11
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,11,'Users and Login — security and validation','Assigned topic 3','JOYSIS Jenelyn Mae Malunes')
add_code(slide,0.55,1.20,6.00,2.10,'service/UserServiceImpl.java — login','''
User user = userRepository.findByUsername(username.trim());
if (user == null || user.isArchived()) {
    System.out.println("Login failed: Invalid username or password.");
    return null;
}

if (storedPassword != null && storedPassword.startsWith("$2")) {
    passwordMatches = BCrypt.checkpw(password, storedPassword);
}
''',font_size=7.9)
add_code(slide,6.80,1.20,5.95,2.10,'registration rules','''
if (!isValidUsername(username)) ...
if (!isValidEmail(email)) ...
if (!isValidPassword(password)) ...
if (!password.equals(confirmPassword)) ...
if (userRepository.usernameExists(username)) ...
if (userRepository.emailExists(email)) ...

user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
''',font_size=7.9)
add_card(slide,0.55,3.55,12.20,0.75,'Security point','Passwords are stored as BCrypt hashes, not plain text. Public registration creates STAFF only.',fill=LIGHTPURPLE,line='DDD6FE',title_color=PURPLE,body_size=9.3)
add_flowsteps(slide,4.65,[('Login input','username + password from UserView'),('Find account','prepared SELECT by username'),('Verify hash','BCrypt.checkpw(password, storedHash)'),('Route role','ADMIN dashboard or STAFF dashboard')],h=0.82)

# Slide 12
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,12,'Services and Prices — catalog and computation','Assigned topic 4','JOYSIS Janna Marie Malunes')
add_code(slide,0.55,1.20,6.00,2.15,'model/Service.java + ServiceOption.java','''
// Service
private String name;
private BigDecimal basePrice;
private BigDecimal baseCost;

// ServiceOption
private int serviceId;
private String optionType; // SIZE, MATERIAL, PRINT_TYPE
private String name;
private BigDecimal addPrice;
private BigDecimal addCost;
''',font_size=8.1)
add_code(slide,6.80,1.20,5.95,1.55,'service/CatalogServiceImpl.java','''
return service.getBasePrice()
    .add(size.getAddPrice())
    .add(material.getAddPrice())
    .add(printType.getAddPrice())
    .setScale(2);
''',font_size=8.7)
add_card(slide,0.55,3.60,12.20,0.78,'Example','T-Shirt base price PHP 150.00 + DTF addition PHP 50.00 = PHP 200.00 final unit price.',fill=LIGHTGREEN,line='BBF7D0',body_size=9.5)
mini='Service #1: T-Shirt Printing | Base Price PHP 150.00 | Base Cost PHP 100.00\n  Option #1 [SIZE] Large | +PHP 0.00 price | +PHP 0.00 cost\n  Option #3 [PRINT_TYPE] DTF | +PHP 50.00 price | +PHP 30.00 cost'
box=add_shape(slide,MSO_SHAPE.ROUNDED_RECTANGLE,0.55,4.65,12.20,1.00,'F8FAFC','94A3B8')
set_text(box,mini,size=8.2,color=SLATE,font='Menlo',margin=0.12)

# Slide 13
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,13,'Payments — overpayment protection','Assigned topic 5','JOYSIS Arjay Bermejo')
add_code(slide,0.55,1.20,7.05,2.65,'service/PaymentServiceImpl.java','''
Order order = orderRepository.findById(orderId);
if (!isOrderOpenForPayment(order)) {
    return false;
}
if (!isValidPositiveMoney(amount)) {
    System.out.println("Validation Error: Payment amount must be greater than zero.");
    return false;
}

amount = amount.setScale(2);
if (amount.compareTo(order.getBalance()) > 0) {
    System.out.println("Validation Error: Payment cannot be greater than the remaining balance.");
    return false;
}
''',font_size=7.7)
add_card(slide,7.85,1.20,4.90,1.55,'Protected payment rules','✓ Payment must be positive.\n✓ Payment cannot exceed balance.\n✓ CLAIMED orders are locked.\n✓ Admin correction cannot create overpayment.',fill=LIGHTRED,line='FECACA',title_color=RED,body_size=8.7)
add_code(slide,7.85,3.02,4.90,0.85,'repository/PaymentRepositoryImpl.java — PreparedStatement','''
INSERT INTO payments (order_id, user_id, amount)
VALUES (?, ?, ?)
''',font_size=8.3)
add_flowsteps(slide,4.25,[('1. Load order','check active status and current balance'),('2. Validate','positive amount, two decimals, no overpayment'),('3. Insert','prepared INSERT into payments'),('4. Recompute','paid amount and balance come from payment rows')],h=0.82)

# Slide 14
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,14,'Customers — validation and CRUD','Assigned topic 6','JOYSIS Errol Jay De Paz')
add_code(slide,0.55,1.20,6.00,2.15,'service/CustomerServiceImpl.java','''
if (name == null || name.trim().length() < 2
        || name.trim().length() > 100) {
    System.out.println("Validation Error: Customer name must be 2-100 characters.");
    return false;
}
if (contactNumber != null
        && !contactNumber.matches("^[0-9+()\\-\\s]{7,20}$")) {
    System.out.println("Validation Error: Contact number must be 7-20 characters.");
    return false;
}
''',font_size=7.6)
add_code(slide,6.80,1.20,5.95,2.15,'repository/CustomerRepositoryImpl.java','''
INSERT INTO customers (name, contact_number)
VALUES (?, ?)

SELECT id, name, contact_number, is_archived
FROM customers
WHERE is_archived = ? AND name LIKE ?
ORDER BY name
''',font_size=8.1)
add_card(slide,0.55,3.62,12.20,0.75,'Customer operations','Add, view, search, update, archive/restore/delete. Customers do not log in; staff manages their records.',fill=LIGHTBLUE,line='BFDBFE',body_size=9.2)
add_flowsteps(slide,4.65,[('Create','validate name/contact before INSERT'),('Use','select customer when creating an order'),('Archive','hide inactive record without deleting history'),('Restore/Delete','admin maintenance when appropriate')],h=0.82)

# Slide 15
slide=prs.slides.add_slide(blank); set_bg(slide,'F8FAFC'); add_watermark(slide)
add_header(slide,15,'Scope and limitations','System boundaries','Group')
add_card(slide,0.55,1.20,6.00,2.25,'Scope','✓ Java console interface\n✓ Customer, service, order, payment records\n✓ Automatic costing and balance computation\n✓ Role-based staff/admin access\n✓ Sales and profit reporting\n✓ Archive/restore/delete administration',fill=LIGHTGREEN,line='BBF7D0',body_size=9.0)
add_card(slide,6.80,1.20,5.95,2.25,'Limitations','! No GUI windows or printed receipts\n! No inventory or supplier management\n! Profit excludes rent, salary, electricity, and tax\n! Console passwords may be visible while typing\n! Designed for one local MySQL/MariaDB server\n! Web app is only an extra prototype, not the main scope',fill=LIGHTRED,line='FECACA',title_color=RED,body_size=8.7)
upgrades=['Graphical user interface or full web deployment','Inventory and supplier tracking','Official receipts and printable reports','Complete expense and accounting module']
for i,u in enumerate(upgrades):
    add_card(slide,0.55+i*3.08,3.90,2.90,0.80,'Possible upgrade',u,fill=WHITE,line=BORDER,title_size=9.3,body_size=8.0)
add_text(slide,1.50,5.15,10.4,0.35,'If asked, acknowledge the limitation, explain the capstone design choice, then state the correct future improvement.',size=9.5,color=MUTED,align=PP_ALIGN.CENTER)

# Slide 16
slide=prs.slides.add_slide(blank); set_bg(slide,DARKBLUE); add_watermark(slide,True)
add_header(slide,16,'Conclusion','Closing','All members',True)
add_text(slide,0.70,1.30,4.9,0.28,'What the Java project demonstrates',size=13,color=WHITE,bold=True)
add_text(slide,0.85,1.75,5.3,1.65,'• 3-tier architecture and constructor injection\n• Normalized relational database design\n• Prepared SQL statements and transactions\n• Automatic computation and validation\n• Role-based access and business-rule protection',size=10.2,color='E0F2FE')
add_text(slide,6.65,1.30,4.5,0.28,'Bonus / extra mile',size=13,color=WHITE,bold=True)
add_text(slide,6.65,1.75,5.45,0.70,'A responsive web prototype also exists to help visualize the same system in a browser, but it is outside the main Java presentation scope.',size=9.5,color='DBEAFE')
quote=add_shape(slide,MSO_SHAPE.ROUNDED_RECTANGLE,6.65,2.70,5.45,0.72,'2C4A82','536FA6')
set_text(quote,'Organized orders. Accurate costing. Safer payments. Useful reports.',size=11,color=WHITE,bold=True,align=PP_ALIGN.CENTER,valign=MSO_ANCHOR.MIDDLE)
team=['Lauren — Orders/Pricing','Miguel — Reports','Jenelyn — Users/Login','Janna — Services/Prices','Arjay — Payments','Errol — Customers']
x=6.65; y=3.70
for i,t in enumerate(team):
    if i==3:
        x=6.65; y=4.15
    x=add_chip(slide,x,y,t,True,w=max(1.35,len(t)*0.078))+0.02
add_text(slide,0.85,5.20,11.5,0.35,'Thank you. We are ready for questions or the live demonstration.',size=14,color=WHITE,bold=True,align=PP_ALIGN.CENTER)

# Core properties
prs.core_properties.title = 'Digital Printing Order and Costing System — Java Console Presentation'
prs.core_properties.subject = 'Editable Java-only capstone presentation'
prs.core_properties.author = 'Group 3'
prs.core_properties.comments = 'Native editable recreation of the Java presentation slides. Exact reference renders are in source-photos.'

OUT.parent.mkdir(parents=True, exist_ok=True)
prs.save(OUT)
print('wrote', OUT, 'slides', len(prs.slides))
