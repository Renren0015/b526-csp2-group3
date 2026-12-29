# Capstone 2 Java Project — Q&A Preparation Guide

**Project:** Digital Printing Order and Costing System  
**Main scope:** Java console application using Java 17, JDBC, MySQL/MariaDB, Maven, and 3-tier architecture  
**Purpose of this document:** prepare the group for possible panel/question-and-answer portions.

> Important: Do not memorize these answers word-for-word. Understand the idea, then answer in your own words. A good answer usually has three parts:
>
> 1. **What it does**
> 2. **Why it was designed that way**
> 3. **What would happen if it were removed or changed**

---

# 1. Quick project summary

## 30-second answer

“Our project is a Digital Printing Order and Costing System. It helps a printing shop record customers, manage printing services and options, create orders, compute selling price and production cost, track payments and balances, and generate sales and profit reports for the owner. The main implementation is a Java console application using JDBC and MySQL. We used 3-tier architecture: the console view for presentation, service classes for business rules, and repository classes for database access.”

## Important numbers for the demo data

```text
Orders:             3
Total sales:        PHP 4,400.00
Payments collected: PHP 3,100.00
Unpaid balance:     PHP 1,300.00
Estimated cost:     PHP 2,680.00
Estimated profit:   PHP 1,720.00
```

## Important formulas

```text
unit price = service base price + size add price + material add price + print type add price
unit cost  = service base cost  + size add cost  + material add cost  + print type add cost
total amount = unit price × quantity
paid amount = SUM(payments.amount for the order)
balance = total amount - paid amount
estimated production cost = unit cost × quantity
estimated profit = total sales - estimated production cost
unpaid balance in report = total sales - payments collected
```

## Important file map

| Topic | Important files |
|---|---|
| Main wiring | `App.java` |
| Users/login | `model/User.java`, `UserView.java`, `UserServiceImpl.java`, `UserRepositoryImpl.java` |
| Customers | `model/Customer.java`, `CustomerView.java`, `CustomerServiceImpl.java`, `CustomerRepositoryImpl.java` |
| Services/prices | `model/Service.java`, `ServiceOption.java`, `ServiceView.java`, `CatalogServiceImpl.java`, `ServiceRepositoryImpl.java` |
| Orders/pricing | `model/Order.java`, `OrderView.java`, `OrderServiceImpl.java`, `OrderRepositoryImpl.java` |
| Payments | `model/Payment.java`, `PaymentView.java`, `PaymentServiceImpl.java`, `PaymentRepositoryImpl.java` |
| Reports | `model/SalesReport.java`, `ReportView.java`, `ReportServiceImpl.java`, `ReportRepositoryImpl.java` |

---

# 2. General project questions

## Q1. What problem does your system solve?

A printing shop can receive many small custom orders. Manual computation can cause inconsistent prices, forgotten balances, unclear production status, and difficulty checking sales. Our system organizes customer records, standardizes price computation, records payments, and gives the owner a report.

## Q2. Who are the users of the system?

There are two system actors:

- **Staff** — manages customers, views services, creates/tracks orders, and records payments.
- **Owner/Admin** — has all staff abilities plus service management, user management, payment correction, archive/restore/delete tools, and reports.

Customers are not system users. They do not log in. Staff encodes and manages customer records.

## Q3. What is the main scope of the project?

The main scope is the **Java console application**. It includes customer records, service pricing, order creation, costing, payment tracking, status management, user roles, archive/restore/delete administration, and sales/profit reporting.

## Q4. What is outside the scope?

The system does not include inventory, supplier management, official receipt printing, full accounting, payroll, tax computation, online payments, or public internet deployment. The web app is only a bonus prototype and not the main capstone scope.

## Q5. Why did you choose a printing shop system?

It is a realistic small-business process where computation and tracking are important. Printing orders have variable prices depending on service type, size, material, print type, and quantity. This makes it a good capstone case for database relationships, validation, computation, and transactions.

## Q6. What technologies did you use?

For the main project:

- Java 17
- JDBC
- MySQL/MariaDB through XAMPP
- Maven
- BCrypt for password hashing
- Console-based user interface

## Q7. Why Java console instead of GUI?

The capstone focus is Java programming, JDBC, database connectivity, validation, and layered architecture. A console UI keeps the project focused on those requirements. A GUI or full web deployment can be a future improvement.

## Q8. Is the web app part of the main scope?

No. The web app is an extra-mile prototype to help visualize the process in a browser. The main capstone implementation and grading scope is the Java console application.

---

# 3. Architecture and code design questions

## Q9. What architecture did you use?

We used **3-tier architecture**:

1. **Presentation tier** — `cliview` classes such as `OrderView` and `PaymentView`
2. **Business logic tier** — `service` classes such as `OrderServiceImpl`
3. **Data tier** — `repository` classes plus the MySQL database

The `model` classes are shared data objects passed between layers.

## Q10. Why use 3-tier architecture?

It separates responsibilities. The view handles input/output, the service handles validation and business rules, and the repository handles SQL. This makes the program easier to understand, debug, maintain, and explain.

## Q11. What happens if you remove the service layer?

The view would either call the repository directly or contain business rules itself. Validation and computation would become scattered and duplicated. For example, overpayment protection might be applied in one menu but forgotten in another. The service layer keeps rules consistent.

## Q12. What happens if you remove the repository layer?

SQL would be mixed into service or view classes. Database code would be harder to maintain and reuse. Changing a query could require editing many unrelated classes. The repository layer isolates JDBC and SQL.

## Q13. What happens if you remove the model classes?

We would need to pass many separate primitive values or use unstable structures such as arrays and maps. Model classes give type safety and meaning. For example, an `Order` object clearly contains `customerId`, `quantity`, `totalAmount`, `status`, `paidAmount`, and `balance`.

## Q14. What happens if you remove the console view layer?

The business services could still exist, but users would have no interactive way to use them. The view layer is the user-facing menu and input/output boundary.

## Q15. What is the role of `App.java`?

`App.java` is the entry point and wiring center. It creates the database connection, repositories, services, and views, then injects dependencies through constructors. It routes the user to the correct dashboard based on role.

## Q16. Why use constructor injection?

Constructor injection makes dependencies visible and keeps classes loosely coupled. For example, `OrderServiceImpl` receives the repositories/services it needs instead of creating them itself. This makes the code easier to test, replace, and understand.

## Q17. Why use interfaces such as `OrderService` or `OrderRepository`?

Interfaces define the contract while implementation classes provide the actual behavior. This supports abstraction. The view depends on what the service can do, not how it is implemented internally.

## Q18. What happens if you remove interfaces?

The program can still run if views directly use implementation classes, but it becomes more tightly coupled. Replacing or mocking implementations for testing becomes harder.

## Q19. Why JDBC instead of an ORM framework?

JDBC matches the course objective because it shows direct database connectivity, SQL, prepared statements, result-set mapping, and transactions. An ORM could hide too much of the database work that the capstone is meant to demonstrate.

## Q20. Why Maven?

Maven manages the project structure and dependencies such as the MySQL connector and BCrypt. It also gives a standard way to compile the project.

---

# 4. Database and ERD questions

## Q21. What are the main database tables?

- `users` — staff/admin accounts
- `customers` — customer names and contact numbers
- `services` — base products/services with base price and cost
- `service_options` — size/material/print-type options with additional price/cost
- `orders` — order details, selected options, quantity, final price/cost, total, and status
- `payments` — payments connected to orders

## Q22. Why is the design normalized?

Normalization reduces duplicate data. Customer information is stored once in `customers`, service information once in `services`, and option information once in `service_options`. Orders reference them using foreign keys instead of copying everything manually.

## Q23. Why does `orders` still store final `unit_price` and `unit_cost` if normalization avoids duplication?

This is intentional historical data. When an order is created, the final price and cost are copied into the order. If the admin changes the service price later, old orders should not change. This protects billing accuracy and historical reports.

## Q24. Why is there no `balance` column in the orders table?

Balance is derived data. It is computed as:

```text
balance = total_amount - SUM(payments.amount)
```

If balance were stored separately, it could become inconsistent when payments are added, corrected, or deleted. Computing it from payment rows keeps one source of truth.

## Q25. What is the tradeoff of not storing balance?

The database must sum payment rows when loading orders or reports. For this project size, that cost is acceptable. Data consistency is more important than avoiding a simple aggregate query.

## Q26. Why is `payments` a separate table?

One order can have many payments, such as a down payment and final payment. A separate payment table supports payment history, multiple payment rows, correction, deletion, and audit-like information such as who encoded the payment and when.

## Q27. Why not store total paid directly in the order?

That would duplicate information already represented by payment rows. If a payment is corrected or deleted, the stored total could be forgotten or become inconsistent. Summing payment rows is safer.

## Q28. Why use one `service_options` table instead of separate size/material/print tables?

The three option types have the same structure: service, type, name, additional price, and additional cost. One table avoids duplicating three nearly identical tables. The service layer validates that the selected option belongs to the correct service and correct option type.

## Q29. Is the one-table option design perfect?

It is a practical compromise. Separate tables could be stricter in database structure, but they would add repetition. Our service validation protects the combination in the application layer.

## Q30. What do foreign keys do?

Foreign keys connect related records and protect referential integrity. For example, an order cannot normally reference a customer ID that does not exist. Payments must reference real orders and users.

## Q31. What happens if you remove foreign keys?

Invalid or orphan records become possible. For example, a payment could point to a deleted order, or an order could point to a nonexistent customer. Reports using joins may omit data or become inconsistent.

## Q32. Why not use cascading deletes everywhere?

Cascading deletes can accidentally remove important business history. Archive/restore is safer for normal use. Permanent deletion is intended mainly for unused test or junk records.

## Q33. Why are there `is_archived` columns?

Archiving hides inactive records without deleting history. This is safer for business records because old orders, users, customers, and services may still be needed for reports or audit reference.

## Q34. What is the difference between archive, restore, and delete?

- **Archive** — hides/deactivates a record but keeps it in the database.
- **Restore** — brings an archived record back to active use.
- **Delete** — permanently removes the row if database constraints allow it.

## Q35. Can a used customer/service/user/option always be permanently deleted?

Not reliably. Foreign key constraints protect rows already referenced by orders or payments. Permanent deletion may fail for records with existing dependencies. That is intentional database protection. Archive is the normal safe operation for used records.

## Q36. Is permanent deletion perfectly consistent across modules?

Not perfectly. Orders require archiving before permanent deletion in the service layer, while some other record types rely more directly on database constraints. This is a design inconsistency and possible future improvement. A stricter system would require archive-first deletion consistently for all record types.

---

# 5. Orders and pricing questions — Lauren focus

## Q37. How is an order created?

The staff selects a customer, service, size, material, print type, quantity, and optional initial payment. The system validates the selections, computes the final unit price/cost and total, then inserts the order. If there is an initial payment, it is inserted in the same database transaction.

## Q38. Why validate the option combination?

The selected size, material, and print type must belong to the selected service and must be active. Without this validation, staff could accidentally combine a T-Shirt with a Mug option, causing incorrect pricing and confusing data.

## Q39. What happens if you remove option validation?

Incorrect combinations can be saved. Pricing becomes unreliable, reports become misleading, and the database no longer accurately represents what was ordered.

## Q40. How is unit price computed?

```text
unit price = service base price + size add price + material add price + print type add price
```

## Q41. How is total amount computed?

```text
total amount = unit price × quantity
```

## Q42. Why use `BigDecimal` for money instead of `double`?

`double` is a floating-point type and can produce small rounding errors. Money requires exact decimal arithmetic. `BigDecimal` gives precise control over decimal values and scale.

## Q43. Why limit quantity to 100000?

The cap prevents unrealistic input and reduces the chance of overflow or accidental very large totals. It is a defensive validation rule. A real shop could adjust the limit based on business needs.

## Q44. Why store `unit_cost` in the order?

Cost at the time of sale must be preserved. If production cost changes later, old profit calculations should still reflect the cost when the order was created.

## Q45. What are the order statuses?

```text
PENDING   - encoded but not yet in production
PRINTING  - currently being produced
READY     - ready for pickup/claiming
CLAIMED   - completed and already claimed
```

## Q46. Why can a CLAIMED order no longer change status?

CLAIMED means the transaction is complete. Allowing further changes could rewrite history after completion. Locking it protects payment and production records.

## Q47. Why cannot an order be claimed while it has a balance?

The business rule is that the customer must fully pay before claiming. If claiming were allowed with a balance, collection risk increases and the system cannot guarantee payment completion.

## Q48. What happens if you remove the claim-payment rule?

Orders could be marked CLAIMED even if unpaid. The status would no longer reliably mean the transaction is complete, and collection becomes easier to forget.

## Q49. Does the system enforce forward-only status movement?

No. The system validates allowed statuses and locks CLAIMED orders, but it does not strictly prevent moving backward from READY to PRINTING, for example. That is a limitation and possible future improvement.

## Q50. Why is the initial payment inserted in the same transaction as the order?

The order and first payment are related. If one succeeds and the other fails, the database becomes inconsistent. A transaction makes them atomic: both succeed or both are rolled back.

## Q51. What happens if you remove the transaction?

A partial save becomes possible. For example, an order might exist without its intended initial payment, or payment insertion might fail after the order was already created. The transaction protects consistency.

## Q52. What is `setAutoCommit(false)` for?

It allows multiple SQL statements to be grouped manually. The program only calls `commit()` after all required statements succeed. If an error occurs, `rollback()` cancels the transaction.

## Q53. Why show computation before saving the order?

It lets staff confirm the price, total, payment, and balance before creating a permanent record. This reduces accidental orders.

---

# 6. Payments questions — Arjay focus

## Q54. What rules protect payments?

A payment must:

- belong to an active order;
- be greater than zero;
- have at most two decimal places;
- not exceed the remaining balance;
- not be changed after the order is CLAIMED.

## Q55. Why prevent overpayment?

Overpayment would make the balance negative and complicate refund/change handling. Since the system does not implement refunds or change management, rejecting overpayment is safer.

## Q56. What happens if you remove overpayment protection?

Customers could appear overpaid, balances could become negative, reports would be confusing, and the system would need refund logic that it does not currently have.

## Q57. Why record the user ID in payments?

It records which staff/admin encoded the payment. This supports accountability and payment history display.

## Q58. Why allow admin payment correction?

Encoding mistakes happen. The admin can correct an amount instead of deleting and recreating everything. Correction is restricted to admin because it affects financial records.

## Q59. How does correction avoid overpayment?

The service subtracts the old payment amount from the order’s paid total, adds the proposed corrected amount, and rejects it if the new total paid would exceed the order total.

## Q60. Why can admin delete a payment?

It is intended for correcting mistaken or test payment rows. It is restricted to admin and blocked after claiming. A stronger production system would use an audit trail or reversal entry instead of deletion.

## Q61. Is deleting payments ideal for real accounting?

No. In real accounting, deletion of financial records is risky. A reversal/audit log is better. We included admin deletion as a controlled simplification for the capstone.

## Q62. Why lock payment changes after CLAIMED?

Once the customer has claimed the order, the transaction should be treated as complete. Changing payments afterward could contradict what was collected at completion.

---

# 7. Users, login, and security questions — Jenelyn focus

## Q63. How does login work?

The view asks for username and password. The repository finds the user by username. The service checks that the user exists and is not archived, then compares the typed password with the stored BCrypt hash.

## Q64. Why use BCrypt?

BCrypt is a password-hashing algorithm designed to be slow and salted. It is much safer than storing plain-text passwords because even if database data is exposed, the original passwords are not directly visible.

## Q65. What happens if passwords are stored as plain text?

Anyone who reads the database can immediately use every account. Password reuse also makes the risk bigger because users may use the same password elsewhere.

## Q66. What happens if you remove BCrypt?

Password security becomes much weaker. The database would expose reusable credentials. Removing BCrypt is not acceptable for a real system.

## Q67. Why does registration validate username, email, and password?

Validation prevents malformed input, duplicates, weak/inconsistent entries, and account conflicts. For example, usernames and emails must be unique.

## Q68. Why does public registration create STAFF only?

If public registration allowed ADMIN, anyone could create an owner account and take control of the system. Restricting public registration to STAFF reduces privilege-escalation risk.

## Q69. Is public staff registration still risky?

Yes. In a real production system, registration should require admin approval or invitation. For this capstone, it demonstrates registration while still preventing direct public admin creation.

## Q70. Why protect the last active admin account?

If the last admin is removed, nobody can manage services, users, corrections, or reports. The system prevents removing or archiving the final active admin.

## Q71. Why prevent users from archiving/deleting their own logged-in account?

It avoids immediate account/session contradiction and accidental lockout. Another admin should handle that kind of change.

## Q72. Are console passwords fully hidden?

Not perfectly. Depending on the terminal/IDE, typed passwords may still be visible. This is a limitation of the console environment. A production system should use a secure UI password field.

## Q73. Why does the system sometimes upgrade old plain-text passwords?

There is compatibility logic for old group records. If an old plain-text password successfully matches, it is immediately replaced with a BCrypt hash. This is a migration convenience, not an excuse to keep plain text.

## Q74. Are SQL injections prevented?

User input is normally passed through JDBC `PreparedStatement` parameters instead of concatenating it directly into SQL. This prevents classic SQL injection for those queries.

## Q75. Does `LIKE` search create a security issue?

The keyword itself is still parameterized, so it is not classic SQL injection. However, `%` or `_` typed by a user may act as search wildcards. That affects search behavior, not database command injection. Escaping wildcards could be a future refinement.

---

# 8. Services and prices questions — Janna focus

## Q76. Why does a service have both base price and base cost?

Base price is what the customer pays before option additions. Base cost is the estimated production cost before option additions. Having both allows sales and profit estimation.

## Q77. Why do options have both additional price and additional cost?

An option can increase both what the customer pays and what the shop spends. For example, DTF printing adds selling price but also adds production cost. Tracking both keeps profit computation meaningful.

## Q78. What happens if you remove cost tracking?

The system could still compute sales, but it could not estimate production cost or profit. Reports would become revenue-only and less useful for the owner.

## Q79. What happens if you remove price options?

All orders would use only the base price. This would simplify the system but make it less realistic because printing prices often depend on size, material, or print type.

## Q80. What happens when admin edits a service price?

New orders use the updated computation. Old orders keep their stored final unit price/cost, so historical orders and reports remain accurate.

## Q81. Why can services and options be archived?

A shop may stop offering a service or option without wanting to erase old records. Archiving removes it from active selection while preserving history.

## Q82. Why validate base price and base cost?

Invalid negative or malformed money values would break costing and profit computation. Validation keeps the catalog financially meaningful.

---

# 9. Customers questions — Errol focus

## Q83. Why do customers not log in?

This is a staff-operated shop system, not a customer self-service portal. Customers are records in the system, not account holders.

## Q84. What customer validation exists?

Customer names must be 2–100 characters. Contact numbers are optional but, if present, must be 7–20 characters using digits, spaces, plus signs, dashes, or parentheses.

## Q85. Why validate contact numbers loosely?

Different customers may write numbers in different formats. The validation blocks obviously invalid text but still allows common formatting.

## Q86. What happens if customer validation is removed?

Invalid or unusable records can be saved. This makes orders harder to track and reduces data quality.

## Q87. Why allow customer search?

Staff need to quickly find repeat customers when creating orders. Search by name is practical for a small shop.

## Q88. Why archive a customer instead of deleting them?

A customer may have old orders. Archiving preserves order history while hiding inactive customers from active selection.

## Q89. What happens if a customer with orders is permanently deleted?

The foreign key should normally prevent deletion because orders reference the customer. If constraints were removed, deleting the customer would create orphan or incomplete order records.

---

# 10. Reports questions — Miguel focus

## Q90. What does the sales report show?

It shows total active orders, total sales, payments collected, unpaid balance, estimated production cost, and estimated profit.

## Q91. How is total sales computed?

SQL sums `total_amount` for active orders:

```sql
SUM(o.total_amount)
```

## Q92. How is estimated cost computed?

SQL sums `unit_cost × quantity` for active orders:

```sql
SUM(o.unit_cost * o.quantity)
```

## Q93. How is payments collected computed?

SQL sums payment rows connected to active orders.

## Q94. How is unpaid balance computed in the report?

```text
unpaid balance = total sales - payments collected
```

## Q95. How is estimated profit computed?

```text
estimated profit = total sales - estimated cost
```

## Q96. Why is it called estimated profit?

Because it uses encoded production cost only. It does not include rent, electricity, salary, tax, machine depreciation, ink waste, or other operating expenses.

## Q97. Is the report cash-basis or accrual-basis?

The profit formula is closer to accrual-style because it uses total sales, not only collected cash. If an order is unpaid, its sale still contributes to estimated profit. A cash-basis report would use collected payments and would need a different cost allocation method.

## Q98. What would happen if profit used payments collected instead of total sales?

The current report would become more cash-focused, but it would not answer the same question. For partially paid orders, cash collected may be low even though the sale exists. The current report measures estimated profit on sales; collection is shown separately.

## Q99. Why exclude archived orders from reports?

Archived records are treated as inactive or removed from current operations. Including them would distort current sales unless the owner intentionally wants historical archived data. A future improvement could add report filters.

## Q100. Why use SQL aggregation instead of loading all rows into Java?

SQL aggregation lets the database compute totals efficiently. Java receives only the summarized result instead of processing every row manually.

## Q101. What happens if report SQL is removed?

The system would need to load many rows and compute in Java, or reporting would be unavailable. SQL aggregation is efficient and appropriate for totals.

---

# 11. Security and production-readiness questions

## Q102. Is the system production-ready?

Not fully. It is a strong capstone prototype, but production use would require stronger authentication/session handling, hidden password input, secure configuration, audit logs, backups, concurrency testing, deployment hardening, and possibly a GUI or web interface.

## Q103. Why is the database password empty?

That is the default local XAMPP root setup used for the educational demo. It is not secure for production. A real deployment should use a dedicated database user with a strong password and limited privileges.

## Q104. Why is the database configuration hard-coded?

It is simple and appropriate for a beginner capstone demo, but not ideal for production. A better system would use environment variables or a secure configuration file outside source control.

## Q105. Is the system safe from all security attacks?

No system should claim that. We use prepared statements and BCrypt, but there are still limitations such as local database credentials, console password visibility, no full audit trail, and no advanced access control or rate limiting.

## Q106. Does the system support many simultaneous staff users?

It can connect multiple times, but we did not deeply test concurrent use. The order-creation transaction protects one important multi-step write. However, payment overpayment checks are not using row locks or serializable transactions, so high-concurrency production use would need stronger transaction design.

## Q107. What is the biggest security improvement for the future?

Use a dedicated database account, remove hard-coded credentials, hide password input properly, add audit logs, and enforce stronger admin approval for account creation.

---

# 12. Web app bonus questions

## Q108. Why did you make a web app if the scope is Java?

It is an extra-mile prototype to help visualize the same business process in a browser. It shows how the system could evolve beyond a console interface.

## Q109. Is the web app connected to the same database as Java?

No. The web prototype uses separate SQLite database files. The Java app uses MySQL/MariaDB. Their demo totals were aligned for demonstration, but they are not synchronized live.

## Q110. Why did the web app use SQLite?

SQLite is lightweight and file-based, making the prototype easier to run locally without configuring a separate MySQL schema for the web demo.

## Q111. Why is web email verification simulated?

A real email service/SMTP account was not configured. The simulation demonstrates the intended flow without sending real email.

## Q112. What would be needed to make the web app production-ready?

A proper web server, shared database design, secure session handling, real email service, HTTPS, stronger access control, deployment configuration, and more testing.

---

# 13. “What if we remove or change this?” rapid-fire answers

## Q113. What if we remove or change a design decision?

Use the table below as rapid-fire preparation. The safest pattern is: identify the consequence, then explain why the current design exists.

| Remove/change | Consequence | Best short answer |
|---|---|---|
| Remove service layer | Business rules scattered/duplicated | “The service layer keeps validation and computation consistent.” |
| Remove repository layer | SQL mixed into business/UI code | “The repository isolates JDBC and database access.” |
| Remove models | No type-safe data representation | “Models make data structured and meaningful.” |
| Remove constructor injection | Hidden dependencies and tight coupling | “Injection makes dependencies explicit and replaceable.” |
| Remove foreign keys | Orphan/invalid relationships | “Foreign keys protect referential integrity.” |
| Store balance as a column | Risk of inconsistent totals | “Balance is derived from payment rows, so we compute it.” |
| Remove payments table | No payment history or installment tracking | “One order can have many payments.” |
| Remove overpayment validation | Negative balances/refund ambiguity | “The system rejects overpayment because refunds are not implemented.” |
| Remove transaction | Order/payment partial save risk | “The transaction makes order and first payment atomic.” |
| Remove BCrypt | Passwords exposed/weak security | “BCrypt protects stored credentials using salted hashes.” |
| Allow public ADMIN registration | Privilege escalation | “Public registration is staff-only for safety.” |
| Remove archive flags | Deleting records may damage history | “Archiving preserves business history while hiding inactive records.” |
| Remove unit cost | No profit estimation | “Cost is needed to compute estimated profit.” |
| Remove final stored order price | Old orders change when catalog changes | “Orders preserve the price at time of sale.” |
| Remove option matching validation | Wrong service/option combinations | “Options must belong to the selected service and correct type.” |
| Remove CLAIMED lock | Completed records can be rewritten | “Claimed means complete, so status/payment are locked.” |
| Allow claim with balance | Unpaid orders can be completed | “Full payment is required before claiming.” |
| Remove BigDecimal | Floating-point rounding errors | “Money requires exact decimal arithmetic.” |
| Remove prepared statements | Higher SQL injection risk | “Prepared statements bind user input safely.” |
| Remove foreign-key protection on delete | Used records can disappear and corrupt history | “Delete is for unused/test records; archive is normal.” |
| Remove status validation | Invalid workflow values | “Only PENDING, PRINTING, READY, and CLAIMED are accepted.” |
| Remove customer validation | Bad/unusable customer records | “Validation protects data quality.” |
| Remove report aggregation | Manual, inefficient reporting | “SQL totals are efficient and consistent.” |
| Remove role separation | Staff can access admin powers | “Roles protect sensitive financial and admin functions.” |
| Remove App wiring | Layers are not connected | “App.java constructs and injects dependencies.” |

---

# 14. Difficult/trap questions and safe answers

## Q114. Your system uses console UI. Isn’t that outdated?

“For production, yes, a GUI or web interface would be better. But the capstone objective is to demonstrate Java, JDBC, database design, validation, and 3-tier architecture. The console keeps the focus on those core skills. The web prototype shows that we understand how it could evolve.”

## Q115. Why is your profit not exact?

“It is intentionally called estimated profit. It uses production cost only. Real net profit needs rent, salaries, electricity, taxes, machine depreciation, and other expenses, which are outside the project scope.”

## Q116. Why not store balance for faster reading?

“We chose correctness over a small performance optimization. Balance is derived from payments. If stored separately, a correction or deletion could make it inconsistent. For this system size, computing it with SQL is acceptable.”

## Q117. Why allow admin to delete payments? Isn’t that dangerous?

“It is restricted to admin and blocked after claiming. It is useful for correcting mistaken test or encoding records. However, for real accounting, an audit trail or reversal transaction would be better. We recognize that as a limitation.”

## Q118. Why can public users register staff accounts? Isn’t that insecure?

“It is controlled because public registration cannot create ADMIN. Still, yes, open staff registration would need approval in production. We kept it as a capstone demonstration of registration and validation.”

## Q119. Why are old orders not updated when prices change?

“That is intentional. Orders preserve the price and cost at the time they were created. Otherwise, historical billing and profit reports would change whenever catalog prices are edited.”

## Q120. Why not use enum types in Java and database?

“We use constants and validation for simplicity and compatibility with the group’s schema style. Java enums or database ENUM constraints could improve type strictness and are valid future improvements.”

## Q121. Why does permanent deletion sometimes fail?

“That is usually foreign-key protection. If a record is already referenced by orders or payments, deleting it would damage historical integrity. Archive is the correct operation for used records.”

## Q122. Is that failure a bug?

“Not if it is caused by foreign-key protection; that is the database protecting relationships. However, the user-facing message could be clearer, and archive-first rules could be more consistent across modules. That is a known improvement area.”

## Q123. Why no inventory system?

The group specification focuses on order and costing, not stock management. Inventory requires materials, suppliers, stock-in/stock-out, reorder levels, and waste tracking. That is a separate module and future improvement.

## Q124. Why no printed receipts?

Receipt layout and printer integration are outside the Java JDBC capstone scope. The data needed for receipts exists, so receipt generation can be added later.

## Q125. Why no online payment integration?

Online payments require external APIs, webhook validation, secrets, and security compliance. Our payment module records payments manually as encoded by staff, which matches the small-shop capstone scope.

## Q126. Why use XAMPP?

XAMPP provides an easy local MySQL/MariaDB environment for development and demonstration. It is convenient for students and matches the course environment.

## Q127. What happens if XAMPP MySQL is not running?

The Java application cannot connect to `printing_db_v2`, so login and database operations fail. XAMPP MySQL must be started before running the Java app.

## Q128. Why does login fail when MySQL is off even if the password is correct?

The application cannot reach the database to retrieve the user record, so it cannot verify the password. This is a database availability issue, not wrong credentials. A clearer database error message is a possible improvement.

## Q129. Why separate databases for versions?

We use isolated database names such as `printing_db_v2` and `printing_db_v3` so experiments in one version do not damage another version. This is especially important because Version 3 is a development workspace.

## Q130. Why align sample totals in Java and web if they are separate?

Only for demonstration clarity. It makes it easier to explain the same business scenario. The systems are not synchronized live.

---

# 15. Member-specific preparation

## Lauren — Orders, pricing, architecture

Be ready to explain:

- 3-tier architecture using `User` as an example.
- Why `App.java` uses constructor injection.
- Order creation flow.
- Price/cost formulas.
- Why order and initial payment use a transaction.
- Why CLAIMED orders are locked.
- Why balance is computed, not stored.

Possible question: “What is the most important part of your order module?”

Good answer:

“The most important part is the combination of validation, computation, and transaction safety. The service validates the customer, service, options, quantity, and payment. It computes final price/cost and total. Then the repository saves the order and initial payment in one transaction so related records do not become partially saved.”

## Miguel — Reports

Be ready to explain:

- SQL aggregation.
- Total sales vs collected payments.
- Balance and profit formulas.
- Why profit is estimated.
- Why archived orders are excluded.
- Cash-basis vs accrual-style interpretation.

Possible question: “Why is profit PHP 1,720 in the sample?”

Good answer:

“Because total sales are PHP 4,400 and estimated production cost is PHP 2,680. Estimated profit is 4,400 minus 2,680, which is PHP 1,720. It is an estimate because only encoded production cost is included.”

## Jenelyn — Users and login

Be ready to explain:

- Login flow.
- BCrypt hashing.
- Registration validation.
- Staff-only public registration.
- Last-admin protection.
- Console password visibility limitation.

Possible question: “Why can’t public registration create admin?”

Good answer:

“That would be privilege escalation. Anyone could create an owner account and control users, services, payments, and reports. Public registration is limited to staff, while admin creation is controlled inside admin account management.”

## Janna — Services, prices, ERD

Be ready to explain:

- ERD relationships.
- `services` vs `service_options`.
- Base price/cost and add price/cost.
- Why old orders store final price/cost.
- Why one options table is used.

Possible question: “Why are service options separate from services?”

Good answer:

“A service can have many sizes, materials, and print types. Putting them in a separate table avoids repeating service rows and allows each option to have its own additional price and cost.”

## Arjay — Payments

Be ready to explain:

- Payment validation.
- Overpayment protection.
- Payment history.
- Admin correction/delete.
- CLAIMED locking.

Possible question: “Why not allow overpayment and just treat it as change?”

Good answer:

“Because the system does not implement refund or change tracking. Allowing overpayment would create negative balances and ambiguous financial meaning. Rejecting overpayment keeps records simple and consistent.”

## Errol — Customers and sample showcase

Be ready to explain:

- Customer validation.
- Why customers do not log in.
- Customer CRUD/search/archive.
- Demo flow and expected totals.

Possible question: “Why are customers not users?”

Good answer:

“This is a staff-operated shop system. Customers do not directly use the program. Staff or admin encodes customer records and orders on their behalf.”

---

# 16. Best answering techniques

## If you know the answer

Use this structure:

```text
Direct answer → reason/design benefit → example or consequence
```

Example:

“Balance is not stored because it is derived data. It is computed as total minus the sum of payments. This prevents inconsistency when payments are added or corrected.”

## If you are not sure

Do not invent an answer. Say:

“That is a good question. Based on the current design, my understanding is… but I would need to verify that specific behavior in the code.”

## If the question exposes a real limitation

Do not become defensive. Use this structure:

```text
Acknowledge → explain current reason → state future improvement
```

Example:

“Yes, that is a limitation. For the capstone we simplified it to keep the scope focused. In a production version, we would improve it by adding an audit trail and stricter transaction locking.”

## Avoid saying

- “That is just how it is.”
- “I don’t know.”
- “It is perfect/secure.”
- “That is not important.”
- “We copied it.”

## Better phrases

- “That was a design tradeoff.”
- “The reason is data consistency.”
- “The main benefit is separation of concerns.”
- “That is outside the current scope, but it is a valid future improvement.”
- “The database protects the relationship through foreign keys.”
- “The service layer enforces that business rule.”

---

# 17. Final quick review sheet

Remember these core defense points:

1. **3-tier architecture** separates view, business rules, and database access.
2. **Prepared statements** reduce SQL injection risk.
3. **BCrypt** protects stored passwords.
4. **Transactions** protect order + initial payment consistency.
5. **Balance is computed** to avoid inconsistent duplicate data.
6. **Orders store final price/cost** to preserve historical accuracy.
7. **Payments are separate** because one order can have many payments.
8. **Overpayment is rejected** because refunds/change are not implemented.
9. **CLAIMED locks records** because completed transactions should not be rewritten.
10. **Archive preserves history**; permanent deletion is only for safe/unused records.
11. **Profit is estimated** because it excludes operating expenses.
12. **The web app is a bonus prototype**, not the main scope.

---

# 18. Short mock Q&A drill

Practice answering these in under 20 seconds each:

1. What is your system?
2. Why use 3-tier architecture?
3. Why is balance not stored?
4. How is unit price computed?
5. Why use BigDecimal?
6. Why use BCrypt?
7. Why separate payments from orders?
8. Why use a transaction for order creation?
9. Why can’t a balanced order be claimed?
10. Why is profit only estimated?
11. Why archive instead of delete?
12. Why do old orders keep old prices?
13. What happens if MySQL is off?
14. Why is public registration staff-only?
15. What is the web app’s role?

If you can answer those 15 clearly, you are prepared for most of the Q&A.
