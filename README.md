# Digital Printing Order and Costing System — Java Console Version

This is the **Java Console App** for Group 3 Capstone Project 2 in NCIII JAVA PROGRAMMING. It implements the official group specification using Java, JDBC, MySQL/MariaDB, and a 3-tier architecture.

## 1. Main purpose

The system helps a small digital printing shop record customer orders, compute prices and balances, track production status, record payments, and review sales/profit reports.

Customers do **not** log in. Staff or the owner encodes customer and order information.

## 2. Technologies used

- Java 17
- JDBC
- MySQL/MariaDB through XAMPP
- Maven
- BCrypt password hashing through `jbcrypt`
- Console/terminal user interface

## 3. 3-tier architecture

```text
cliview (Presentation Tier)
   menus, input, output
        ↓
service (Business Logic Tier)
   validation, computation, rules
        ↓
repository (Data Tier)
   JDBC SQL operations
        ↓
MySQL/MariaDB database
```

Supporting packages:

- `model` — data objects such as `Order`, `Payment`, `Service`, `ServiceOption`, and `User`
- `config` — database connection

## 4. Database design

The system uses the normalized group specification:

- `users` — owner/staff accounts
- `customers` — customer names and contact numbers
- `services` — base service price and cost
- `service_options` — size, material, and print-type choices with additional price/cost
- `orders` — customer order, selected service/options, quantity, final price/cost, total, and status
- `payments` — payments connected to orders and encoded by a user

### Design documents

- [Entity Relationship Diagram](docs/erd.md)
- [Use Case Diagram](docs/use-case-diagram.md)
- [Sample Showcase Guide](docs/sample-showcase.md)
- [Java Presentation Script](docs/java-presentation-script.md) — recommended six-person script
- [Java PDF Presentation Slides](docs/java-presentation-slides.pdf) — recommended Java-only deck
- [Editable Java HTML Slide Source](docs/java-presentation-slides.html)
- [Sample Program Run](docs/sample-program-run.md)
- [Original Combined Java + Web Script](docs/presentation-reporting-script.md)
- [Original Combined Java + Web Slides](docs/java-presentation-slides.pdf)

### Important computation

```text
unit price = service base price
           + size additional price
           + material additional price
           + print type additional price

total amount = unit price × quantity

balance = total amount - sum of payments
```

The database does **not** store balance as a column. It is computed from payment records so the payment total and balance cannot become inconsistent.

### Database name

This version uses:

```text
printing_db_v2
```

This is intentional. It prevents the Version 2 group specification from damaging or conflicting with the Version 1 `printing_db` database.

## 5. Database setup

1. Open XAMPP.
2. Start **MySQL/MariaDB**.
3. Open Terminal.
4. Run:

```bash
cd "/Users/berabear/Documents/Capstone_Projects/capstone_2/version2-group-specification/finished-solution/java-console-app"
/Applications/XAMPP/xamppfiles/bin/mysql -u root < database/printing_db.sql
```

Optional demonstration customers/orders/payments:

```bash
/Applications/XAMPP/xamppfiles/bin/mysql -u root < database/sample_data.sql
```

Expected sample report totals:

```text
Total orders: 3
Total sales: PHP 4400.00
Payments collected: PHP 3100.00
Unpaid balance: PHP 1300.00
Estimated cost: PHP 2680.00
Estimated profit: PHP 1720.00
```

Important: `printing_db.sql` recreates only `printing_db_v2`. Do not run it if you want to keep existing Version 2 records.

## 6. Demo accounts

| Username | Password | Role |
|---|---|---|
| `owner` | `admin123` | `ADMIN` |
| `staff01` | `staff123` | `STAFF` |

Public registration creates a **STAFF** account only. This prevents a new user from giving themselves owner access.

## 7. How to run in IntelliJ IDEA

1. Open IntelliJ IDEA.
2. Choose **Open**.
3. Select the `java-console-app` folder.
4. Let Maven load the dependencies.
5. Open:

```text
src/main/java/com/joysistvi/printingapp/App.java
```

6. Click the green run button beside `main`.

## 8. Startup menu

```text
[1] Login
[2] Register Staff Account
[3] View System Documentation
[0] Exit
```

### Login

Enter an existing username and password. The system checks the BCrypt password hash.

### Register Staff Account

Creates a new staff account after asking for:

- username
- email
- password
- password confirmation

Duplicate usernames and emails are rejected.

### View System Documentation

Opens a console documentation viewer before login. It can display summaries of:

- the ERD;
- the use cases;
- the sample showcase and report totals;
- the scope and limitations.

It also has an option to open `docs/java-presentation-slides.pdf` externally using the operating system's default PDF viewer. The PDF itself is not executed inside Java; the Java program only provides console summaries and can open the PDF externally.

## 9. Admin dashboard

```text
[1] Manage Customers
[2] Manage Services and Options
[3] Manage Orders
[4] Manage Payments
[5] Manage User Accounts
[6] View Sales and Profit Report
[0] Logout
```

The admin/owner has full access.

## 10. Staff dashboard

```text
[1] Manage Customers
[2] View Service Catalog
[3] Manage Orders
[4] Manage Payments
[0] Logout
```

Staff can perform daily shop operations but cannot manage user accounts, view profit reports, or permanently delete important records.

## 11. Customer management

Available operations:

- add customer
- view active customers
- search customers
- update customer
- archive customer — admin only
- view archived customers — admin only
- restore customer — admin only
- permanently delete customer — admin only

Validation:

- name must be 2–100 characters
- contact number may contain digits, spaces, `+`, dashes, and parentheses
- contact number must be 7–20 characters if provided

## 12. Services and options

Each service has:

- service name
- base selling price
- base production cost

Each service option has:

- service owner
- option type: `SIZE`, `MATERIAL`, or `PRINT_TYPE`
- option name
- additional price
- additional cost

Example:

```text
T-Shirt base price: PHP 150.00
DTF print type addition: PHP 50.00
Final unit price: PHP 200.00
```

Admin operations:

- add/update/archive/restore/delete services
- add/update/archive/restore/delete service options

Staff can view the active catalog so they can choose correct options when creating orders.

## 13. Order management

Available operations:

- create order
- view active orders
- search orders by customer
- view order details
- update status
- archive/restore/delete orders — admin only

Order statuses:

```text
PENDING   - order was encoded but production has not started
PRINTING  - order is currently being produced
READY     - order is ready for pickup
CLAIMED   - customer already received the order
```

Important rule: an order cannot become `CLAIMED` while it still has a balance. A claimed order is treated as completed and its status/payments can no longer be changed.

## 14. Payment management

Available operations:

- record payment
- view payment history
- correct payment amount — admin only
- delete payment — admin only

Validation and safety rules:

- payment must be greater than zero
- payment cannot exceed the remaining balance
- initial down payment cannot exceed the order total
- payments for a claimed order cannot be changed
- payment correction cannot make total payments exceed the order total

## 15. Sales and profit report

Admin-only report fields:

```text
Total Orders
Total Sales
Payments Collected
Unpaid Balance
Estimated Cost
Estimated Profit
```

Profit formula:

```text
estimated profit = total sales - estimated production cost
```

This is an estimate because the system uses encoded production cost values. It does not include rent, electricity, salaries, tax, or other business expenses.

## 16. Archive, restore, and delete

- **Archive** hides a record from normal active use without deleting it.
- **Restore** returns an archived record to active use.
- **Delete** permanently removes a record.

Permanent deletion may fail when the record is still needed by another record. For example, a customer or user used by existing orders should not be deleted because that would damage transaction history.

## 17. Validation and security implemented

- BCrypt password hashing
- compatibility rehashing for old plaintext group records after successful login
- prepared statements to reduce SQL injection risk
- duplicate username/email checking
- password confirmation checking
- role-based menus
- public registration limited to staff
- protection for the last active admin account
- self-archive/self-delete protection
- customer input validation
- money validation with maximum two decimal places
- service/option matching validation
- overpayment protection
- claimed-order protection
- transactional order creation with initial payment

## 18. Scope

This system covers:

- account registration and login
- customer management
- service/price/cost catalog management
- order creation and status tracking
- payment recording/history
- sales and profit reporting
- archive/restore/delete administration

## 19. Limitations

- console-based only; no GUI windows
- no printed receipt or invoice layout
- no real inventory of raw materials
- no supplier management
- no expense tracking outside production cost
- no customer login portal
- no email verification in the Java console version
- no automatic database backup/restore inside the program
- passwords are visible while typing in many terminal/IDE environments
- designed for one local MySQL/MariaDB server, not multi-branch networking

## 20. Verification performed

The finished solution was compiled and tested for:

- owner login
- staff login
- invalid login rejection
- staff registration
- duplicate username rejection
- password mismatch rejection
- customer creation/update/validation
- correct option matching
- order total computation
- initial down payment
- payment recording
- overpayment rejection
- payment correction/deletion
- claiming prevention while balance remains
- successful claiming after full payment
- payment locking after claiming
- sales/profit report totals
- archive, restore, and delete flows

The verification harness ended with:

```text
CRUD_HARNESS_PASS
```

## 21. Authors

**Lauren Tejada, Miguel Llanes II, Arjay Bermejo, Errol Jay De Paz, Janna Marie Malunes, Jenelyn Mae Malunes**
Student, Programming (Java) NC III, Joysis Tech Voc Inc.
GitHub: [@Renren0015](https://github.com/Renren0015) | B526
GitHub: [@Princeofseconds](https://github.com/Princeofseconds) | B526
GitHub: [@jhayybermejo](https://github.com/jhayybermejo) | B526
GitHub: [@supEJz-wq](https://github.com/supEJz-wq) | B526
GitHub: [@malunesjannamarie-wq](https://github.com/malunesjannamarie-wq) | B526
GitHub: [@jemaevm](https://github.com/jemaevm) | B526


![Lauren Tejada](images/Tejada-Lauren.png)
![Miguel Llanes II](images/Llanes-Miguel-II.png)
![Arjay Bermejo](images/Bermejo-Arjay.png)
![Errol Jay De Paz](images/DePaz-Errol-Jay.png)
![Janna Marie Malunes](images/Malunes-Janna-Marie.png)
![Jenelyn Mae Malunes](images/Malunes-Jenelyn-Mae.png)

---

## 22. Acknowledgements

- Course Instructor: Mr. Jareth Ronquillo, Joysis Tech Voc Inc.

![Sir Jareth Ronquillo](images/sir_jareth.jpg)



