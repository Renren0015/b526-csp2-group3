# Sample Program Run — Version 2 Finished Solution

This document summarizes the verified sample runs used in the presentation. The raw captured output is stored in `raw-captures/`.

## 1. Java console application

### Input sequence

1. Choose `[1] Login`.
2. Enter username `owner`.
3. Enter password `admin123`.
4. Choose `[6] View Sales and Profit Report`.
5. Log out and exit.

### Verified output

```text
Welcome, owner (ADMIN).

SALES AND PROFIT REPORT
Total Orders       : 3
Total Sales        : PHP 4400.00
Payments Collected : PHP 3100.00
Unpaid Balance     : PHP 1300.00
Estimated Cost     : PHP 2680.00
Estimated Profit   : PHP 1720.00
```

Raw capture:

```text
raw-captures/java-sample-run.txt
```

## 2. Responsive web application

### Verification sequence

1. Start the PHP built-in server.
2. Open the home page.
3. Open the public order form.
4. Log in as `owner / admin123` through the actual web login form.
5. Open the admin sales and profit report.

### Verified output

```text
Homepage loaded: YES
Order form loaded: YES
Owner login successful: YES
Admin report loaded: YES

Orders: 3
Sales: PHP 4,400.00
Collected: PHP 3,100.00
Balance: PHP 1,300.00
Cost: PHP 2,680.00
Profit: PHP 1,720.00
```

Raw capture:

```text
raw-captures/web-sample-run.txt
```

## 3. Sample data meaning

The sample data contains three orders with different statuses and payment states:

| Order | Customer | Service | Quantity | Total | Paid | Balance | Status |
|---:|---|---|---:|---:|---:|---:|---|
| 1 | Maria Santos | T-Shirt / Large / Cotton / DTF | 10 | PHP 2000.00 | PHP 1000.00 | PHP 1000.00 | PRINTING |
| 2 | Juan Cruz | Mug / 11oz / Ceramic / Sublimation | 12 | PHP 1800.00 | PHP 1800.00 | PHP 0.00 | CLAIMED |
| 3 | Ana Reyes | Sticker / 2x2 in / Vinyl / Print and Cut | 200 | PHP 600.00 | PHP 300.00 | PHP 300.00 | PENDING |

## 4. Demonstration note

For the Java application, XAMPP MySQL/MariaDB must be running before login. For the web application, XAMPP MySQL is not required because the web demo uses SQLite.
