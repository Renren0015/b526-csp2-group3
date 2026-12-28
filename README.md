# Digital Printing Order and Costing System

A Java console application for a small printing shop. Staff and administrators record customers, configure printing services, calculate order costs and prices, track production, and record payments. Administrators can also manage accounts and review sales and estimated profit.

Customers do not log in. Shop personnel enter their information and orders.

## Technologies

| Component | Technology |
|---|---|
| Language | Java 17 |
| Interface | Console / terminal |
| Database | MySQL or MariaDB |
| Data access | JDBC, MySQL Connector/J |
| Build | Maven |
| Password hashing | BCrypt (jBCrypt) |

## Three-tier architecture

```text
cliview      Presentation: menus, input and output
    ↓
service      Business logic: validation, calculations and rules
    ↓
repository   Data access: JDBC queries and row mapping
    ↓
MySQL / MariaDB
```

The `model` package contains the data objects. The `config` package provides database connections. `App.java` constructs the repositories, services and views and starts the application.

## Project structure

```text
b526-csp2-group3/
├── pom.xml
├── database/
│   ├── printing_db.sql
│   └── sample_data.sql
├── docs/
│   ├── erd.md
│   ├── use-case-diagram.md
│   └── sample-showcase.md
├── images/
└── src/main/java/com/joysistvi/printingapp/
    ├── App.java
    ├── cliview/
    ├── config/DbConnection.java
    ├── model/
    ├── repository/
    └── service/
```

## Database design

The application connects to `printing_db`.

| Table | Purpose |
|---|---|
| `users` | Administrator and staff accounts |
| `customers` | Customer names and contact numbers |
| `services` | Base selling prices and production costs |
| `service_options` | Size, material and print-type options with additional prices and costs |
| `orders` | Customer, user, service, selected options, quantity, prices and production status |
| `payments` | Payments associated with orders and the user recording them |

See the [ERD](docs/erd.md), [use case diagram](docs/use-case-diagram.md) and [showcase guide](docs/sample-showcase.md) for supporting documentation.

## Getting started

### Requirements

- JDK 17
- Maven, or IntelliJ IDEA with Maven support
- A running MySQL/MariaDB server, such as XAMPP, on port 3306

### 1. Set up the database

Start MySQL/MariaDB. For a new local installation, create the database and import the dump from the project root:

```bash
mysql -u root -p -e "CREATE DATABASE printing_db CHARACTER SET utf8mb4;"
mysql -u root -p printing_db < database/printing_db.sql
```

Use your own database username and password. If the local root account has no password, omit `-p`. You can also create `printing_db` in phpMyAdmin, select it, and import `database/printing_db.sql`.

The dump contains tables and existing records. Back up an existing database before importing, and avoid importing into a populated database.

**Sample-data note:** `database/sample_data.sql` currently selects `printing_db_v2`, while the application connects to `printing_db`. It also contains IDs that may conflict with records already in the dump. Do not import it directly into your working database. Review and reconcile the database name and IDs in a separate test database before using it.

### 2. Check the connection

Open `src/main/java/com/joysistvi/printingapp/config/DbConnection.java` and check the settings for your local server:

```java
private static final String URL = "jdbc:mysql://localhost:3306/printing_db";
private static final String USERNAME = "root";
private static final String PASSWORD = "";
```

Use the appropriate credentials for your environment. Avoid committing real passwords.

### 3. Run the application

In IntelliJ IDEA, open the project root, allow Maven to import dependencies, and run `App.java`.

Alternatively, from the project root:

```bash
mvn compile exec:java
```

The Maven configuration specifies `com.joysistvi.printingapp.App` as the main class.

The SQL dump includes administrator usernames `renren` and `owner` and staff usernames `staff` and `staff01`. Passwords are stored as hashes. If you do not know the local credentials, use an authorized administrator account to manage users or register a new staff account from the startup menu.

## Using the application

### Startup menu

```text
[1] Login
[2] Register Staff Account
[0] Exit
```

Login checks the stored password. Registration asks for a username, email, password and confirmation and creates a staff account. Duplicate usernames and emails are rejected.

### Administrator dashboard

```text
[1] Manage Customers
[2] Manage Services and Options
[3] Manage Orders
[4] Manage Payments
[5] Manage User Accounts
[6] View Sales and Profit Report
[0] Logout
```

### Staff dashboard

```text
[1] Manage Customers
[2] View Service Catalog
[3] Manage Orders
[4] Manage Payments
[0] Logout
```

### Customers and catalog

Add, view, search and update customers. Administrators can also archive, restore and permanently delete customer records where database constraints allow.

Each service has a base price and cost. Its options have a type (`SIZE`, `MATERIAL` or `PRINT_TYPE`), name, additional price and additional cost. Administrators maintain the catalog. Staff can view active entries.

### Orders

Create an order by selecting an active customer, service, matching size, material and print type, and a quantity. An initial payment can be entered. The system calculates the order totals and starts the order as `PENDING`.

| Status | Meaning |
|---|---|
| `PENDING` | Order has been entered |
| `PRINTING` | In production |
| `READY` | Ready for pickup |
| `CLAIMED` | Customer has received the order |

Orders can be viewed, searched by customer and updated. An order must have no outstanding balance before it can be marked claimed. Claimed orders cannot change status or payments. Administrators can archive, restore and delete orders subject to validation and database constraints.

### Payments

Record payments and view payment history. Administrators can correct or delete payments on eligible orders. Payments must be positive and cannot exceed the remaining balance. An initial payment may be zero.

### Calculations and reports

```text
unit price = base price + size addition + material addition + print-type addition
unit cost  = base cost  + size cost     + material cost     + print-type cost
total      = unit price × quantity
balance    = total − sum of payments
profit     = total sales − estimated production cost
```

The administrator report shows total orders, sales, payments collected, unpaid balance, estimated cost and estimated profit. Profit is an estimate based on encoded production costs and excludes other operating expenses.

## Validation and access

- BCrypt hashes new passwords. The login service also supports rehashing legacy plaintext passwords after a successful login.
- Public registration creates staff accounts only.
- User management protects the current administrator account and the last active administrator from specified removal actions.
- Order creation checks that selected options belong to the service and have the required types.
- Monetary inputs are validated to at most two decimal places.
- Archiving hides records from active lists. Restoring returns them to active use. Deletion is permanent and may be blocked by related records.

## Scope and limitations

The system is intended for a local console workflow. It has no graphical interface, customer login portal, printed invoice layout, raw-material inventory, supplier management, expense tracking or built-in database backup. Email verification is not implemented. Password input may be visible in some terminals and IDE consoles.

## Troubleshooting

| Problem | What to check |
|---|---|
| Communications link failure | Start the database server and check the host and port. |
| Access denied | Verify the username, password and database permissions in `DbConnection.java`. |
| Unknown database `printing_db` | Create the database and import the SQL dump. |
| Table already exists | Check the selected database and back up existing data before importing. |
| Maven command unavailable | Install Maven or run through IntelliJ IDEA. |
| Login failed | Check the username, password and whether the account is archived. |
