# Digital Printing Order and Costing System

Group 3 Capstone Project 2 — Java console application using JDBC, MySQL/MariaDB, and 3-tier architecture.

## 1. Purpose

This system helps a small digital printing shop:

- manage customer records;
- manage printing services, prices, and production costs;
- create customer orders;
- compute totals and balances automatically;
- record payments;
- track order production status;
- view sales, cost, and profit reports.

Customers do not log in. Staff or the owner encodes customer and order information.

## 2. Technologies

- Java 17
- JDBC
- MySQL/MariaDB
- Maven
- jBCrypt for password hashing
- Console/terminal interface

## 3. Architecture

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

## 4. Database

The shared group database name is:

```text
printing_db
```

Main tables:

- `users` — owner/staff accounts
- `customers` — customer records
- `services` — base service price/cost
- `service_options` — size, material, and print-type options
- `orders` — printing orders and computed transaction values
- `payments` — payments connected to orders

Important: importing `database/printing_db.sql` recreates `printing_db`. Back up existing data first if the database already contains records.

## 5. Database setup with XAMPP

1. Open XAMPP.
2. Start MySQL/MariaDB.
3. From the project folder, run:

```bash
/Applications/XAMPP/xamppfiles/bin/mysql -u root < database/printing_db.sql
```

Optional demonstration records:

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

## 6. Demo accounts

| Username | Password | Role |
|---|---|---|
| `owner` | `admin123` | Admin |
| `staff01` | `staff123` | Staff |

Public registration creates a staff account only.

## 7. Running the program

1. Open the project folder in IntelliJ IDEA.
2. Let Maven load the dependencies.
3. Open:

```text
src/main/java/com/joysistvi/printingapp/App.java
```

4. Run the `main` method.

## 8. Main features

### Accounts

- login/logout
- staff registration
- password confirmation
- BCrypt password hashing
- admin and staff role-based menus

### Customers

- add, view, search, and update customers
- admin archive, restore, and permanent delete

### Services and options

- service base price and base cost
- size/material/print-type additional price/cost
- admin catalog management
- staff catalog viewing

### Orders

- create orders from active services/options
- automatic unit price, unit cost, total, and balance computation
- status tracking: `PENDING`, `PRINTING`, `READY`, `CLAIMED`
- unpaid orders cannot be claimed

### Payments

- record payments
- view payment history
- reject overpayment
- admin correction/deletion before claiming
- payment lock after claiming

### Reports

- total orders
- total sales
- payments collected
- unpaid balance
- estimated cost
- estimated profit
- Miguel's patch adds an order payment breakdown showing which orders still have balance

## 9. Validation and safety rules

- duplicate usernames/emails are rejected
- public registration creates staff only
- service options must belong to the selected service
- quantity must be positive
- payment must be greater than zero
- payment cannot exceed the remaining balance
- initial down payment cannot exceed the total
- claimed orders cannot receive payment/status changes
- the last active admin account is protected
- SQL operations use prepared statements
- order creation and initial payment use a database transaction

## 10. Scope

Included:

- customer management
- service/price/cost catalog
- order creation and tracking
- payment recording
- sales/profit reporting
- account management
- archive/restore/delete administration

## 11. Limitations

- console-based only; no GUI windows
- no printed receipt/invoice layout
- no raw-material inventory
- no supplier management
- no customer login portal
- no email verification in the Java console version
- no automatic backup/restore inside the program
- designed for a local classroom MySQL/MariaDB setup

## 12. Verification

This branch was checked for successful compilation. During local development, the implementation was also tested for login, order computation, payment validation, overpayment rejection, claiming rules, reports, and archive/restore behavior.
