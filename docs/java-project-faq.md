# Java Project FAQ — Digital Printing Order and Costing System

**Purpose:** concise answers to the most likely questions about the Java console program.  
**Use this for:** quick group review before the presentation or Q&A portion.  
**Companion files:** `java-presentation-slides.pptx`, `java-presentation-script.docx`, `source-photos/`, and the deeper 130-question guide in `comprehensive-qa/`.

> Answer in your own words. A strong answer normally follows this pattern:
>
> **what it does → why it was designed that way → consequence if removed/changed**

---

## A. General project questions

### 1. What is the system?

A Java console application for a printing shop. It records customers, services, orders, and payments; computes selling price, production cost, total, and balance; tracks order status; and generates owner sales/profit reports.

### 2. What problem does it solve?

Manual printing-shop computation can cause inconsistent prices, forgotten balances, and unclear order status. The system standardizes computation and keeps records organized.

### 3. Who uses the system?

- **Staff** — customers, service catalog, orders, and payments.
- **Owner/Admin** — all staff functions plus services/options, user accounts, payment correction, archive tools, and reports.

Customers do not log in because staff encodes orders for them.

### 4. What is the main scope?

The Java console application. The web app is only a bonus prototype for visualization and is not the main scope.

### 5. What technologies are used?

Java 17, JDBC, MySQL/MariaDB, Maven, BCrypt, and a console-based interface.

---

## B. Architecture questions

### 6. What architecture does the program use?

Three-tier architecture:

1. `cliview` — console input/output;
2. `service` — validation and business rules;
3. `repository` — JDBC/SQL database access.

`model` classes carry structured data between layers, while `App.java` wires everything together.

### 7. Why separate the service layer?

The service layer keeps business rules consistent. Without it, validation and computation would be scattered across menus or duplicated in multiple classes.

### 8. Why separate the repository layer?

The repository isolates SQL and JDBC. If database code were mixed into views/services, the program would be harder to maintain and debug.

### 9. What does `App.java` do?

It creates the database connection, repositories, services, and views; injects dependencies through constructors; and routes users to admin or staff dashboards after login.

### 10. Why use constructor injection?

It makes dependencies explicit and keeps classes loosely coupled. For example, `UserServiceImpl` receives a `UserRepository` instead of creating database code internally.

---

## C. Database and ERD questions

### 11. What are the main tables?

`users`, `customers`, `services`, `service_options`, `orders`, and `payments`.

### 12. Why is `payments` separate from `orders`?

One order can have many payments, such as a down payment and final payment. A separate table preserves payment history and supports correction/admin review.

### 13. Why is there no balance column in `orders`?

Balance is derived data:

```text
balance = total_amount - SUM(payments.amount)
```

Computing it avoids inconsistent duplicate data when payments are added, corrected, or deleted.

### 14. Why do orders store final `unit_price` and `unit_cost`?

To preserve historical accuracy. If service prices/costs change later, old orders should still show the price and cost at the time they were created.

### 15. Why use one `service_options` table?

Size, material, and print type share the same fields. One table avoids repeating three similar tables. The service layer validates that each selected option belongs to the correct service and type.

### 16. What do foreign keys protect?

They prevent invalid relationships, such as a payment pointing to a nonexistent order or an order pointing to a nonexistent customer.

### 17. Why archive instead of delete?

Archive preserves business history while hiding inactive records. Permanent deletion is only safe for unused/test records because foreign keys protect rows already referenced by orders or payments.

---

## D. Orders and pricing questions

### 18. How is the price computed?

```text
unit price = base price + size addition + material addition + print type addition
total amount = unit price × quantity
```

Cost uses the same pattern, but with base cost and option add-cost values.

### 19. Why use `BigDecimal` for money?

`double` can cause floating-point rounding errors. `BigDecimal` provides exact decimal arithmetic for currency.

### 20. Why validate service/option combinations?

Without validation, staff could combine a T-Shirt with a Mug option, causing incorrect pricing and misleading records.

### 21. Why use a transaction when creating an order?

The order and initial payment must succeed together. `setAutoCommit(false)` groups them; `commit()` saves both, while `rollback()` cancels the operation if one fails.

### 22. What are the order statuses?

`PENDING`, `PRINTING`, `READY`, and `CLAIMED`.

### 23. Why cannot an order with balance be claimed?

Because full payment is required before completion. Otherwise, unpaid orders could be marked as finished and collection could be forgotten.

### 24. Why are CLAIMED orders locked?

CLAIMED means completed. Locking prevents payment or status changes from rewriting finished transaction history.

---

## E. Payment questions

### 25. What payment validation exists?

Payments must be positive, have at most two decimal places, belong to an active order, and not exceed the remaining balance.

### 26. Why reject overpayment?

The system does not implement refund/change tracking. Allowing overpayment would create negative balances and unclear financial meaning.

### 27. Why record which user encoded a payment?

For accountability and payment history. The payment record knows which staff/admin encoded it and when.

### 28. Why can admin correct payments?

Encoding mistakes happen. Correction is admin-only because it affects financial records. The service also checks that the correction will not create overpayment.

### 29. Is deleting payments ideal for real accounting?

No. It is a controlled capstone simplification. A production system should prefer reversal entries and audit logs instead of deleting financial records.

---

## F. Users and security questions

### 30. How does login work?

The repository finds the user by username. The service checks that the account exists and is not archived, then verifies the typed password against the stored BCrypt hash.

### 31. Why use BCrypt?

BCrypt stores passwords as salted hashes instead of plain text. If the database is exposed, the original passwords are not immediately visible.

### 32. Why is public registration staff-only?

If public users could register as admin, anyone could gain full control. Staff-only registration reduces privilege-escalation risk.

### 33. Is public staff registration production-safe?

Not fully. In production, staff registration should require admin approval or invitation. The current design is a controlled capstone demonstration.

### 34. Why protect the last active admin?

Without an admin, nobody can manage users, services, payment corrections, or owner reports.

### 35. Are SQL injections prevented?

User input is normally sent through JDBC `PreparedStatement` parameters, which prevents classic SQL injection for those queries.

### 36. What security limitations remain?

Local XAMPP credentials, visible console typing in some environments, no rate limiting, no full audit trail, and no production deployment hardening.

---

## G. Reports questions

### 37. What does the owner report show?

Total active orders, total sales, payments collected, unpaid balance, estimated production cost, and estimated profit.

### 38. How is profit computed?

```text
estimated profit = total sales - estimated production cost
```

### 39. Why is it called estimated profit?

It only uses encoded production cost. It excludes rent, salary, electricity, tax, machine depreciation, waste, and other operating expenses.

### 40. Is report profit cash-basis?

No. It is closer to accrual-style because it uses total sales, even if some orders are not fully collected yet. Collection is shown separately as payments collected and unpaid balance.

### 41. Why exclude archived orders?

Archived orders are treated as inactive for current operational reporting. A future improvement could add filters for historical archived data.

---

## H. Common “why was it made that way?” answers

### 42. Why console instead of GUI?

The capstone focuses on Java, JDBC, database design, validation, and architecture. A GUI would add interface complexity without improving the core database demonstration.

### 43. Why JDBC instead of an ORM?

JDBC demonstrates direct SQL, prepared statements, result mapping, and transactions — skills expected in the capstone.

### 44. Why local XAMPP MySQL?

It is convenient for the course environment and local demonstration. Production would need a secured database server and dedicated credentials.

### 45. Why are database credentials simple/local?

They match the local XAMPP educational setup. This is not production-safe; a real system should use environment configuration and a dedicated database user.

### 46. Why is the web app separate?

It is an extra-mile prototype. It uses a separate SQLite database and is not synchronized live with the Java MySQL system.

---

## I. Quick “what if removed?” defense answers

| Removed/changed | Short defense answer |
|---|---|
| Service layer | Business rules would become scattered and duplicated. |
| Repository layer | SQL would mix with UI/business logic. |
| Foreign keys | Invalid/orphan relationships could be saved. |
| Stored balance column | Could become inconsistent after payment changes; computed balance is safer. |
| Payments table | No payment history or installment support. |
| Transaction | Order/payment partial-save risk. |
| BCrypt | Passwords would be exposed or weakly protected. |
| Overpayment check | Negative balances/refund ambiguity. |
| CLAIMED lock | Completed records could be rewritten. |
| Final stored order price | Old orders would change when catalog prices change. |
| Role separation | Staff could access sensitive admin/financial functions. |
| Prepared statements | Higher SQL injection risk. |
| Archive flag | Deleting records could damage business history. |

---

## J. Member quick preparation

- **Lauren:** architecture using the User entity; order flow; pricing formulas; transaction.
- **Miguel:** SQL aggregation; report formulas; estimated profit; collection vs sales.
- **Jenelyn:** login flow; BCrypt; registration validation; role protection.
- **Janna:** ERD; services/options; base/additional price and cost.
- **Arjay:** payment validation; overpayment; correction; CLAIMED locking.
- **Errol:** customer validation; customer lifecycle; sample run totals.

---

## K. Final review numbers

```text
Orders:             3
Total sales:        PHP 4,400.00
Payments collected: PHP 3,100.00
Unpaid balance:     PHP 1,300.00
Estimated cost:     PHP 2,680.00
Estimated profit:   PHP 1,720.00
```

Remember: **Do not claim the system is perfect.** If a limitation is exposed, acknowledge it, explain the capstone design choice, then mention the correct future improvement.
