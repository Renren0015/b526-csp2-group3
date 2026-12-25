# Sample Showcase Guide

This guide explains how to demonstrate the finished Java console application.

## 1. Demo accounts

The main schema inserts these demo accounts:

| Username | Password | Role |
|---|---|---|
| `owner` | `admin123` | `ADMIN` |
| `staff01` | `staff123` | `STAFF` |

Public registration creates additional `STAFF` accounts only. This prevents a newly registered user from giving themselves owner/admin access.

## 2. Optional demo data

For a richer demonstration, import:

```text
database/sample_data.sql
```

The sample data creates these orders:

| Order | Customer | Service/options | Quantity | Total | Paid | Balance | Status |
|---:|---|---|---:|---:|---:|---:|---|
| 1 | Maria Santos | T-Shirt / Large / Cotton / DTF | 10 | PHP 2000.00 | PHP 1000.00 | PHP 1000.00 | PRINTING |
| 2 | Juan Cruz | Mug / 11oz / Ceramic / Sublimation | 12 | PHP 1800.00 | PHP 1800.00 | PHP 0.00 | CLAIMED |
| 3 | Ana Reyes | Sticker / 2x2 in / Vinyl / Print and Cut | 200 | PHP 600.00 | PHP 300.00 | PHP 300.00 | PENDING |

Expected owner/admin report totals from the sample data:

```text
Total Orders       : 3
Total Sales        : PHP 4400.00
Payments Collected : PHP 3100.00
Unpaid Balance     : PHP 1300.00
Estimated Cost     : PHP 2680.00
Estimated Profit   : PHP 1720.00
```

## 3. Registration demonstration

1. Run the application.
2. Choose `[1] Login` first and show that a wrong password fails.
3. Return to the startup menu.
4. Choose `[2] Register Staff Account`.
5. Enter a new username, email, password, and password confirmation.
6. Log in using the newly registered account.
7. Show that the staff dashboard opens.

Useful negative tests:

- registering an existing username should fail;
- registering an existing email should fail;
- entering different password confirmation values should fail;
- entering a password shorter than 4 characters should fail;
- logging in with a wrong password should fail.

## 4. Staff demonstration flow

Log in as `staff01` or as a newly registered staff account.

Suggested flow:

1. Open `[1] Manage Customers`.
2. View active customers or search for Maria Santos.
3. Add a new customer if you want a live demonstration.
4. Go back to the staff dashboard.
5. Open `[2] View Service Catalog` and show services/options.
6. Open `[3] Manage Orders`.
7. View active orders and open order details.
8. Create an order if demonstrating live computation.
9. Update an order status.
10. Open `[4] Manage Payments`.
11. Record a payment for an order with balance.
12. View the payment history.
13. Show that staff cannot manage user accounts, service prices, archived records, payment correction/deletion, or profit reports.

## 5. Owner/admin demonstration flow

Log in as `owner`.

Suggested flow:

1. Open `[1] Manage Customers` and show customer records.
2. Open `[2] Manage Services and Options` and show service price/cost values.
3. Open `[3] Manage Orders` and show order statuses.
4. Open `[4] Manage Payments` and show payment history.
5. Optionally demonstrate admin-only payment correction using test data.
6. Open `[5] Manage User Accounts` and show account management.
7. Open `[6] View Sales and Profit Report`.
8. Compare the totals with the expected sample report above.

## 6. Best live demo order

A simple live demonstration is:

1. Register a new staff account.
2. Log in as that staff account.
3. Add a customer.
4. Create an order for 10 T-Shirts using Large, Cotton, and DTF.
5. Show that the system computes:

```text
T-Shirt base price: PHP 150.00
DTF addition      : PHP 50.00
Unit price        : PHP 200.00
Quantity          : 10
Total             : PHP 2000.00
```

6. Enter a down payment, such as PHP 1000.00.
7. Save the order as `PENDING`.
8. Update the status to `PRINTING`.
9. Try marking it as `CLAIMED` while it still has balance; the system should reject it.
10. Record the remaining payment.
11. Mark the order as `READY`, then `CLAIMED`.
12. Log in as owner/admin and open the sales/profit report.

## 7. Computation examples

### T-Shirt order

```text
Base price: PHP 150.00
DTF print type addition: PHP 50.00
Final unit price: PHP 200.00

Base cost: PHP 100.00
DTF print type cost addition: PHP 30.00
Final unit cost: PHP 130.00
```

### Mug order

```text
Mug base price: PHP 150.00
Sublimation addition: PHP 0.00
Final unit price: PHP 150.00
```

### Sticker order

```text
Sticker base price: PHP 3.00
Print and Cut addition: PHP 0.00
Final unit price: PHP 3.00
```

## 8. Cleanup note

If the live demo creates test records, archive or delete them afterward unless the group wants to keep them as demonstration data. Remember that permanent deletion may be rejected when records are already connected to orders or payments.
