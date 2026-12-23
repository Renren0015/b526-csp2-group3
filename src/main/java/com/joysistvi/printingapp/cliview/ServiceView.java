package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import com.joysistvi.printingapp.service.CatalogService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Console menu for service pricing, production cost, and service options.
 */
public class ServiceView {

    private final ConsoleView console;
    private final CatalogService catalogService;

    public ServiceView(ConsoleView console, CatalogService catalogService) {
        this.console = console;
        this.catalogService = catalogService;
    }

    public void showMenu(boolean isAdmin) {
        boolean back = false;
        while (!back) {
            console.printHeader("SERVICES AND OPTIONS");
            System.out.println("[1] View Active Service Catalog");
            if (isAdmin) {
                System.out.println("[2] Add Service");
                System.out.println("[3] Update Service");
                System.out.println("[4] Archive Service");
                System.out.println("[5] View Archived Services");
                System.out.println("[6] Restore Service");
                System.out.println("[7] Add Service Option");
                System.out.println("[8] Update Service Option");
                System.out.println("[9] Archive Service Option");
                System.out.println("[10] Restore Service Option");
                System.out.println("[11] Permanently Delete Service");
                System.out.println("[12] Permanently Delete Service Option");
            }
            System.out.println("[0] Back");

            int choice = console.promptMenuChoice();
            switch (choice) {
                case 1 -> printActiveCatalog();
                case 2 -> { if (isAdmin) addService(); else invalidChoice(); }
                case 3 -> { if (isAdmin) updateService(); else invalidChoice(); }
                case 4 -> { if (isAdmin) archiveService(); else invalidChoice(); }
                case 5 -> { if (isAdmin) printArchivedServices(); else invalidChoice(); }
                case 6 -> { if (isAdmin) restoreService(); else invalidChoice(); }
                case 7 -> { if (isAdmin) addOption(); else invalidChoice(); }
                case 8 -> { if (isAdmin) updateOption(); else invalidChoice(); }
                case 9 -> { if (isAdmin) archiveOption(); else invalidChoice(); }
                case 10 -> { if (isAdmin) restoreOption(); else invalidChoice(); }
                case 11 -> { if (isAdmin) deleteService(); else invalidChoice(); }
                case 12 -> { if (isAdmin) deleteOption(); else invalidChoice(); }
                case 0 -> back = true;
                default -> invalidChoice();
            }
        }
    }

    public void printActiveCatalog() {
        console.printSubHeader("ACTIVE SERVICE CATALOG");
        printActiveCatalogNoPause();
        console.pause();
    }

    public void printActiveCatalogNoPause() {
        List<Service> services = catalogService.getActiveServices();
        if (services.isEmpty()) {
            console.printEmpty("No active services.");
            return;
        }

        for (Service service : services) {
            System.out.printf("Service #%d: %s | Base Price %s | Base Cost %s%n",
                    service.getId(), service.getName(),
                    console.money(service.getBasePrice()), console.money(service.getBaseCost()));

            List<ServiceOption> options = catalogService.getOptionsForService(service.getId(), false);
            if (options.isEmpty()) {
                System.out.println("  No active options yet.");
            } else {
                for (ServiceOption option : options) {
                    System.out.printf("  Option #%d [%s] %s | +%s price | +%s cost%n",
                            option.getId(), option.getOptionType(), option.getName(),
                            console.money(option.getAddPrice()), console.money(option.getAddCost()));
                }
            }
            System.out.println();
        }
    }

    private void addService() {
        console.printSubHeader("ADD SERVICE");
        String name = console.promptString("Service name");
        BigDecimal price = console.promptMoney("Base selling price");
        BigDecimal cost = console.promptMoney("Base production cost");
        if (catalogService.addService(name, price, cost)) {
            console.printSuccess("Service added.");
        }
        console.pause();
    }

    private void updateService() {
        console.printSubHeader("UPDATE SERVICE");
        printServicesNoPause(catalogService.getActiveServices());
        int id = console.promptInt("Service ID to update");
        String name = console.promptString("New service name");
        BigDecimal price = console.promptMoney("New base selling price");
        BigDecimal cost = console.promptMoney("New base production cost");
        if (catalogService.updateService(id, name, price, cost)) {
            console.printSuccess("Service updated.");
        }
        console.pause();
    }

    private void archiveService() {
        console.printSubHeader("ARCHIVE SERVICE");
        printServicesNoPause(catalogService.getActiveServices());
        int id = console.promptInt("Service ID to archive");
        if (catalogService.archiveService(id)) {
            console.printSuccess("Service archived.");
        }
        console.pause();
    }

    private void printArchivedServices() {
        console.printSubHeader("ARCHIVED SERVICES");
        printServicesNoPause(catalogService.getArchivedServices());
        console.pause();
    }

    private void restoreService() {
        console.printSubHeader("RESTORE SERVICE");
        printServicesNoPause(catalogService.getArchivedServices());
        int id = console.promptInt("Service ID to restore");
        if (catalogService.restoreService(id)) {
            console.printSuccess("Service restored.");
        }
        console.pause();
    }

    private void deleteService() {
        console.printSubHeader("PERMANENTLY DELETE SERVICE");
        printServicesNoPause(catalogService.getArchivedServices());
        int id = console.promptInt("Service ID to delete");
        boolean confirmed = console.promptYesNo("Deleting a service also tries to delete its unused options. Continue?");
        if (confirmed && catalogService.deleteService(id)) {
            console.printSuccess("Service deleted.");
        }
        console.pause();
    }

    private void addOption() {
        console.printSubHeader("ADD SERVICE OPTION");
        printServicesNoPause(catalogService.getActiveServices());
        int serviceId = console.promptInt("Service ID");
        String type = promptOptionType();
        String name = console.promptString("Option name");
        BigDecimal addPrice = console.promptMoney("Additional selling price");
        BigDecimal addCost = console.promptMoney("Additional production cost");
        if (catalogService.addOption(serviceId, type, name, addPrice, addCost)) {
            console.printSuccess("Service option added.");
        }
        console.pause();
    }

    private void updateOption() {
        console.printSubHeader("UPDATE SERVICE OPTION");
        printActiveCatalogNoPause();
        int id = console.promptInt("Option ID to update");
        String type = promptOptionType();
        String name = console.promptString("New option name");
        BigDecimal addPrice = console.promptMoney("New additional selling price");
        BigDecimal addCost = console.promptMoney("New additional production cost");
        if (catalogService.updateOption(id, type, name, addPrice, addCost)) {
            console.printSuccess("Service option updated.");
        }
        console.pause();
    }

    private void archiveOption() {
        console.printSubHeader("ARCHIVE SERVICE OPTION");
        printActiveCatalogNoPause();
        int id = console.promptInt("Option ID to archive");
        if (catalogService.archiveOption(id)) {
            console.printSuccess("Service option archived.");
        }
        console.pause();
    }

    private void restoreOption() {
        console.printSubHeader("RESTORE SERVICE OPTION");
        printAllOptionsIncludingArchived();
        int id = console.promptInt("Archived option ID to restore");
        if (catalogService.restoreOption(id)) {
            console.printSuccess("Service option restored.");
        }
        console.pause();
    }

    private void deleteOption() {
        console.printSubHeader("PERMANENTLY DELETE SERVICE OPTION");
        printAllOptionsIncludingArchived();
        int id = console.promptInt("Option ID to delete");
        boolean confirmed = console.promptYesNo("Permanent delete cannot be undone. Continue?");
        if (confirmed && catalogService.deleteOption(id)) {
            console.printSuccess("Service option deleted.");
        }
        console.pause();
    }

    private String promptOptionType() {
        while (true) {
            System.out.println("[1] SIZE");
            System.out.println("[2] MATERIAL");
            System.out.println("[3] PRINT_TYPE");
            int choice = console.promptInt("Choose option type");
            switch (choice) {
                case 1 -> { return ServiceOption.TYPE_SIZE; }
                case 2 -> { return ServiceOption.TYPE_MATERIAL; }
                case 3 -> { return ServiceOption.TYPE_PRINT_TYPE; }
                default -> System.out.println("Enter 1, 2, or 3.");
            }
        }
    }

    private void printServicesNoPause(List<Service> services) {
        if (services.isEmpty()) {
            console.printEmpty("No services to display.");
            return;
        }
        System.out.printf("%-5s %-22s %-14s %-14s%n", "ID", "Service", "Base Price", "Base Cost");
        System.out.println("-------------------------------------------------------------");
        for (Service service : services) {
            System.out.printf("%-5d %-22s %-14s %-14s%n",
                    service.getId(), service.getName(),
                    console.money(service.getBasePrice()), console.money(service.getBaseCost()));
        }
    }

    private void printAllOptionsIncludingArchived() {
        List<Service> services = catalogService.getActiveServices();
        services.addAll(catalogService.getArchivedServices());
        if (services.isEmpty()) {
            console.printEmpty("No services exist.");
            return;
        }
        for (Service service : services) {
            System.out.println("Service #" + service.getId() + ": " + service.getName());
            List<ServiceOption> options = catalogService.getOptionsForService(service.getId(), true);
            for (ServiceOption option : options) {
                System.out.printf("  Option #%d [%s] %s | archived=%s%n",
                        option.getId(), option.getOptionType(), option.getName(), option.isArchived());
            }
        }
    }

    private void invalidChoice() {
        console.printError("Invalid menu choice.");
        console.pause();
    }
}
