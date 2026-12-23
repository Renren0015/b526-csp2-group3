package com.joysistvi.printingapp.cliview;

import java.math.BigDecimal;
import java.util.Scanner;

/**
 * Shared console input and output helper.
 * Keeping input parsing here prevents every menu from duplicating the same code.
 */
public class ConsoleView {

    private final Scanner scanner;

    public ConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void printHeader(String title) {
        System.out.println();
        System.out.println("==============================================");
        System.out.println(title);
        System.out.println("==============================================");
    }

    public void printSubHeader(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    public String promptString(String label) {
        while (true) {
            System.out.print(label + ": ");
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Input is required.");
        }
    }

    public String promptOptionalString(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    public String promptPassword(String label) {
        // In a console application the password remains visible in many IDEs/terminals.
        // This is acceptable for the school demo, but a real system should hide typing.
        return promptString(label);
    }

    public int promptInt(String label) {
        while (true) {
            System.out.print(label + ": ");
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    public BigDecimal promptMoney(String label) {
        while (true) {
            System.out.print(label + ": PHP ");
            String input = scanner.nextLine().trim();
            try {
                BigDecimal value = new BigDecimal(input);
                if (value.scale() > 2) {
                    System.out.println("Use at most 2 decimal places.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid money amount, for example 150 or 150.50.");
            }
        }
    }

    public boolean promptYesNo(String label) {
        while (true) {
            System.out.print(label + " [Y/N]: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("Y") || input.equals("YES")) {
                return true;
            }
            if (input.equals("N") || input.equals("NO")) {
                return false;
            }
            System.out.println("Enter Y or N.");
        }
    }

    public int promptMenuChoice() {
        return promptInt("Choose an option");
    }

    public void printSuccess(String message) {
        System.out.println("Success: " + message);
    }

    public void printError(String message) {
        System.out.println("Error: " + message);
    }

    public void printEmpty(String message) {
        System.out.println("No records found. " + message);
    }

    public String money(BigDecimal amount) {
        return "PHP " + (amount == null ? "0.00" : amount.setScale(2).toPlainString());
    }

    public void pause() {
        System.out.println();
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }
}
