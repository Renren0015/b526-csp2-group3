package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.User;
import java.util.List;

/**
 * Database operations for staff and owner accounts.
 */
public interface UserRepository {

    List<User> findAllActive();

    List<User> findAllArchived();

    User findById(int id);

    User findByUsername(String username);

    boolean usernameExists(String username);

    boolean emailExists(String email);

    boolean save(User user);

    boolean updateDetails(User user);

    boolean updatePassword(int userId, String passwordHash);

    boolean archiveById(int id);

    boolean restoreById(int id);

    boolean deleteById(int id);

    int countActiveAdmins();
}
