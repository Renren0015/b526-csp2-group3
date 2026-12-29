# Java Console Presentation Script

**Project:** Digital Printing Order and Costing System  
**Scope:** Java console application only  
**Target length:** approximately 10–12 minutes for 6 presenters  
**Slide files:** editable `java-presentation-slides.pptx`; fixed-layout reference `java-presentation-slides-reference.pdf`

> Tip: Do not read every code line. Point to the important line, explain what it does, then move to the next slide.

## Before presenting

1. Start XAMPP MySQL/MariaDB.
2. Open the Java project in IntelliJ:
   `/Users/berabear/Documents/Capstone_Projects/capstone_2/version2-group-specification/finished-solution/java-console-app`
3. Run `App.java`.
4. Prepare the demo accounts:
   - `owner / admin123` — Admin
   - `staff01 / staff123` — Staff
5. Open the editable PPTX in PowerPoint/Keynote, or keep the reference PDF open in Preview/browser.

## Speaking division

| Presenter | Main slide/topic | Target |
|---|---|---:|
| Lauren Tejada | Slides 1–3, 7–8 — architecture entity walkthrough, orders, pricing | 3 minutes |
| Janna Marie Malunes | Slide 4, 12 — ERD, services and prices | 1.5 minutes |
| Jenelyn Mae Malunes | Slide 5, 11 — use case, users and login | 1.5 minutes |
| Errol Jay De Paz | Slide 6, 14 — sample showcase, customers | 1.5 minutes |
| Miguel Llanes | Slides 9–10 — reports | 1.5 minutes |
| Arjay Bermejo | Slide 13 — payments | 1 minute |
| Everyone | Slides 15–16 — scope, limitations, conclusion | 1 minute |

---

## Lauren — Slides 1–3: Opening and architecture

### Slide 1 — Title

“Good day everyone. Our project is the **Digital Printing Order and Costing System**. It is a Java console application that helps a printing shop record customers, create orders, compute prices and costs, track payments, and generate owner reports.

The presentation focuses on the Java console application because that is our main capstone scope. We also have a small web prototype as an extra-mile visualization, but it is not the main system being explained today.”

### Slide 2 — System purpose and flow

“The system follows a simple business flow. First, the staff selects or adds a customer. Then the staff selects a printing service, size, material, print type, quantity, and optional down payment. The system automatically computes the price and balance. The order then moves through PENDING, PRINTING, READY, and CLAIMED.”

Point to the four status cards.

“A CLAIMED order means the transaction is completed. Because of that, the system locks it from further payment or status changes.”

### Slide 3 — How one entity passes through the layers

“Before explaining orders, I will use the **User entity** as an example of our three-tier architecture.

In the presentation tier, `UserView.showLogin()` asks for the username and password. In the business tier, `UserServiceImpl.login()` validates the input and checks the password using BCrypt. In the data tier, `UserRepositoryImpl` uses a prepared SQL statement and maps the database row into a `User` object.”

Point to the wiring code.

“In `App.java`, we create the repository, pass it to the service, and pass the service to the view. This is constructor injection. `App.java` only wires the system together; it does not contain the actual business rules or SQL. The same pattern is repeated for customers, services, orders, payments, and reports.”

Transition: “Janna will explain the database design.”

---

## Janna — Slide 4: ERD

“This is the normalized database design. The center table is `orders`. It connects to `customers`, `users`, `services`, and three rows from `service_options`: size, material, and print type.

The `payments` table is separate so one order can have many payments, such as a down payment and a final payment.

One important design decision is that there is **no balance column** in the orders table. Balance is computed as total amount minus the sum of payments. This prevents the stored balance from becoming inconsistent with the payment records.”

Transition: “Jenelyn will explain the actors and use cases.”

---

## Jenelyn — Slide 5: Use-case diagram

“There are two system actors: staff and owner/admin.

Both staff and admin can manage customers, create and track orders, and record payments. The owner/admin has additional powers: managing services and options, managing user accounts, correcting payments, restoring archived records, and viewing the sales and profit report.

Customers are not system users. They do not log in. Their records are encoded and managed by staff.”

Transition: “Errol will show the expected sample output.”

---

## Errol — Slide 6: Sample run and showcase

“This is the verified sample report output from the Java application. The sample database contains three orders: T-Shirt, Mug, and Sticker orders.

The expected totals are three orders, PHP 4,400 total sales, PHP 3,100 collected payments, PHP 1,300 unpaid balance, PHP 2,680 estimated production cost, and PHP 1,720 estimated profit.

These numbers are useful during the live demo because they let us confirm that the computation, payments, and report are consistent.”

Transition: “I will return the presentation to Lauren for the order and pricing implementation.”

---

## Lauren — Slides 7–8: Orders and Pricing

### Slide 7 — Order data and flow

“For my assigned module, the `Order` model stores the customer ID, staff user ID, service ID, the three selected option IDs, quantity, final unit price, final unit cost, total amount, and status.

The console view collects the input step by step: customer, service, size, material, print type, quantity, and initial payment. Notice that `OrderView` only gathers input. It does not decide the final business rules.”

### Slide 8 — Computation and transaction

“The actual computation happens in the service layer. The final unit price is computed from the service base price plus the size, material, and print-type additions. The total amount is unit price multiplied by quantity.

The service also prevents an initial payment greater than the total amount.”

Point to the transaction code.

“In the repository, the order and initial payment are inserted inside one database transaction. `setAutoCommit(false)` starts the transaction. If both inserts succeed, `commit()` saves them. If either one fails, `rollback()` cancels the operation. This prevents a situation where an order exists but its payment is missing, or a payment exists without a valid order.”

Transition: “Miguel will explain the owner reports.”

---

## Miguel — Slides 9–10: Reports

### Slide 9 — Report SQL and computation

“For reports, SQL is used to total the active orders and payments. `SUM(o.total_amount)` computes total sales. `SUM(o.unit_cost * o.quantity)` computes estimated production cost. The payments subquery totals payment rows connected to active orders.

Java then computes the remaining values: unpaid balance is total sales minus payments collected, and estimated profit is total sales minus estimated cost.”

### Slide 10 — Report output

“The report view displays the totals in a format that the owner can quickly understand. In the verified sample, total sales are PHP 4,400, collected payments are PHP 3,100, unpaid balance is PHP 1,300, estimated cost is PHP 2,680, and estimated profit is PHP 1,720.

This is called estimated profit because it only uses the encoded production cost. It does not include rent, electricity, salary, or tax.”

Transition: “Jenelyn will explain users and login.”

---

## Jenelyn — Slide 11: Users and Login

“For login, the repository first finds the user by username. If the user does not exist or is archived, login fails. If the user exists, the service compares the typed password with the stored BCrypt hash using `BCrypt.checkpw`.

Passwords are not saved as plain text. During registration, the system validates the username, email, password length, confirmation password, duplicate username, and duplicate email. Public registration creates a staff account only, so a public user cannot register as admin.”

Transition: “Janna will explain services and prices.”

---

## Janna — Slide 12: Services and Prices

“The service catalog has two related models. `Service` stores the service name, base selling price, and base production cost. `ServiceOption` belongs to a service and has a type: size, material, or print type.

Each option can add both price and cost. For example, if the T-Shirt base price is PHP 150 and the DTF print type adds PHP 50, the final unit price becomes PHP 200. The same idea is used for cost, which allows the report to estimate profit.”

Transition: “Arjay will explain payments.”

---

## Arjay — Slide 13: Payments

“The payment module protects the system from invalid collection. A payment must be positive and must have at most two decimal places. Most importantly, the payment cannot be greater than the remaining balance.

Payments are also locked when an order is already CLAIMED. If the admin corrects a payment, the service recalculates the total paid amount and makes sure the correction does not create overpayment. Payments are inserted using prepared SQL statements.”

Transition: “Errol will explain customers.”

---

## Errol — Slide 14: Customers

“The customer module validates customer records before saving them. A customer name must be two to one hundred characters. The contact number may contain digits, spaces, plus signs, dashes, and parentheses, with a length of seven to twenty characters.

The repository uses prepared SQL statements for insert and search. Customer operations include add, view, search, update, archive, restore, and delete. Customers themselves do not log in; staff members manage their records.”

---

## Everyone — Slide 15: Scope and limitations

Choose one person, or let each person read one short part.

“To summarize the boundaries of the system, the project covers customer records, service pricing, order computation, payment tracking, role-based access, archive management, and sales/profit reporting.

Its limitations are that it is a console application, not a GUI system. It does not include inventory, suppliers, printed receipts, or complete accounting expenses. Profit is an estimate based on production cost only.”

---

## Everyone — Slide 16: Conclusion

“In conclusion, the Java project demonstrates three-tier architecture, normalized database design, prepared SQL statements, transactions, automatic computation, validation, and role-based access.

The responsive web prototype is only a bonus visualization of the same process. The main capstone scope is the Java console application.

Thank you for listening. We are now ready for questions or the live demonstration.”

---

## Short live demo suggestion — optional

If a live demo is required, keep it under 3 minutes:

1. Login as `owner/admin123`.
2. Open the sales report and show the expected totals.
3. Logout and login as `staff01/staff123`.
4. Show the service catalog.
5. Open one order and explain total, paid amount, and balance.
6. Record a small payment only if time permits.
7. Return to owner and show the updated report.

Do not permanently delete records during the graded demo.
