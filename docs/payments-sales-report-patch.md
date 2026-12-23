# Payments and Sales Report Patch

Author: Miguel R. Llanes II

## Contribution

This patch improves the owner sales report by adding an order-by-order payment breakdown. The breakdown shows the customer, service, total amount, amount paid, remaining balance, estimated profit, and current status for every active order.

## Purpose

The summary report already showed the shop-wide totals, but it did not immediately show which orders still had unpaid balances. This patch helps the owner identify unpaid orders without opening each order one by one.

## Main files changed

- `src/main/java/com/joysistvi/printingapp/cliview/ReportView.java`
- `src/main/java/com/joysistvi/printingapp/App.java`

## Verification

The patched project compiles successfully. During local verification, the report displayed the expected order payment breakdown using the sample data.
