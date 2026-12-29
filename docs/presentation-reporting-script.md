# Reporting Script — Digital Printing Order and Costing System

This is a suggested speaking script for presenting the **Java console application** and the **responsive web application** for Group 3 Capstone Project 2.

You do not need to memorize it word for word. Use it as a guide and adjust it to your group’s speaking style.

---

## 1. Preparation before presenting

### Java console application

1. Open XAMPP.
2. Start **MySQL/MariaDB**.
3. Open `java-console-app` in IntelliJ IDEA.
4. Run `src/main/java/com/joysistvi/printingapp/App.java`.
5. Prepare these accounts:

| Username | Password | Role |
|---|---|---|
| `owner` | `admin123` | Admin |
| `staff01` | `staff123` | Staff |

### Web application

1. Open the `web-app` folder.
2. Double-click `START_WEBSITE.command`.
3. Wait for the browser to open.
4. Use the same demo accounts.

### Important reminder

The Java application will not log in if XAMPP MySQL is not running. Even correct credentials will appear to fail because the system cannot reach the database.

---

## 2. Introduction

“Good day everyone. Today we will present our Capstone Project 2, the Digital Printing Order and Costing System.”

“This system is designed for a small digital printing shop. Its main purpose is to help the shop record customer orders, compute costs and balances, track production status, record payments, and review sales and profit reports.”

“We prepared two implementations. The first is a Java console application using JDBC and MySQL. The second is a responsive web application using HTML, CSS, JavaScript, Bootstrap, PHP, and SQLite.”

---

## 3. Problem and objective

“In a printing shop, orders can involve different services, sizes, materials, and print types. If these are computed manually, mistakes can happen in the total price, production cost, and remaining balance.”

“Our objective was to create a system that can compute these values automatically and keep transaction records organized.”

“The system also separates staff and owner/admin access. Staff can handle daily transactions, while the owner can manage prices, accounts, payments, and reports.”

---

## 4. System architecture

“The Java application follows a three-tier architecture.”

“First is the presentation tier. This is the console interface. It displays menus, accepts input, and shows results.”

“Second is the business logic tier. This contains validation and business rules, such as computing totals, checking balances, and preventing invalid payments.”

“Third is the data tier. This uses JDBC repositories and SQL statements to save and retrieve records from the database.”

“This separation makes the program easier to understand, debug, and divide among group members.”

---

## 5. Database and entity relationship diagram

“The database uses a normalized design.”

“The `users` table stores owner and staff accounts.”

“The `customers` table stores customer names and contact numbers. Customers do not log in; staff or the owner encodes their orders.”

“The `services` table stores the base service, base selling price, and base production cost.”

“The `service_options` table stores the size, material, and print-type choices. Each option can add price and cost.”

“The `orders` table stores the customer, the user who encoded the order, the selected service and options, quantity, final unit price, final unit cost, total amount, and status.”

“The `payments` table stores the payment history for each order.”

“One important design decision is that we do not store balance as a column. Instead, balance is computed as total amount minus the sum of payments. This prevents the balance from becoming inconsistent with payment history.”

---

## 6. Use-case explanation

“There are two system actors: staff and owner/admin.”

“Staff can register, log in, manage customers, view the service catalog, create orders, update order status, record payments, and view payment history.”

“The owner/admin can perform staff operations and also manage services and options, manage user accounts, correct or delete payments, archive or restore records, and view sales and profit reports.”

“Customers are not system users. They do not log in. Their information is encoded by staff or the owner.”

---

## 7. Java console application demonstration

“Now we will demonstrate the Java console application.”

### Suggested narration while demonstrating

1. “First, we log in as the owner using `owner` and `admin123`.”
2. “After login, the admin dashboard appears. The owner has access to customers, services and options, orders, payments, user accounts, and reports.”
3. “In customer management, we can add, view, search, and update customer records.”
4. “In services and options, the owner can manage base prices, production costs, sizes, materials, and print types.”
5. “When creating an order, the staff selects the customer, service, size, material, print type, quantity, and initial payment.”
6. “The system automatically computes the unit price, total amount, and starting balance.”
7. “For example, a T-Shirt has a base price of 150 pesos. If DTF printing adds 50 pesos, the final unit price becomes 200 pesos. For 10 pieces, the total is 2,000 pesos.”
8. “The order cannot be marked as claimed if it still has a balance. This protects the shop from releasing unpaid orders.”
9. “In payment management, staff can record payments and view payment history. The system rejects overpayments.”
10. “Finally, the owner can open the sales and profit report.”

### Expected sample report

```text
Total Orders       : 3
Total Sales        : PHP 4400.00
Payments Collected : PHP 3100.00
Unpaid Balance     : PHP 1300.00
Estimated Cost     : PHP 2680.00
Estimated Profit   : PHP 1720.00
```

---

## 8. Web application demonstration

“Next, we have the responsive web application. This is an extra-mile companion to the Java console system.”

“The web version uses HTML, CSS, JavaScript, Bootstrap, PHP, and SQLite. SQLite is still SQL, but it stores the database in one local file, so no internet hosting or rented database server is needed for the demonstration.”

### Suggested narration while demonstrating

1. “The home page introduces the system and displays dashboard statistics after login.”
2. “The public order form allows a customer order to be encoded without requiring the customer to create an account.”
3. “The form asks for customer name, contact number, service, size, material, print type, quantity, and down payment.”
4. “The browser shows validation feedback and estimates the total, but PHP still validates and recomputes everything on the server before saving.”
5. “Staff and owner accounts can log in to view orders, record payments, and update statuses.”
6. “The owner can manage services and options, create users, and view the sales and profit report.”
7. “Registration uses simulated email verification. The system writes the verification email to a local demo outbox instead of sending a real email.”
8. “The account is created only after the correct six-digit verification code is entered.”

---

## 9. Validation and security

“Both implementations include validation and safety rules.”

“Passwords are hashed instead of stored as plain text.”

“SQL statements use prepared statements or parameterized queries to reduce SQL injection risk.”

“Duplicate usernames and emails are rejected.”

“Service options must match the selected service.”

“Payments must be greater than zero and cannot exceed the remaining balance.”

“An order cannot be claimed while it still has a balance.”

“Payments for claimed orders are locked to protect completed transactions.”

“The web application also uses CSRF tokens, output escaping, verification-code hashing, and verification attempt limits.”

---

## 10. Scope

“The current system covers customer management, service and option management, order creation, automatic costing, payment recording, order-status tracking, user roles, and sales/profit reports.”

“The Java console version is the main capstone deliverable.”

“The web version demonstrates how the same business process can be presented as a responsive browser-based system.”

---

## 11. Limitations

“The system also has limitations.”

“The Java version is console-based and does not have GUI windows.”

“The system does not print official receipts or invoices.”

“It does not manage raw material inventory or suppliers.”

“Profit is only an estimate based on encoded production cost. It does not include rent, electricity, salaries, taxes, or other expenses.”

“The Java and web versions use separate databases, so their records do not automatically synchronize.”

“The web registration uses a simulated email outbox, not real SMTP email sending.”

“The web version is intended for local classroom demonstration, not public internet deployment.”

---

## 12. Future improvements

“Possible future improvements include real email sending, receipt printing, inventory and supplier management, audit logs, export to PDF or CSV, synchronization between Java and web databases, and deployment to a real web server.”

“If required, the web application may also be rebuilt using a framework such as CodeIgniter, Laravel, or Spring Boot.”

---

## 13. Closing statement

“In conclusion, our Digital Printing Order and Costing System demonstrates how programming, database design, validation, and layered architecture can be applied to a real small-business process.”

“The system reduces manual computation errors, organizes customer orders and payments, protects important business rules, and provides the owner with useful sales and profit information.”

“Thank you for listening. We are now ready for your questions.”

---

## 14. Possible questions and suggested answers

### Why is balance not stored in the database?

“Balance is computed from the total amount and payment records. This prevents the stored balance from becoming different from the actual payment history.”

### Why does the order store unit price and unit cost?

“Those values are copied at the time the order is created. If the owner changes service prices later, old orders remain accurate.”

### Why can an unpaid order not be claimed?

“This is a business rule that protects the shop from releasing products before payment is completed.”

### Why are customers not given accounts?

“This is mainly a shop-side order and costing system. Staff or the owner encodes customer orders, so customer accounts are outside the current scope.”

### Why use SQLite in the web version?

“SQLite is a real SQL database stored in one local file. It is suitable for this local demonstration because it does not require a separate database server or internet hosting.”

### Is the profit exact?

“No. It is an estimate based on the encoded production cost. It does not include other business expenses.”
