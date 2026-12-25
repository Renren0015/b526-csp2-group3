package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Order;
import com.joysistvi.printingapp.model.Payment;
import com.joysistvi.printingapp.repository.OrderRepository;
import com.joysistvi.printingapp.repository.PaymentRepository;
import java.math.BigDecimal;
import java.util.List;

/**
 * Implements payment validation, overpayment protection, and admin corrections.
 */
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public boolean recordPayment(int orderId, int staffUserId, BigDecimal amount) {
        Order order = orderRepository.findById(orderId);
        if (!isOrderOpenForPayment(order)) {
            return false;
        }
        if (!isValidPositiveMoney(amount)) {
            System.out.println("Validation Error: Payment amount must be greater than zero with at most 2 decimal places.");
            return false;
        }

        amount = amount.setScale(2);
        if (amount.compareTo(order.getBalance()) > 0) {
            System.out.println("Validation Error: Payment cannot be greater than the remaining balance of PHP "
                    + order.getBalance() + ".");
            return false;
        }

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setUserId(staffUserId);
        payment.setAmount(amount);
        return paymentRepository.save(payment);
    }

    @Override
    public List<Payment> getPaymentsForOrder(int orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    @Override
    public boolean correctPaymentAmount(int paymentId, BigDecimal newAmount) {
        Payment payment = paymentRepository.findById(paymentId);
        if (payment == null) {
            System.out.println("Validation Error: Payment not found.");
            return false;
        }

        Order order = orderRepository.findById(payment.getOrderId());
        if (!isOrderOpenForPayment(order)) {
            return false;
        }
        if (!isValidPositiveMoney(newAmount)) {
            System.out.println("Validation Error: Corrected payment amount must be greater than zero with at most 2 decimal places.");
            return false;
        }

        newAmount = newAmount.setScale(2);
        BigDecimal paidWithoutThisPayment = order.getPaidAmount().subtract(payment.getAmount());
        BigDecimal newTotalPaid = paidWithoutThisPayment.add(newAmount);
        if (newTotalPaid.compareTo(order.getTotalAmount()) > 0) {
            System.out.println("Validation Error: Corrected amount would make total payments greater than the order total.");
            return false;
        }
        return paymentRepository.updateAmount(paymentId, newAmount);
    }

    @Override
    public boolean deletePayment(int paymentId) {
        Payment payment = paymentRepository.findById(paymentId);
        if (payment == null) {
            System.out.println("Validation Error: Payment not found.");
            return false;
        }

        Order order = orderRepository.findById(payment.getOrderId());
        if (!isOrderOpenForPayment(order)) {
            return false;
        }
        return paymentRepository.deleteById(paymentId);
    }

    private boolean isOrderOpenForPayment(Order order) {
        if (order == null || order.isArchived()) {
            System.out.println("Validation Error: Active order not found.");
            return false;
        }
        if (Order.STATUS_CLAIMED.equalsIgnoreCase(order.getStatus())) {
            System.out.println("Validation Error: Payments for a CLAIMED order can no longer be changed.");
            return false;
        }
        return true;
    }

    private boolean isValidPositiveMoney(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0 && amount.scale() <= 2;
    }
}
