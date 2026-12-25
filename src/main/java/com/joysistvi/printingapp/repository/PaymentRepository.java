package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.Payment;
import java.math.BigDecimal;
import java.util.List;

/**
 * Database operations for payment records.
 */
public interface PaymentRepository {

    boolean save(Payment payment);

    Payment findById(int id);

    List<Payment> findByOrderId(int orderId);

    BigDecimal getTotalPaidForOrder(int orderId);

    boolean updateAmount(int paymentId, BigDecimal newAmount);

    boolean deleteById(int paymentId);
}
