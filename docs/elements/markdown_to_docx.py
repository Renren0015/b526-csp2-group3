from pathlib import Path
import re, sys
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn


def shade_cell(cell, fill):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:fill'), fill)
    tcPr.append(shd)


def add_inline(paragraph, text):
    # Supports simple **bold** and `code` spans. Keeps everything editable.
    token_re = re.compile(r'(\*\*[^*]+\*\*|`[^`]+`)')
    for token in token_re.split(text):
        if not token:
            continue
        if token.startswith('**') and token.endswith('**'):
            run = paragraph.add_run(token[2:-2])
            run.bold = True
        elif token.startswith('`') and token.endswith('`'):
            run = paragraph.add_run(token[1:-1])
            run.font.name = 'Consolas'
            run.font.size = Pt(9)
            run.font.color.rgb = RGBColor(80, 35, 130)
        else:
            paragraph.add_run(token)


def normalize_title(text):
    return re.sub(r'\s+', ' ', text or '').strip().lower()


def set_doc_defaults(doc):
    sec = doc.sections[0]
    sec.top_margin = Inches(0.65)
    sec.bottom_margin = Inches(0.65)
    sec.left_margin = Inches(0.72)
    sec.right_margin = Inches(0.72)
    styles = doc.styles
    styles['Normal'].font.name = 'Arial'
    styles['Normal'].font.size = Pt(10.5)
    for name, size, color in [
        ('Title', 22, '17376D'), ('Heading 1', 17, '17376D'),
        ('Heading 2', 14, '1D4ED8'), ('Heading 3', 12, '1D4ED8')]:
        style = styles[name]
        style.font.name = 'Arial'
        style.font.size = Pt(size)
        style.font.color.rgb = RGBColor.from_string(color)
        style.font.bold = True


def markdown_to_docx(md_path, out_path, title=None):
    text = Path(md_path).read_text()
    lines = text.splitlines()
    doc = Document()
    set_doc_defaults(doc)

    if title:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r = p.add_run(title)
        r.bold = True
        r.font.size = Pt(22)
        r.font.color.rgb = RGBColor(23, 55, 109)
        doc.add_paragraph()

    i=0
    in_code=False
    codebuf=[]
    def flush_code():
        nonlocal codebuf
        if codebuf:
            for line in codebuf:
                p=doc.add_paragraph()
                p.paragraph_format.left_indent = Inches(0.25)
                p.paragraph_format.space_after = Pt(0)
                r=p.add_run(line)
                r.font.name='Consolas'
                r.font.size=Pt(8.5)
                r.font.color.rgb=RGBColor(30,41,59)
            doc.add_paragraph().paragraph_format.space_after=Pt(1)
        codebuf=[]

    while i < len(lines):
        raw=lines[i]
        line=raw.strip()

        if in_code:
            if line.startswith('```'):
                in_code=False
                flush_code()
            else:
                codebuf.append(raw)
            i+=1
            continue
        if line.startswith('```'):
            in_code=True
            codebuf=[]
            i+=1
            continue
        if not line:
            i+=1
            continue
        if line == '---':
            p=doc.add_paragraph()
            p.paragraph_format.space_before=Pt(4)
            p.paragraph_format.space_after=Pt(4)
            p.add_run('─' * 60).font.color.rgb=RGBColor(148,163,184)
            i+=1
            continue

        # Table block
        if line.startswith('|') and line.endswith('|'):
            rows=[]
            while i < len(lines) and lines[i].strip().startswith('|') and lines[i].strip().endswith('|'):
                rowline=lines[i].strip()
                rows.append([c.strip() for c in rowline.strip('|').split('|')])
                i+=1
            rows=[r for r in rows if not all(re.fullmatch(r':?-{3,}:?', c.replace(' ','')) for c in r)]
            if rows:
                cols=max(len(r) for r in rows)
                table=doc.add_table(rows=len(rows), cols=cols)
                table.style='Table Grid'
                table.alignment=WD_TABLE_ALIGNMENT.CENTER
                for ri,row in enumerate(rows):
                    for ci in range(cols):
                        cell=table.cell(ri,ci)
                        cell.vertical_alignment=WD_CELL_VERTICAL_ALIGNMENT.TOP
                        txt=row[ci] if ci < len(row) else ''
                        cell.text=''
                        p=cell.paragraphs[0]
                        add_inline(p,txt)
                        for run in p.runs:
                            run.font.size=Pt(8.5)
                            if ri==0:
                                run.bold=True
                        if ri==0:
                            shade_cell(cell,'DBEAFE')
                doc.add_paragraph().paragraph_format.space_after=Pt(1)
            continue

        # Headings
        m=re.match(r'^(#{1,4})\s+(.*)$', line)
        if m:
            level=len(m.group(1))
            content=m.group(2)
            if level == 1:
                if title and normalize_title(content) == normalize_title(title):
                    i += 1
                    continue
                doc.add_heading(content, level=1)
            elif level == 2:
                doc.add_heading(content, level=2)
            elif level == 3:
                doc.add_heading(content, level=3)
            else:
                p=doc.add_paragraph()
                add_inline(p,content)
                for r in p.runs: r.bold=True
            i+=1
            continue

        # Markdown hard line break (two trailing spaces): keep as its own line.
        if raw.endswith('  '):
            p=doc.add_paragraph()
            add_inline(p,line)
            i+=1
            continue

        # Blockquote
        if line.startswith('>'):
            qlines=[]
            while i < len(lines) and lines[i].strip().startswith('>'):
                qlines.append(lines[i].strip().lstrip('>').strip())
                i+=1
            for qline in qlines:
                if not qline:
                    continue
                p=doc.add_paragraph()
                p.paragraph_format.left_indent=Inches(0.25)
                p.paragraph_format.space_before=Pt(1)
                p.paragraph_format.space_after=Pt(2)
                add_inline(p,qline)
                for r in p.runs:
                    r.italic=True
                    r.font.color.rgb=RGBColor(30,64,175)
            continue

        # Bullet list
        if line.startswith('- '):
            p=doc.add_paragraph(style='List Bullet')
            add_inline(p,line[2:])
            i+=1
            continue

        # Ordered list
        mo=re.match(r'^\d+\.\s+(.*)$', line)
        if mo:
            p=doc.add_paragraph(style='List Number')
            add_inline(p,mo.group(1))
            i+=1
            continue

        # Paragraph: merge adjacent non-special lines.
        para=[line]
        i+=1
        while i < len(lines):
            nxt=lines[i].strip()
            if (not nxt or nxt.startswith(('#','>','- ','```','|')) or nxt=='---' or re.match(r'^\d+\.\s+',nxt)):
                break
            para.append(nxt)
            i+=1
        p=doc.add_paragraph()
        add_inline(p,' '.join(para))

    if in_code:
        flush_code()

    # Footer with document label.
    for section in doc.sections:
        footer = section.footer.paragraphs[0]
        footer.text = 'Digital Printing Order and Costing System — editable document'
        footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
        for run in footer.runs:
            run.font.size = Pt(8)
            run.font.color.rgb = RGBColor(100,116,139)

    Path(out_path).parent.mkdir(parents=True, exist_ok=True)
    doc.save(out_path)
    print('wrote', out_path)

if __name__ == '__main__':
    markdown_to_docx(sys.argv[1], sys.argv[2], sys.argv[3] if len(sys.argv)>3 else None)
