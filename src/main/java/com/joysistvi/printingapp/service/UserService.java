package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.User;
import java.util.List;

/**
 * Business rules for login, registration, and account management.
 */
public interface UserService {

    User login(String username, String password);

    boolean registerStaff(String username, String email, String password, String confirmPassword);

    boolean createUser(String username, String email, String password, String confirmPassword, String role);

    boolean updateUser(int userId, String username, String email, String role, int currentUserId);

    boolean resetPassword(int userId, String newPassword, String confirmPassword);

    boolean archiveUser(int userId, int currentUserId);

    boolean restoreUser(int userId);

    boolean deleteUser(int userId, int currentUserId);

    User findById(int userId);

    List<User> getActiveUsers();

    List<User> getArchivedUsers();
}
