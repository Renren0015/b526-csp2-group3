package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Order;
import java.math.BigDecimal;
import java.util.List;

/**
 * Business rules for creating, searching, and updating orders.
 */
public interface OrderService {

    int createOrder(int customerId, int staffUserId, int serviceId,
            int sizeOptionId, int materialOptionId, int printOptionId,
            int quantity, BigDecimal initialPayment);

    boolean updateOrderStatus(int orderId, String status);

    Order findOrderById(int orderId);

    List<Order> getActiveOrders();

    List<Order> getArchivedOrders();

    List<Order> searchOrdersByCustomer(String keyword, boolean archived);

    List<Order> getOrdersForCustomer(int customerId, boolean archived);

    boolean archiveOrder(int orderId);

    boolean restoreOrder(int orderId);

    boolean deleteOrder(int orderId);

    boolean isValidStatus(String status);
}
