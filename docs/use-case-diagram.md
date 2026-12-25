# Use Case Diagram — Digital Printing Order and Costing System

This document describes the implemented use cases for the two system roles: **Staff** and **Owner/Admin**.

## Diagram

```mermaid
flowchart LR
    Staff([Staff])
    Owner([Owner / Admin])

    subgraph System["Digital Printing Order and Costing System"]
        Register["Register staff account"]
        Login["Log in / log out"]
        ManageCustomers["Add, view, search, update customers"]
        ViewCatalog["View service catalog"]
        ManageCatalog["Manage services and options"]
        CreateOrder["Create order with automatic computation"]
        ViewOrders["View and search orders"]
        UpdateStatus["Update order status"]
        RecordPayment["Record payment"]
        PaymentHistory["View payment history"]
        CorrectPayments["Correct or delete payments"]
        ManageAccounts["Manage user accounts"]
        ArchiveRecords["Archive, restore, delete records"]
        ViewReports["View sales and profit report"]
    end

    Staff --> Register
    Staff --> Login
    Staff --> ManageCustomers
    Staff --> ViewCatalog
    Staff --> CreateOrder
    Staff --> ViewOrders
    Staff --> UpdateStatus
    Staff --> RecordPayment
    Staff --> PaymentHistory

    Owner --> Login
    Owner --> ManageCustomers
    Owner --> ViewCatalog
    Owner --> ManageCatalog
    Owner --> CreateOrder
    Owner --> ViewOrders
    Owner --> UpdateStatus
    Owner --> RecordPayment
    Owner --> PaymentHistory
    Owner --> CorrectPayments
    Owner --> ManageAccounts
    Owner --> ArchiveRecords
    Owner --> ViewReports
```

## Actors

### Staff

Staff members handle daily shop transactions.

Allowed use cases:

- register a staff account
- log in and log out
- add, view, search, and update customers
- view active services and service options
- create orders with automatic computation
- view and search orders
- update order production status
- record payments
- view payment history

Staff members cannot:

- manage service prices/costs or service options
- manage user accounts
- archive, restore, or permanently delete important records
- correct or delete payment records
- view sales/profit reports

### Owner / Admin

The owner/admin manages the shop system and business records.

Allowed use cases:

- all staff use cases except public self-registration
- manage services, prices, costs, and options
- manage staff/admin accounts
- archive, restore, and permanently delete records
- correct or delete payment records when necessary
- view sales, balances, costs, and estimated profit reports

### Customer

Customers do not log in. Staff or the owner/admin creates and manages customer records for them.

## Main order flow

1. Staff logs in.
2. Staff adds or searches for a customer.
3. Staff chooses a service.
4. Staff chooses the size, material, and print-type options belonging to that service.
5. Staff enters the quantity.
6. The system computes the unit price and total amount.
7. Staff enters the initial payment or down payment.
8. The system computes the starting balance.
9. The order starts as `PENDING`.
10. Staff updates the status to `PRINTING`, then `READY`.
11. Staff records the remaining payment.
12. When the balance is zero, the order can be marked `CLAIMED`.
13. The owner/admin can view sales, unpaid balances, costs, and estimated profit.

## Important business rules

- A service option must belong to the selected service.
- An order cannot be marked `CLAIMED` while it still has a balance.
- A payment cannot be greater than the remaining balance.
- Payments for a claimed order can no longer be changed.
- Public registration creates `STAFF` accounts only.
- Only the owner/admin can view the sales and profit report.
