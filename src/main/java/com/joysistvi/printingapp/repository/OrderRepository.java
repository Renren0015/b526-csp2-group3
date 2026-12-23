package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.Order;
import com.joysistvi.printingapp.model.Payment;
import java.util.List;

/**
 * Database operations for orders. Balances are computed from payments.
 */
public interface OrderRepository {

    /**
     * Saves an order and its optional first payment in one transaction.
     * Returns the generated order ID, or -1 when the transaction fails.
     */
    int saveWithInitialPayment(Order order, Payment initialPayment);

    Order findById(int id);

    List<Order> findAllActive();

    List<Order> findAllArchived();

    List<Order> searchByCustomerName(String keyword, boolean archived);

    List<Order> findByCustomerId(int customerId, boolean archived);

    boolean updateStatus(int orderId, String status);

    boolean archiveById(int id);

    boolean restoreById(int id);

    boolean deleteById(int id);
}
