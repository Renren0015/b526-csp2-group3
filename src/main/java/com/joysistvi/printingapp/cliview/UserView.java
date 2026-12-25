package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.User;
import com.joysistvi.printingapp.service.UserService;
import java.util.List;

/**
 * Console screens for login, public staff registration, and admin account management.
 */
public class UserView {

    private final ConsoleView console;
    private final UserService userService;

    public UserView(ConsoleView console, UserService userService) {
        this.console = console;
        this.userService = userService;
    }

    public User showLogin() {
        console.printHeader("LOGIN");
        String username = console.promptString("Username");
        String password = console.promptPassword("Password");
        return userService.login(username, password);
    }

    public void showStaffRegistration() {
        console.printHeader("REGISTER STAFF ACCOUNT");
        System.out.println("Public registration creates a STAFF account only.");
        String username = console.promptString("Username");
        String email = console.promptString("Email");
        String password = console.promptPassword("Password");
        String confirm = console.promptPassword("Confirm password");

        if (userService.registerStaff(username, email, password, confirm)) {
            console.printSuccess("Staff account registered. You may now log in.");
        }
        console.pause();
    }

    public void showAdminMenu(User currentUser) {
        boolean back = false;
        while (!back) {
            console.printHeader("USER ACCOUNT MANAGEMENT");
            System.out.println("[1] View Active Users");
            System.out.println("[2] Create User Account");
            System.out.println("[3] Update User Details");
            System.out.println("[4] Reset User Password");
            System.out.println("[5] Archive User");
            System.out.println("[6] View Archived Users");
            System.out.println("[7] Restore User");
            System.out.println("[8] Permanently Delete User");
            System.out.println("[0] Back");

            int choice = console.promptMenuChoice();
            switch (choice) {
                case 1 -> printUsers(userService.getActiveUsers(), "ACTIVE USERS");
                case 2 -> createUser();
                case 3 -> updateUser(currentUser);
                case 4 -> resetPassword();
                case 5 -> archiveUser(currentUser);
                case 6 -> printUsers(userService.getArchivedUsers(), "ARCHIVED USERS");
                case 7 -> restoreUser();
                case 8 -> deleteUser(currentUser);
                case 0 -> back = true;
                default -> invalidChoice();
            }
        }
    }

    private void createUser() {
        console.printSubHeader("CREATE USER ACCOUNT");
        String username = console.promptString("Username");
        String email = console.promptString("Email");
        String role = promptRole();
        String password = console.promptPassword("Password");
        String confirm = console.promptPassword("Confirm password");

        if (userService.createUser(username, email, password, confirm, role)) {
            console.printSuccess("User account created.");
        }
        console.pause();
    }

    private void updateUser(User currentUser) {
        console.printSubHeader("UPDATE USER DETAILS");
        printUsersNoPause(userService.getActiveUsers());
        int id = console.promptInt("User ID to update");
        User existing = userService.findById(id);
        if (existing == null || existing.isArchived()) {
            console.printError("Active user account not found.");
            console.pause();
            return;
        }

        System.out.println("Leave a field blank to keep the current value.");
        String username = console.promptOptionalString("Username [" + existing.getUsername() + "]");
        String email = console.promptOptionalString("Email [" + existing.getEmail() + "]");
        String role = console.promptOptionalString("Role ADMIN/STAFF [" + existing.getRole() + "]");

        if (username.isEmpty()) username = existing.getUsername();
        if (email.isEmpty()) email = existing.getEmail();
        if (role.isEmpty()) role = existing.getRole();

        if (userService.updateUser(id, username, email, role, currentUser.getId())) {
            console.printSuccess("User account updated.");
        }
        console.pause();
    }

    private void resetPassword() {
        console.printSubHeader("RESET USER PASSWORD");
        printUsersNoPause(userService.getActiveUsers());
        int id = console.promptInt("User ID");
        String password = console.promptPassword("New password");
        String confirm = console.promptPassword("Confirm new password");
        if (userService.resetPassword(id, password, confirm)) {
            console.printSuccess("Password reset.");
        }
        console.pause();
    }

    private void archiveUser(User currentUser) {
        console.printSubHeader("ARCHIVE USER");
        printUsersNoPause(userService.getActiveUsers());
        int id = console.promptInt("User ID to archive");
        if (userService.archiveUser(id, currentUser.getId())) {
            console.printSuccess("User archived.");
        }
        console.pause();
    }

    private void restoreUser() {
        console.printSubHeader("RESTORE USER");
        printUsersNoPause(userService.getArchivedUsers());
        int id = console.promptInt("User ID to restore");
        if (userService.restoreUser(id)) {
            console.printSuccess("User restored.");
        }
        console.pause();
    }

    private void deleteUser(User currentUser) {
        console.printSubHeader("PERMANENTLY DELETE USER");
        printUsersNoPause(userService.getArchivedUsers());
        int id = console.promptInt("User ID to delete");
        boolean confirmed = console.promptYesNo("Permanent delete cannot be undone. Continue?");
        if (confirmed && userService.deleteUser(id, currentUser.getId())) {
            console.printSuccess("User deleted.");
        }
        console.pause();
    }

    private String promptRole() {
        while (true) {
            System.out.println("[1] STAFF");
            System.out.println("[2] ADMIN");
            int choice = console.promptInt("Choose role");
            if (choice == 1) {
                return User.ROLE_STAFF;
            }
            if (choice == 2) {
                return User.ROLE_ADMIN;
            }
            System.out.println("Enter 1 or 2.");
        }
    }

    private void printUsers(List<User> users, String title) {
        console.printSubHeader(title);
        printUsersNoPause(users);
        console.pause();
    }

    private void printUsersNoPause(List<User> users) {
        if (users.isEmpty()) {
            console.printEmpty("No user accounts to display.");
            return;
        }
        System.out.printf("%-5s %-18s %-28s %-10s%n", "ID", "Username", "Email", "Role");
        System.out.println("---------------------------------------------------------------");
        for (User user : users) {
            System.out.printf("%-5d %-18s %-28s %-10s%n",
                    user.getId(), user.getUsername(), user.getEmail(), user.getRole());
        }
    }

    private void invalidChoice() {
        console.printError("Invalid menu choice.");
        console.pause();
    }
}
