package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.Customer;
import com.joysistvi.printingapp.model.Order;
import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import com.joysistvi.printingapp.service.CatalogService;
import com.joysistvi.printingapp.service.CustomerService;
import com.joysistvi.printingapp.service.OrderService;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Console menu for creating, viewing, searching, and updating orders.
 */
public class OrderView {

    private final ConsoleView console;
    private final OrderService orderService;
    private final CustomerService customerService;
    private final CatalogService catalogService;

    public OrderView(ConsoleView console, OrderService orderService,
            CustomerService customerService, CatalogService catalogService) {
        this.console = console;
        this.orderService = orderService;
        this.customerService = customerService;
        this.catalogService = catalogService;
    }

    public void showMenu(boolean isAdmin, int currentUserId) {
        boolean back = false;
        while (!back) {
            console.printHeader("ORDER MANAGEMENT");
            System.out.println("[1] Create Order");
            System.out.println("[2] View Active Orders");
            System.out.println("[3] Search Active Orders by Customer");
            System.out.println("[4] View Order Details");
            System.out.println("[5] Update Order Status");
            if (isAdmin) {
                System.out.println("[6] Archive Order");
                System.out.println("[7] View/Search Archived Orders");
                System.out.println("[8] Restore Order");
                System.out.println("[9] Permanently Delete Order");
            }
            System.out.println("[0] Back");

            int choice = console.promptMenuChoice();
            switch (choice) {
                case 1 -> createOrder(currentUserId);
                case 2 -> printOrders(orderService.getActiveOrders(), "ACTIVE ORDERS");
                case 3 -> searchOrders(false);
                case 4 -> viewOrderDetails();
                case 5 -> updateOrderStatus();
                case 6 -> { if (isAdmin) archiveOrder(); else invalidChoice(); }
                case 7 -> { if (isAdmin) searchOrders(true); else invalidChoice(); }
                case 8 -> { if (isAdmin) restoreOrder(); else invalidChoice(); }
                case 9 -> { if (isAdmin) deleteOrder(); else invalidChoice(); }
                case 0 -> back = true;
                default -> invalidChoice();
            }
        }
    }

    private void createOrder(int currentUserId) {
        console.printSubHeader("CREATE ORDER");

        List<Customer> customers = customerService.getActiveCustomers();
        if (customers.isEmpty()) {
            console.printError("Add a customer first before creating an order.");
            console.pause();
            return;
        }
        printCustomersForSelection(customers);
        int customerId = console.promptInt("Customer ID");

        printServicesForSelection();
        int serviceId = console.promptInt("Service ID");
        Service service = catalogService.findServiceById(serviceId);
        if (service == null || service.isArchived()) {
            console.printError("Active service not found.");
            console.pause();
            return;
        }

        int sizeId = chooseOption(serviceId, ServiceOption.TYPE_SIZE);
        int materialId = chooseOption(serviceId, ServiceOption.TYPE_MATERIAL);
        int printTypeId = chooseOption(serviceId, ServiceOption.TYPE_PRINT_TYPE);
        int quantity = console.promptInt("Quantity");
        BigDecimal initialPayment = console.promptMoney("Initial payment/down payment (0 if none)");

        ServiceOption size = catalogService.findOptionById(sizeId);
        ServiceOption material = catalogService.findOptionById(materialId);
        ServiceOption printType = catalogService.findOptionById(printTypeId);
        if (!catalogService.isValidOptionCombination(service, size, material, printType)) {
            console.printError("The selected options do not match the selected service.");
            console.pause();
            return;
        }

        BigDecimal unitPrice = catalogService.computeUnitPrice(service, size, material, printType);
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2);
        System.out.println();
        System.out.println("Computed unit price : " + console.money(unitPrice));
        System.out.println("Computed total      : " + console.money(total));
        System.out.println("Initial payment     : " + console.money(initialPayment));
        System.out.println("Starting balance    : " + console.money(total.subtract(initialPayment)));

        if (!console.promptYesNo("Save this order?")) {
            System.out.println("Order creation cancelled.");
            console.pause();
            return;
        }

        int orderId = orderService.createOrder(customerId, currentUserId, serviceId,
                sizeId, materialId, printTypeId, quantity, initialPayment);
        if (orderId > 0) {
            console.printSuccess("Order created with ID #" + orderId + ".");
        } else {
            console.printError("Order was not created.");
        }
        console.pause();
    }

    private int chooseOption(int serviceId, String type) {
        console.printSubHeader("SELECT " + type + " OPTION");
        List<ServiceOption> options = catalogService.getActiveOptions(serviceId, type);
        if (options.isEmpty()) {
            System.out.println("No active " + type + " options exist for this service.");
            return console.promptInt("Option ID");
        }
        for (ServiceOption option : options) {
            System.out.printf("[%d] %s | +%s price | +%s cost%n",
                    option.getId(), option.getName(),
                    console.money(option.getAddPrice()), console.money(option.getAddCost()));
        }
        return console.promptInt(type + " option ID");
    }

    private void viewOrderDetails() {
        console.printSubHeader("ORDER DETAILS");
        int id = console.promptInt("Order ID");
        Order order = orderService.findOrderById(id);
        if (order == null) {
            console.printError("Order not found.");
            console.pause();
            return;
        }
        printSingleOrder(order);
        console.pause();
    }

    private void updateOrderStatus() {
        console.printSubHeader("UPDATE ORDER STATUS");
        printOrdersNoPause(orderService.getActiveOrders());
        int id = console.promptInt("Order ID");

        System.out.println("[1] PENDING");
        System.out.println("[2] PRINTING");
        System.out.println("[3] READY");
        System.out.println("[4] CLAIMED");
        int statusChoice = console.promptInt("Choose new status");

        String status = switch (statusChoice) {
            case 1 -> Order.STATUS_PENDING;
            case 2 -> Order.STATUS_PRINTING;
            case 3 -> Order.STATUS_READY;
            case 4 -> Order.STATUS_CLAIMED;
            default -> "";
        };

        if (status.isEmpty()) {
            console.printError("Invalid status choice.");
        } else if (orderService.updateOrderStatus(id, status)) {
            console.printSuccess("Order status updated.");
        }
        console.pause();
    }

    private void archiveOrder() {
        console.printSubHeader("ARCHIVE ORDER");
        printOrdersNoPause(orderService.getActiveOrders());
        int id = console.promptInt("Order ID to archive");
        if (orderService.archiveOrder(id)) {
            console.printSuccess("Order archived.");
        }
        console.pause();
    }

    private void restoreOrder() {
        console.printSubHeader("RESTORE ORDER");
        printOrdersNoPause(orderService.getArchivedOrders());
        int id = console.promptInt("Order ID to restore");
        if (orderService.restoreOrder(id)) {
            console.printSuccess("Order restored.");
        }
        console.pause();
    }

    private void deleteOrder() {
        console.printSubHeader("PERMANENTLY DELETE ORDER");
        printOrdersNoPause(orderService.getArchivedOrders());
        int id = console.promptInt("Order ID to delete");
        boolean confirmed = console.promptYesNo("This also permanently deletes the order's payment records. Continue?");
        if (confirmed && orderService.deleteOrder(id)) {
            console.printSuccess("Order deleted.");
        }
        console.pause();
    }

    private void searchOrders(boolean archived) {
        console.printSubHeader(archived ? "ARCHIVED ORDERS" : "SEARCH ORDERS");
        String keyword = console.promptOptionalString("Customer name keyword (blank for all)");
        printOrders(orderService.searchOrdersByCustomer(keyword, archived),
                archived ? "ARCHIVED ORDERS" : "ORDER SEARCH RESULTS");
    }

    private void printOrders(List<Order> orders, String title) {
        console.printSubHeader(title);
        printOrdersNoPause(orders);
        console.pause();
    }

    private void printOrdersNoPause(List<Order> orders) {
        if (orders.isEmpty()) {
            console.printEmpty("No orders to display.");
            return;
        }
        System.out.printf("%-5s %-18s %-14s %-8s %-12s %-12s %-12s %-10s%n",
                "ID", "Customer", "Service", "Qty", "Total", "Paid", "Balance", "Status");
        System.out.println("---------------------------------------------------------------------------------------------");
        for (Order order : orders) {
            System.out.printf("%-5d %-18s %-14s %-8d %-12s %-12s %-12s %-10s%n",
                    order.getId(),
                    shorten(order.getCustomerName(), 18),
                    shorten(order.getServiceName(), 14),
                    order.getQuantity(),
                    console.money(order.getTotalAmount()),
                    console.money(order.getPaidAmount()),
                    console.money(order.getBalance()),
                    order.getStatus());
        }
    }

    private void printSingleOrder(Order order) {
        String createdAt = order.getCreatedAt() == null ? ""
                : order.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        System.out.println("Order ID       : " + order.getId());
        System.out.println("Customer       : " + order.getCustomerName());
        System.out.println("Encoded by     : " + order.getStaffUsername());
        System.out.println("Service        : " + order.getServiceName());
        System.out.println("Size           : " + order.getSizeOptionName());
        System.out.println("Material       : " + order.getMaterialOptionName());
        System.out.println("Print Type     : " + order.getPrintOptionName());
        System.out.println("Quantity       : " + order.getQuantity());
        System.out.println("Unit Price     : " + console.money(order.getUnitPrice()));
        System.out.println("Unit Cost      : " + console.money(order.getUnitCost()));
        System.out.println("Total Amount   : " + console.money(order.getTotalAmount()));
        System.out.println("Paid Amount    : " + console.money(order.getPaidAmount()));
        System.out.println("Balance        : " + console.money(order.getBalance()));
        System.out.println("Status         : " + order.getStatus());
        System.out.println("Created At     : " + createdAt);
        System.out.println("Archived       : " + order.isArchived());
    }

    private void printCustomersForSelection(List<Customer> customers) {
        console.printSubHeader("SELECT CUSTOMER");
        for (Customer customer : customers) {
            System.out.printf("[%d] %s | %s%n", customer.getId(), customer.getName(),
                    customer.getContactNumber() == null ? "" : customer.getContactNumber());
        }
    }

    private void printServicesForSelection() {
        console.printSubHeader("SELECT SERVICE");
        for (Service service : catalogService.getActiveServices()) {
            System.out.printf("[%d] %s | Base %s%n",
                    service.getId(), service.getName(), console.money(service.getBasePrice()));
        }
    }

    private String shorten(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength - 3) + "...";
    }

    private void invalidChoice() {
        console.printError("Invalid menu choice.");
        console.pause();
    }
}
