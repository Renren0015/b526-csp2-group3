package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Customer;
import java.util.List;

/**
 * Business rules for customer records.
 */
public interface CustomerService {

    boolean addCustomer(String name, String contactNumber);

    boolean updateCustomer(int id, String name, String contactNumber);

    boolean archiveCustomer(int id);

    boolean restoreCustomer(int id);

    boolean deleteCustomer(int id);

    Customer findCustomerById(int id);

    List<Customer> getActiveCustomers();

    List<Customer> getArchivedCustomers();

    List<Customer> searchCustomers(String keyword, boolean archived);
}
