package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Customer;
import com.joysistvi.printingapp.model.Order;
import com.joysistvi.printingapp.model.Payment;
import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import com.joysistvi.printingapp.repository.CustomerRepository;
import com.joysistvi.printingapp.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;

/**
 * Implements order validation, automatic computation, and status rules.
 */
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CatalogService catalogService;

    public OrderServiceImpl(OrderRepository orderRepository,
            CustomerRepository customerRepository,
            CatalogService catalogService) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.catalogService = catalogService;
    }

    @Override
    public int createOrder(int customerId, int staffUserId, int serviceId,
            int sizeOptionId, int materialOptionId, int printOptionId,
            int quantity, BigDecimal initialPayment) {

        Customer customer = customerRepository.findById(customerId);
        if (customer == null || customer.isArchived()) {
            System.out.println("Validation Error: Active customer not found.");
            return -1;
        }

        Service service = catalogService.findServiceById(serviceId);
        ServiceOption size = catalogService.findOptionById(sizeOptionId);
        ServiceOption material = catalogService.findOptionById(materialOptionId);
        ServiceOption printType = catalogService.findOptionById(printOptionId);

        if (!catalogService.isValidOptionCombination(service, size, material, printType)) {
            System.out.println("Validation Error: Select an active service and matching active size, material, and print type options.");
            return -1;
        }
        if (quantity <= 0 || quantity > 100000) {
            System.out.println("Validation Error: Quantity must be from 1 to 100000.");
            return -1;
        }

        BigDecimal unitPrice = catalogService.computeUnitPrice(service, size, material, printType);
        BigDecimal unitCost = catalogService.computeUnitCost(service, size, material, printType);
        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2);

        if (initialPayment == null) {
            initialPayment = BigDecimal.ZERO.setScale(2);
        }
        if (!isValidPaymentAmount(initialPayment)) {
            System.out.println("Validation Error: Initial payment must be zero or greater with at most 2 decimal places.");
            return -1;
        }
        initialPayment = initialPayment.setScale(2);
        if (initialPayment.compareTo(totalAmount) > 0) {
            System.out.println("Validation Error: Initial payment cannot be greater than the total amount.");
            return -1;
        }

        Order order = new Order();
        order.setCustomerId(customerId);
        order.setUserId(staffUserId);
        order.setServiceId(serviceId);
        order.setSizeOptionId(sizeOptionId);
        order.setMaterialOptionId(materialOptionId);
        order.setPrintOptionId(printOptionId);
        order.setQuantity(quantity);
        order.setUnitPrice(unitPrice);
        order.setUnitCost(unitCost);
        order.setTotalAmount(totalAmount);
        order.setStatus(Order.STATUS_PENDING);

        Payment payment = new Payment();
        payment.setUserId(staffUserId);
        payment.setAmount(initialPayment);

        return orderRepository.saveWithInitialPayment(order, payment);
    }

    @Override
    public boolean updateOrderStatus(int orderId, String status) {
        String normalizedStatus = status == null ? "" : status.trim().toUpperCase();
        if (!isValidStatus(normalizedStatus)) {
            System.out.println("Validation Error: Status must be PENDING, PRINTING, READY, or CLAIMED.");
            return false;
        }

        Order order = orderRepository.findById(orderId);
        if (order == null || order.isArchived()) {
            System.out.println("Validation Error: Active order not found.");
            return false;
        }
        if (Order.STATUS_CLAIMED.equalsIgnoreCase(order.getStatus())) {
            System.out.println("Validation Error: A CLAIMED order is already completed and can no longer change status.");
            return false;
        }
        if (Order.STATUS_CLAIMED.equals(normalizedStatus) && order.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Validation Error: An order cannot be CLAIMED while it still has a balance.");
            return false;
        }
        return orderRepository.updateStatus(orderId, normalizedStatus);
    }

    @Override
    public Order findOrderById(int orderId) {
        return orderRepository.findById(orderId);
    }

    @Override
    public List<Order> getActiveOrders() {
        return orderRepository.findAllActive();
    }

    @Override
    public List<Order> getArchivedOrders() {
        return orderRepository.findAllArchived();
    }

    @Override
    public List<Order> searchOrdersByCustomer(String keyword, boolean archived) {
        return orderRepository.searchByCustomerName(keyword == null ? "" : keyword.trim(), archived);
    }

    @Override
    public List<Order> getOrdersForCustomer(int customerId, boolean archived) {
        return orderRepository.findByCustomerId(customerId, archived);
    }

    @Override
    public boolean archiveOrder(int orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null || order.isArchived()) {
            System.out.println("Validation Error: Active order not found.");
            return false;
        }
        return orderRepository.archiveById(orderId);
    }

    @Override
    public boolean restoreOrder(int orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null || !order.isArchived()) {
            System.out.println("Validation Error: Archived order not found.");
            return false;
        }
        return orderRepository.restoreById(orderId);
    }

    @Override
    public boolean deleteOrder(int orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            System.out.println("Validation Error: Order not found.");
            return false;
        }
        if (!order.isArchived()) {
            System.out.println("Validation Error: Archive the order first before permanent deletion.");
            return false;
        }
        return orderRepository.deleteById(orderId);
    }

    @Override
    public boolean isValidStatus(String status) {
        return Order.STATUS_PENDING.equals(status)
                || Order.STATUS_PRINTING.equals(status)
                || Order.STATUS_READY.equals(status)
                || Order.STATUS_CLAIMED.equals(status);
    }

    private boolean isValidPaymentAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) >= 0 && amount.scale() <= 2;
    }
}
