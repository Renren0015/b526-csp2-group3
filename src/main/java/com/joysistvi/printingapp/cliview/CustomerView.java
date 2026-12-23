package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.Customer;
import com.joysistvi.printingapp.service.CustomerService;
import java.util.List;

/**
 * Console menu for customer management.
 */
public class CustomerView {

    private final ConsoleView console;
    private final CustomerService customerService;

    public CustomerView(ConsoleView console, CustomerService customerService) {
        this.console = console;
        this.customerService = customerService;
    }

    public void showMenu(boolean isAdmin) {
        boolean back = false;
        while (!back) {
            console.printHeader("CUSTOMER MANAGEMENT");
            System.out.println("[1] Add Customer");
            System.out.println("[2] View Active Customers");
            System.out.println("[3] Search Active Customers");
            System.out.println("[4] Update Customer");
            if (isAdmin) {
                System.out.println("[5] Archive Customer");
                System.out.println("[6] View/Search Archived Customers");
                System.out.println("[7] Restore Customer");
                System.out.println("[8] Permanently Delete Customer");
            }
            System.out.println("[0] Back");

            int choice = console.promptMenuChoice();
            switch (choice) {
                case 1 -> addCustomer();
                case 2 -> printCustomers(customerService.getActiveCustomers(), "ACTIVE CUSTOMERS");
                case 3 -> searchCustomers(false);
                case 4 -> updateCustomer();
                case 5 -> {
                    if (isAdmin) archiveCustomer(); else invalidChoice();
                }
                case 6 -> {
                    if (isAdmin) searchCustomers(true); else invalidChoice();
                }
                case 7 -> {
                    if (isAdmin) restoreCustomer(); else invalidChoice();
                }
                case 8 -> {
                    if (isAdmin) deleteCustomer(); else invalidChoice();
                }
                case 0 -> back = true;
                default -> invalidChoice();
            }
        }
    }

    private void addCustomer() {
        console.printSubHeader("ADD CUSTOMER");
        String name = console.promptString("Customer name");
        String contact = console.promptOptionalString("Contact number (optional)");
        if (customerService.addCustomer(name, contact)) {
            console.printSuccess("Customer added.");
        }
        console.pause();
    }

    private void updateCustomer() {
        console.printSubHeader("UPDATE CUSTOMER");
        printCustomersNoPause(customerService.getActiveCustomers());
        int id = console.promptInt("Customer ID to update");
        String name = console.promptString("New customer name");
        String contact = console.promptOptionalString("New contact number (optional)");
        if (customerService.updateCustomer(id, name, contact)) {
            console.printSuccess("Customer updated.");
        }
        console.pause();
    }

    private void archiveCustomer() {
        console.printSubHeader("ARCHIVE CUSTOMER");
        printCustomersNoPause(customerService.getActiveCustomers());
        int id = console.promptInt("Customer ID to archive");
        if (customerService.archiveCustomer(id)) {
            console.printSuccess("Customer archived.");
        }
        console.pause();
    }

    private void restoreCustomer() {
        console.printSubHeader("RESTORE CUSTOMER");
        printCustomersNoPause(customerService.getArchivedCustomers());
        int id = console.promptInt("Customer ID to restore");
        if (customerService.restoreCustomer(id)) {
            console.printSuccess("Customer restored.");
        }
        console.pause();
    }

    private void deleteCustomer() {
        console.printSubHeader("PERMANENTLY DELETE CUSTOMER");
        printCustomersNoPause(customerService.getArchivedCustomers());
        int id = console.promptInt("Customer ID to delete");
        boolean confirmed = console.promptYesNo("Permanent delete cannot be undone. Continue?");
        if (confirmed && customerService.deleteCustomer(id)) {
            console.printSuccess("Customer deleted.");
        }
        console.pause();
    }

    private void searchCustomers(boolean archived) {
        console.printSubHeader(archived ? "ARCHIVED CUSTOMERS" : "SEARCH CUSTOMERS");
        String keyword = console.promptOptionalString("Name keyword (blank for all)");
        printCustomers(customerService.searchCustomers(keyword, archived),
                archived ? "ARCHIVED CUSTOMERS" : "CUSTOMER SEARCH RESULTS");
    }

    private void printCustomers(List<Customer> customers, String title) {
        console.printSubHeader(title);
        printCustomersNoPause(customers);
        console.pause();
    }

    private void printCustomersNoPause(List<Customer> customers) {
        if (customers.isEmpty()) {
            console.printEmpty("No customers to display.");
            return;
        }
        System.out.printf("%-5s %-25s %-20s%n", "ID", "Name", "Contact");
        System.out.println("--------------------------------------------------");
        for (Customer customer : customers) {
            System.out.printf("%-5d %-25s %-20s%n",
                    customer.getId(),
                    customer.getName(),
                    customer.getContactNumber() == null ? "" : customer.getContactNumber());
        }
    }

    private void invalidChoice() {
        console.printError("Invalid menu choice.");
        console.pause();
    }
}
