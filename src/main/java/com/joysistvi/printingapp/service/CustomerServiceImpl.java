package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Customer;
import com.joysistvi.printingapp.repository.CustomerRepository;
import java.util.List;

/**
 * Implements customer validation and customer business rules.
 */
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public boolean addCustomer(String name, String contactNumber) {
        contactNumber = normalizeContactNumber(contactNumber);
        if (!isValidCustomerInput(name, contactNumber)) {
            return false;
        }

        Customer customer = new Customer();
        customer.setName(name.trim());
        customer.setContactNumber(contactNumber);
        return customerRepository.save(customer);
    }

    @Override
    public boolean updateCustomer(int id, String name, String contactNumber) {
        Customer existing = customerRepository.findById(id);
        if (existing == null || existing.isArchived()) {
            System.out.println("Validation Error: Active customer not found.");
            return false;
        }

        contactNumber = normalizeContactNumber(contactNumber);
        if (!isValidCustomerInput(name, contactNumber)) {
            return false;
        }

        existing.setName(name.trim());
        existing.setContactNumber(contactNumber);
        return customerRepository.update(existing);
    }

    @Override
    public boolean archiveCustomer(int id) {
        Customer customer = customerRepository.findById(id);
        if (customer == null || customer.isArchived()) {
            System.out.println("Validation Error: Active customer not found.");
            return false;
        }
        return customerRepository.archiveById(id);
    }

    @Override
    public boolean restoreCustomer(int id) {
        Customer customer = customerRepository.findById(id);
        if (customer == null || !customer.isArchived()) {
            System.out.println("Validation Error: Archived customer not found.");
            return false;
        }
        return customerRepository.restoreById(id);
    }

    @Override
    public boolean deleteCustomer(int id) {
        Customer customer = customerRepository.findById(id);
        if (customer == null) {
            System.out.println("Validation Error: Customer not found.");
            return false;
        }
        return customerRepository.deleteById(id);
    }

    @Override
    public Customer findCustomerById(int id) {
        return customerRepository.findById(id);
    }

    @Override
    public List<Customer> getActiveCustomers() {
        return customerRepository.findAllActive();
    }

    @Override
    public List<Customer> getArchivedCustomers() {
        return customerRepository.findAllArchived();
    }

    @Override
    public List<Customer> searchCustomers(String keyword, boolean archived) {
        return customerRepository.searchByName(keyword == null ? "" : keyword.trim(), archived);
    }

    private boolean isValidCustomerInput(String name, String contactNumber) {
        if (name == null || name.trim().length() < 2 || name.trim().length() > 100) {
            System.out.println("Validation Error: Customer name must be 2-100 characters.");
            return false;
        }
        if (contactNumber != null && !contactNumber.matches("^[0-9+()\\-\\s]{7,20}$")) {
            System.out.println("Validation Error: Contact number must be 7-20 characters using digits, spaces, +, dashes, or parentheses.");
            return false;
        }
        return true;
    }

    private String normalizeContactNumber(String contactNumber) {
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            return null;
        }
        return contactNumber.trim();
    }
}
