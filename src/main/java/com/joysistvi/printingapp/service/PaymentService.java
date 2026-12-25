package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Payment;
import java.math.BigDecimal;
import java.util.List;

/**
 * Business rules for payments and payment corrections.
 */
public interface PaymentService {

    boolean recordPayment(int orderId, int staffUserId, BigDecimal amount);

    List<Payment> getPaymentsForOrder(int orderId);

    boolean correctPaymentAmount(int paymentId, BigDecimal newAmount);

    boolean deletePayment(int paymentId);
}
