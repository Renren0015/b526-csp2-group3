package com.joysistvi.printingapp;

import com.joysistvi.printingapp.cliview.ConsoleView;
import com.joysistvi.printingapp.cliview.CustomerView;
import com.joysistvi.printingapp.cliview.OrderView;
import com.joysistvi.printingapp.cliview.PaymentView;
import com.joysistvi.printingapp.cliview.ReportView;
import com.joysistvi.printingapp.cliview.ServiceView;
import com.joysistvi.printingapp.cliview.UserView;
import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.User;
import com.joysistvi.printingapp.repository.CustomerRepositoryImpl;
import com.joysistvi.printingapp.repository.OrderRepositoryImpl;
import com.joysistvi.printingapp.repository.PaymentRepositoryImpl;
import com.joysistvi.printingapp.repository.ReportRepositoryImpl;
import com.joysistvi.printingapp.repository.ServiceRepositoryImpl;
import com.joysistvi.printingapp.repository.UserRepositoryImpl;
import com.joysistvi.printingapp.service.CatalogServiceImpl;
import com.joysistvi.printingapp.service.CustomerServiceImpl;
import com.joysistvi.printingapp.service.OrderServiceImpl;
import com.joysistvi.printingapp.service.PaymentServiceImpl;
import com.joysistvi.printingapp.service.ReportServiceImpl;
import com.joysistvi.printingapp.service.UserServiceImpl;
import java.util.Scanner;

/**
 * Application entry point.
 *
 * This class follows the 3-tier architecture:
 * cliview = presentation tier, service = business logic tier,
 * repository + MySQL = data tier.
 */
public class App {

    private final ConsoleView console;
    private final UserView userView;
    private final CustomerView customerView;
    private final ServiceView serviceView;
    private final OrderView orderView;
    private final PaymentView paymentView;
    private final ReportView reportView;

    public App() {
        Scanner scanner = new Scanner(System.in);
        DbConnection dbConnection = new DbConnection();

        // Repository/data tier objects.
        UserRepositoryImpl userRepository = new UserRepositoryImpl(dbConnection);
        CustomerRepositoryImpl customerRepository = new CustomerRepositoryImpl(dbConnection);
        ServiceRepositoryImpl serviceRepository = new ServiceRepositoryImpl(dbConnection);
        OrderRepositoryImpl orderRepository = new OrderRepositoryImpl(dbConnection);
        PaymentRepositoryImpl paymentRepository = new PaymentRepositoryImpl(dbConnection);
        ReportRepositoryImpl reportRepository = new ReportRepositoryImpl(dbConnection);

        // Service/business logic tier objects.
        UserServiceImpl userService = new UserServiceImpl(userRepository);
        CustomerServiceImpl customerService = new CustomerServiceImpl(customerRepository);
        CatalogServiceImpl catalogService = new CatalogServiceImpl(serviceRepository);
        OrderServiceImpl orderService = new OrderServiceImpl(orderRepository, customerRepository, catalogService);
        PaymentServiceImpl paymentService = new PaymentServiceImpl(paymentRepository, orderRepository);
        ReportServiceImpl reportService = new ReportServiceImpl(reportRepository);

        // Presentation tier objects.
        this.console = new ConsoleView(scanner);
        this.userView = new UserView(console, userService);
        this.customerView = new CustomerView(console, customerService);
        this.serviceView = new ServiceView(console, catalogService);
        this.orderView = new OrderView(console, orderService, customerService, catalogService);
        this.paymentView = new PaymentView(console, paymentService, orderService);
        this.reportView = new ReportView(console, reportService, orderService);
    }

    public static void main(String[] args) {
        new App().run();
    }

    /**
     * Shows the first menu before a user is authenticated.
     */
    private void run() {
        boolean running = true;
        while (running) {
            console.printHeader("DIGITAL PRINTING ORDER AND COSTING SYSTEM");
            System.out.println("[1] Login");
            System.out.println("[2] Register Staff Account");
            System.out.println("[0] Exit");

            int choice = console.promptMenuChoice();
            switch (choice) {
                case 1 -> {
                    User user = userView.showLogin();
                    if (user != null) {
                        System.out.println("Welcome, " + user.getUsername() + " (" + user.getRole() + ").");
                        if (user.isAdmin()) {
                            showAdminMenu(user);
                        } else {
                            showStaffMenu(user);
                        }
                    } else {
                        console.pause();
                    }
                }
                case 2 -> userView.showStaffRegistration();
                case 0 -> {
                    System.out.println("Thank you for using the system. Goodbye!");
                    running = false;
                }
                default -> {
                    console.printError("Invalid menu choice.");
                    console.pause();
                }
            }
        }
    }

    private void showAdminMenu(User user) {
        boolean logout = false;
        while (!logout) {
            console.printHeader("ADMIN DASHBOARD - " + user.getUsername());
            System.out.println("[1] Manage Customers");
            System.out.println("[2] Manage Services and Options");
            System.out.println("[3] Manage Orders");
            System.out.println("[4] Manage Payments");
            System.out.println("[5] Manage User Accounts");
            System.out.println("[6] View Sales and Profit Report");
            System.out.println("[0] Logout");

            int choice = console.promptMenuChoice();
            switch (choice) {
                case 1 -> customerView.showMenu(true);
                case 2 -> serviceView.showMenu(true);
                case 3 -> orderView.showMenu(true, user.getId());
                case 4 -> paymentView.showMenu(true, user.getId());
                case 5 -> userView.showAdminMenu(user);
                case 6 -> reportView.showSalesReport();
                case 0 -> logout = true;
                default -> {
                    console.printError("Invalid menu choice.");
                    console.pause();
                }
            }
        }
    }

    private void showStaffMenu(User user) {
        boolean logout = false;
        while (!logout) {
            console.printHeader("STAFF DASHBOARD - " + user.getUsername());
            System.out.println("[1] Manage Customers");
            System.out.println("[2] View Service Catalog");
            System.out.println("[3] Manage Orders");
            System.out.println("[4] Manage Payments");
            System.out.println("[0] Logout");

            int choice = console.promptMenuChoice();
            switch (choice) {
                case 1 -> customerView.showMenu(false);
                case 2 -> serviceView.showMenu(false);
                case 3 -> orderView.showMenu(false, user.getId());
                case 4 -> paymentView.showMenu(false, user.getId());
                case 0 -> logout = true;
                default -> {
                    console.printError("Invalid menu choice.");
                    console.pause();
                }
            }
        }
    }
}
