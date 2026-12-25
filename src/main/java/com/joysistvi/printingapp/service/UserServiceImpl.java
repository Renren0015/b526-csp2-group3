package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.User;
import com.joysistvi.printingapp.repository.UserRepository;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Implements account validation, BCrypt login, registration, and admin user management.
 */
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User login(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            System.out.println("Validation Error: Username and password are required.");
            return null;
        }

        User user = userRepository.findByUsername(username.trim());
        if (user == null || user.isArchived()) {
            System.out.println("Login failed: Invalid username or password.");
            return null;
        }

        String storedPassword = user.getPassword();
        boolean passwordMatches;

        if (storedPassword != null && storedPassword.startsWith("$2")) {
            passwordMatches = BCrypt.checkpw(password, storedPassword);
        } else {
            // Compatibility for old group records that were saved as plain text.
            // After a successful login, immediately replace the plain text with a BCrypt hash.
            passwordMatches = storedPassword != null && storedPassword.equals(password);
            if (passwordMatches) {
                userRepository.updatePassword(user.getId(), BCrypt.hashpw(password, BCrypt.gensalt()));
            }
        }

        if (!passwordMatches) {
            System.out.println("Login failed: Invalid username or password.");
            return null;
        }
        return user;
    }

    @Override
    public boolean registerStaff(String username, String email, String password, String confirmPassword) {
        return createUser(username, email, password, confirmPassword, User.ROLE_STAFF);
    }

    @Override
    public boolean createUser(String username, String email, String password, String confirmPassword, String role) {
        username = trim(username);
        email = trim(email);
        role = trim(role).toUpperCase();

        if (!isValidUsername(username)) {
            System.out.println("Validation Error: Username must be 3-50 characters and use only letters, numbers, dot, dash, or underscore.");
            return false;
        }
        if (!isValidEmail(email)) {
            System.out.println("Validation Error: Enter a valid email address with a maximum of 100 characters.");
            return false;
        }
        if (!isValidPassword(password)) {
            System.out.println("Validation Error: Password must be 4-72 characters.");
            return false;
        }
        if (!password.equals(confirmPassword)) {
            System.out.println("Validation Error: Password confirmation does not match.");
            return false;
        }
        if (!User.ROLE_ADMIN.equals(role) && !User.ROLE_STAFF.equals(role)) {
            System.out.println("Validation Error: Role must be ADMIN or STAFF.");
            return false;
        }
        if (userRepository.usernameExists(username)) {
            System.out.println("Validation Error: Username is already taken.");
            return false;
        }
        if (userRepository.emailExists(email)) {
            System.out.println("Validation Error: Email is already registered.");
            return false;
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setRole(role);
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        return userRepository.save(user);
    }

    @Override
    public boolean updateUser(int userId, String username, String email, String role, int currentUserId) {
        User existing = userRepository.findById(userId);
        if (existing == null || existing.isArchived()) {
            System.out.println("Validation Error: Active user account not found.");
            return false;
        }

        username = trim(username);
        email = trim(email);
        role = trim(role).toUpperCase();

        if (!isValidUsername(username) || !isValidEmail(email)) {
            System.out.println("Validation Error: Check the username and email format.");
            return false;
        }
        if (!User.ROLE_ADMIN.equals(role) && !User.ROLE_STAFF.equals(role)) {
            System.out.println("Validation Error: Role must be ADMIN or STAFF.");
            return false;
        }
        if (!existing.getUsername().equalsIgnoreCase(username) && userRepository.usernameExists(username)) {
            System.out.println("Validation Error: Username is already taken.");
            return false;
        }
        if (!existing.getEmail().equalsIgnoreCase(email) && userRepository.emailExists(email)) {
            System.out.println("Validation Error: Email is already registered.");
            return false;
        }
        if (existing.isAdmin() && !User.ROLE_ADMIN.equals(role) && userRepository.countActiveAdmins() <= 1) {
            System.out.println("Validation Error: You cannot remove the last active admin role.");
            return false;
        }
        if (userId == currentUserId && existing.isAdmin() && !User.ROLE_ADMIN.equals(role)) {
            System.out.println("Validation Error: You cannot remove your own admin role while logged in.");
            return false;
        }

        existing.setUsername(username);
        existing.setEmail(email);
        existing.setRole(role);
        return userRepository.updateDetails(existing);
    }

    @Override
    public boolean resetPassword(int userId, String newPassword, String confirmPassword) {
        User existing = userRepository.findById(userId);
        if (existing == null || existing.isArchived()) {
            System.out.println("Validation Error: Active user account not found.");
            return false;
        }
        if (!isValidPassword(newPassword)) {
            System.out.println("Validation Error: Password must be 4-72 characters.");
            return false;
        }
        if (!newPassword.equals(confirmPassword)) {
            System.out.println("Validation Error: Password confirmation does not match.");
            return false;
        }
        return userRepository.updatePassword(userId, BCrypt.hashpw(newPassword, BCrypt.gensalt()));
    }

    @Override
    public boolean archiveUser(int userId, int currentUserId) {
        User user = userRepository.findById(userId);
        if (user == null || user.isArchived()) {
            System.out.println("Validation Error: Active user account not found.");
            return false;
        }
        if (userId == currentUserId) {
            System.out.println("Validation Error: You cannot archive your own logged-in account.");
            return false;
        }
        if (user.isAdmin() && userRepository.countActiveAdmins() <= 1) {
            System.out.println("Validation Error: You cannot archive the last active admin account.");
            return false;
        }
        return userRepository.archiveById(userId);
    }

    @Override
    public boolean restoreUser(int userId) {
        User user = userRepository.findById(userId);
        if (user == null || !user.isArchived()) {
            System.out.println("Validation Error: Archived user account not found.");
            return false;
        }
        return userRepository.restoreById(userId);
    }

    @Override
    public boolean deleteUser(int userId, int currentUserId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            System.out.println("Validation Error: User account not found.");
            return false;
        }
        if (userId == currentUserId) {
            System.out.println("Validation Error: You cannot delete your own logged-in account.");
            return false;
        }
        if (!user.isArchived() && user.isAdmin() && userRepository.countActiveAdmins() <= 1) {
            System.out.println("Validation Error: You cannot delete the last active admin account.");
            return false;
        }
        return userRepository.deleteById(userId);
    }

    @Override
    public User findById(int userId) {
        return userRepository.findById(userId);
    }

    @Override
    public List<User> getActiveUsers() {
        return userRepository.findAllActive();
    }

    @Override
    public List<User> getArchivedUsers() {
        return userRepository.findAllArchived();
    }

    private boolean isValidUsername(String username) {
        return username != null && username.matches("^[A-Za-z0-9._-]{3,50}$");
    }

    private boolean isValidEmail(String email) {
        return email != null && email.length() <= 100
                && email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 4 && password.length() <= 72;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
