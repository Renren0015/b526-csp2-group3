package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.Customer;
import java.util.List;

/**
 * Database operations for customer records.
 */
public interface CustomerRepository {

    List<Customer> findAllActive();

    List<Customer> findAllArchived();

    List<Customer> searchByName(String keyword, boolean archived);

    Customer findById(int id);

    boolean save(Customer customer);

    boolean update(Customer customer);

    boolean archiveById(int id);

    boolean restoreById(int id);

    boolean deleteById(int id);
}
