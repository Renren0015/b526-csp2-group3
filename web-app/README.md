# Digital Printing Order and Costing System — Responsive Web Version

This is the **Version 2 finished web solution** for the Digital Printing Order and Costing System. It is a responsive local web application using HTML, CSS, JavaScript, Bootstrap, PHP, and SQLite SQL.

It is an extra-mile companion to the Java console application. The Java console version remains the main capstone deliverable.

## 1. Main features

- responsive layout for desktop and mobile
- public customer order form
- browser validation using HTML/JavaScript/Bootstrap feedback
- server-side validation using PHP
- normalized service catalog:
  - services
  - size options
  - material options
  - print-type options
- automatic unit price, total, and balance computation
- staff/admin login
- registration with simulated email verification
- local demo email outbox
- order list and order detail pages
- payment recording
- order-status updates
- admin service/price/cost management
- admin user creation
- admin sales/profit report
- optional sample showcase data

## 2. Technologies used

- HTML5
- CSS3
- JavaScript
- Bootstrap 5
- PHP 8
- SQLite through PDO
- SQL schema files

## 3. Important database note

The web application uses SQLite:

```text
database/printing_web.sqlite
```

SQLite is a real SQL database stored in one local file. It does not require XAMPP MySQL, internet hosting, or a rented database server.

The web database is separate from the Java console MySQL database. They follow the same normalized design, but they do **not** automatically share records.

## 4. One-click startup

Open this folder in Finder:

```text
/Users/berabear/Documents/Capstone_Projects/capstone_2/version2-group-specification/finished-solution/web-app
```

Double-click:

```text
START_WEBSITE.command
```

The launcher will:

1. find an available local port from `8088` to `8090`;
2. start the PHP built-in server;
3. open the website in the browser;
4. open the XAMPP control panel only for convenience.

Important: XAMPP Apache/MySQL do **not** need to be started for this web demo because the website uses PHP's built-in server and SQLite.

Keep the Terminal window open while using the website. Press `Ctrl+C` in that window to stop the server.

## 5. Manual startup backup

If the launcher does not open, use Terminal:

```bash
cd "/Users/berabear/Documents/Capstone_Projects/capstone_2/version2-group-specification/finished-solution/web-app"
/Applications/XAMPP/xamppfiles/bin/php -S 127.0.0.1:8088 -t public
```

Then open:

```text
http://127.0.0.1:8088
```

If the port is busy, use another port inside `8088`–`8090`.

## 6. Demo accounts

| Username | Password | Role |
|---|---|---|
| `owner` | `admin123` | `ADMIN` |
| `staff01` | `staff123` | `STAFF` |

Public registration creates only a verified **STAFF** account.

## 7. Page guide

### Home page

`/index.php`

- explains the system
- shows the demo computation for guests
- shows dashboard statistics and recent orders after login

### Create order

`/order.php`

Available to guests and logged-in users because customers do not need accounts.

The form asks for:

- customer name
- contact number
- service
- size option
- material option
- print-type option
- quantity
- down payment

The browser computes an estimated total immediately. PHP recomputes the final values before saving.

For safety, guest-created demo orders are encoded under the sample staff account because the normalized database requires a user ID for each order.

### Orders

`/orders.php`

Requires login.

Displays:

- order number
- customer
- service and selected options
- quantity
- total
- paid/balance
- status
- creation date

### Order detail

`/order_view.php?id=ORDER_ID`

Requires login.

Allows staff/admin to:

- view full order computation
- update status
- record payments
- view payment history

Important rule: `CLAIMED` is rejected while the order still has a balance. Payments for claimed orders are locked.

### Services

`/services.php`

Requires login.

Staff can view the catalog. Admin can:

- add services
- edit services
- delete unused services
- add service options
- edit service options
- delete unused options

### Users

`/users.php`

Admin only.

Allows the owner/admin to create verified staff or admin accounts directly.

### Reports

`/reports.php`

Admin only.

Displays:

- total orders
- total sales
- payments collected
- unpaid balance
- estimated cost
- estimated profit
- order breakdown

## 8. Registration and simulated email verification

Registration flow:

1. user enters username, email, password, and confirmation;
2. PHP validates the input;
3. the password is hashed;
4. a 6-digit verification code is generated;
5. the code is stored only as a hash;
6. the registration remains pending;
7. the simulated email is written to:

```text
database/mail_outbox.log
```

8. the user enters the code;
9. only then is the account inserted into `users`.

Safety features:

- codes expire after 10 minutes
- incorrect attempts are limited
- duplicate usernames/emails are rejected
- new public accounts are always `STAFF`

No real email is sent in the local demo.

## 9. Validation rules

### Customer/order form

- customer name: 2–100 characters
- contact number: 7–20 valid contact characters
- service must exist
- size/material/print type must belong to the selected service
- quantity: whole number from 1 to 100000
- down payment: non-negative, maximum two decimal places
- down payment cannot exceed total amount

### Payment form

- amount must be greater than zero
- amount cannot exceed the remaining balance
- claimed orders cannot receive new payments

### Service form

- service name: 2–100 characters
- base price must be greater than zero
- base cost must be zero or greater
- money values may have at most two decimal places

### Option form

- type must be `SIZE`, `MATERIAL`, or `PRINT_TYPE`
- option name maximum 50 characters
- additional price/cost must be zero or greater

## 10. Computation formulas

```text
unit price = service base price
           + size additional price
           + material additional price
           + print type additional price

unit cost = service base cost
          + size additional cost
          + material additional cost
          + print type additional cost

total amount = unit price × quantity

balance = total amount - sum of payments

estimated profit = total sales - estimated production cost
```

## 11. Optional sample data

The current demo database may already contain showcase records. To reset and reload a fresh demo database:

```bash
cd "/Users/berabear/Documents/Capstone_Projects/capstone_2/version2-group-specification/finished-solution/web-app"
rm database/printing_web.sqlite
/Applications/XAMPP/xamppfiles/bin/php -r 'require "src/bootstrap.php";'
/Applications/XAMPP/xamppfiles/bin/php database/load_sample_data.php
```

Expected sample totals:

```text
Total orders: 3
Total sales: PHP 4400.00
Payments collected: PHP 3100.00
Unpaid balance: PHP 1300.00
Estimated cost: PHP 2680.00
Estimated profit: PHP 1720.00
```

## 12. Scope

This web version demonstrates how the capstone system could become a browser-based application. It covers the main order, costing, payment, service catalog, user, verification, and report workflow.

## 13. Limitations

- not yet connected to the same MySQL database as the Java console application
- not a CodeIgniter implementation
- no real SMTP email sending
- no customer login portal
- no receipt printing
- no inventory or supplier management
- no production hosting configuration
- no archive/restore interface in the web version
- intended for local classroom demonstration, not public internet deployment

## 14. Verification performed

The web solution was tested for:

- homepage loading
- order form loading
- valid order creation
- mismatched service-option rejection
- invalid quantity rejection
- overpayment rejection
- correct total/balance computation
- owner login
- payment recording
- prevention of claiming with balance
- successful claiming after full payment
- payment locking after claiming
- service and option CRUD
- registration verification code generation
- verification completion
- newly verified staff login
- staff restriction from admin reports
- admin report totals

Verification harness results:

```text
WEB_HARNESS_PASS
REGISTRATION_HARNESS_PASS
SERVICE_CRUD_HARNESS_PASS
```
