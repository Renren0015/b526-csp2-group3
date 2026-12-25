# Entity Relationship Diagram — Digital Printing Order and Costing System

This document describes the current normalized database design for `printing_db_v2` in the Version 2 finished solution.

## ERD

```mermaid
erDiagram
    USERS ||--o{ ORDERS : encodes
    CUSTOMERS ||--o{ ORDERS : places
    SERVICES ||--o{ SERVICE_OPTIONS : has
    SERVICES ||--o{ ORDERS : "used in"
    SERVICE_OPTIONS ||--o{ ORDERS : "selected as size"
    SERVICE_OPTIONS ||--o{ ORDERS : "selected as material"
    SERVICE_OPTIONS ||--o{ ORDERS : "selected as print type"
    ORDERS ||--o{ PAYMENTS : "paid through"
    USERS ||--o{ PAYMENTS : records

    USERS {
        INT id PK
        VARCHAR username UK
        VARCHAR password
        VARCHAR email UK
        VARCHAR role
        TIMESTAMP created_at
        TINYINT is_archived
    }

    CUSTOMERS {
        INT id PK
        VARCHAR name
        VARCHAR contact_number
        TINYINT is_archived
    }

    SERVICES {
        INT id PK
        VARCHAR name UK
        DECIMAL base_price
        DECIMAL base_cost
        TINYINT is_archived
    }

    SERVICE_OPTIONS {
        INT id PK
        INT service_id FK
        VARCHAR option_type
        VARCHAR name
        DECIMAL add_price
        DECIMAL add_cost
        TINYINT is_archived
    }

    ORDERS {
        INT id PK
        INT customer_id FK
        INT user_id FK
        INT service_id FK
        INT size_option_id FK
        INT material_option_id FK
        INT print_option_id FK
        INT quantity
        DECIMAL unit_price
        DECIMAL unit_cost
        DECIMAL total_amount
        VARCHAR status
        TIMESTAMP created_at
        TINYINT is_archived
    }

    PAYMENTS {
        INT id PK
        INT order_id FK
        INT user_id FK
        DECIMAL amount
        TIMESTAMP paid_at
    }
```

## Entities

### `users`

Stores owner/admin and staff login accounts.

Important fields:

- `username` — unique login name
- `password` — BCrypt password hash, not plain text
- `email` — unique email address
- `role` — `ADMIN` or `STAFF`
- `is_archived` — hides an account without permanently deleting it

Customers do not log in, so customer records are stored separately.

### `customers`

Stores people who make printing orders.

Important fields:

- `name`
- `contact_number`
- `is_archived`

One customer can have many orders.

### `services`

Stores the main printing services and their base prices/costs.

Examples:

- T-Shirt
- Mug
- Sticker

Important fields:

- `base_price` — starting selling price before options
- `base_cost` — starting estimated production cost before options
- `is_archived`

### `service_options`

Stores size, material, and print-type choices belonging to a service.

`option_type` must be one of:

```text
SIZE
MATERIAL
PRINT_TYPE
```

Examples:

- T-Shirt / SIZE / Large
- T-Shirt / MATERIAL / Cotton
- T-Shirt / PRINT_TYPE / DTF
- Mug / PRINT_TYPE / Sublimation
- Sticker / PRINT_TYPE / Print and Cut

Each option can add to the selling price and production cost:

- `add_price`
- `add_cost`

### `orders`

Stores customer printing orders.

Important fields:

- `customer_id` — customer who made the order
- `user_id` — staff/admin account who encoded the order
- `service_id` — selected service
- `size_option_id` — selected size option
- `material_option_id` — selected material option
- `print_option_id` — selected print-type option
- `quantity`
- `unit_price` — final unit price when the order was created
- `unit_cost` — final unit cost when the order was created
- `total_amount`
- `status` — `PENDING`, `PRINTING`, `READY`, or `CLAIMED`

The order stores the final computed `unit_price` and `unit_cost`. This protects old transactions when the owner changes service prices later.

### `payments`

Stores payment history for orders.

Important fields:

- `order_id` — order being paid
- `user_id` — staff/admin account who recorded the payment
- `amount`
- `paid_at`

One order can have many payments.

## Relationships

| Relationship | Cardinality | Meaning |
|---|---:|---|
| `users` → `orders` | 1 to many | One staff/admin account can encode many orders. |
| `customers` → `orders` | 1 to many | One customer can have many orders. |
| `services` → `service_options` | 1 to many | One service can have many size/material/print-type options. |
| `services` → `orders` | 1 to many | One service can be used in many orders. |
| `service_options` → `orders` | 1 to many | One option can be selected in many orders. |
| `orders` → `payments` | 1 to many | One order can have many payments. |
| `users` → `payments` | 1 to many | One staff/admin account can record many payments. |

## Computation notes

Final unit price:

```text
services.base_price
+ size_option.add_price
+ material_option.add_price
+ print_option.add_price
```

Final unit cost:

```text
services.base_cost
+ size_option.add_cost
+ material_option.add_cost
+ print_option.add_cost
```

Total amount:

```text
unit_price × quantity
```

Balance:

```text
total_amount - SUM(payments.amount)
```

## Design notes

- There is no `balance` column in `orders`. Balance is computed from payments so it cannot become inconsistent with payment history.
- Money values use `DECIMAL` instead of floating-point values.
- `is_archived` supports soft deletion for important business records.
- Foreign keys prevent orders/payments from pointing to missing customers, users, services, or options.
- The database design is normalized because service attributes are separated into `services` and `service_options` instead of storing repeated text combinations in one table.
