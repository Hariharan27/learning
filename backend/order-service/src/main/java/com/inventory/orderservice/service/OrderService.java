package com.inventory.orderservice.service;

import com.inventory.orderservice.entity.Order;
import com.inventory.orderservice.entity.OrderStatus;
import com.inventory.orderservice.entity.OrderType;
import com.inventory.orderservice.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Order management operations.
 * Provides business logic for order processing, fulfillment, and lifecycle management.
 */
public interface OrderService {

    // Basic CRUD Operations
    Order createOrder(Order order);
    Order updateOrder(Long orderId, Order order);
    void deleteOrder(Long orderId);
    Optional<Order> getOrderById(Long orderId);
    Optional<Order> getOrderByOrderNumber(String orderNumber);
    List<Order> getAllOrders();
    Page<Order> getAllOrders(Pageable pageable);

    // Order Status Management
    void updateOrderStatus(Long orderId, OrderStatus status);
    void confirmOrder(Long orderId);
    void processOrder(Long orderId);
    void shipOrder(Long orderId);
    void deliverOrder(Long orderId);
    void cancelOrder(Long orderId, String reason);
    void refundOrder(Long orderId, String reason);
    void holdOrder(Long orderId, String reason);
    void backorderOrder(Long orderId, String reason);

    // Payment Status Management
    void updatePaymentStatus(Long orderId, PaymentStatus status);
    void markAsPaid(Long orderId);
    void markAsFailed(Long orderId, String reason);
    void refundPayment(Long orderId, BigDecimal amount, String reason);
    void cancelPayment(Long orderId, String reason);

    // Order Type Operations
    List<Order> getOrdersByType(OrderType orderType);
    Page<Order> getOrdersByType(OrderType orderType, Pageable pageable);
    void changeOrderType(Long orderId, OrderType newType);

    // Customer-based Operations
    List<Order> getOrdersByCustomer(Long customerId);
    Page<Order> getOrdersByCustomer(Long customerId, Pageable pageable);
    List<Order> getOrdersByCustomerEmail(String customerEmail);
    List<Order> getOrdersByCustomerPhone(String customerPhone);
    BigDecimal getCustomerTotalSpend(Long customerId, LocalDateTime startDate, LocalDateTime endDate);
    int getCustomerOrderCount(Long customerId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getCustomerOrderHistory(Long customerId);

    // Date-based Operations
    List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    Page<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<Order> getOrdersByDate(LocalDateTime date);
    List<Order> getOrdersByMonth(int year, int month);
    List<Order> getOrdersByYear(int year);
    List<Order> getRecentOrders(int days);

    // Amount-based Operations
    List<Order> getOrdersByAmountRange(BigDecimal minAmount, BigDecimal maxAmount);
    List<Order> getOrdersAboveAmount(BigDecimal minAmount);
    List<Order> getOrdersBelowAmount(BigDecimal maxAmount);
    List<Order> getHighValueOrders(BigDecimal threshold);
    List<Order> getLowValueOrders(BigDecimal threshold);

    // Search and Filter Operations
    List<Order> searchOrdersByOrderNumber(String orderNumber);
    List<Order> searchOrdersByCustomerName(String customerName);
    Page<Order> searchOrders(String searchTerm, Pageable pageable);
    Page<Order> searchOrdersAdvanced(Long customerId, OrderType orderType, OrderStatus orderStatus,
                                   PaymentStatus paymentStatus, BigDecimal minAmount, BigDecimal maxAmount,
                                   LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // Order Items Operations
    void addOrderItem(Long orderId, Long productId, Integer quantity, BigDecimal unitPrice);
    void updateOrderItem(Long orderId, Long orderItemId, Integer quantity, BigDecimal unitPrice);
    void removeOrderItem(Long orderId, Long orderItemId);
    void updateOrderItemStatus(Long orderId, Long orderItemId, String status);
    List<Object> getOrderItems(Long orderId);
    BigDecimal calculateOrderTotal(Long orderId);
    void recalculateOrderTotal(Long orderId);

    // Inventory Integration Operations
    boolean checkInventoryAvailability(Long orderId);
    void allocateInventory(Long orderId);
    void deallocateInventory(Long orderId);
    void reserveInventory(Long orderId);
    void releaseInventoryReservation(Long orderId);
    List<Object> getInventoryAllocationStatus(Long orderId);

    // Shipping and Fulfillment Operations
    void assignShippingMethod(Long orderId, String shippingMethod);
    void updateShippingAddress(Long orderId, String address, String city, String state, String country, String postalCode);
    void generateShippingLabel(Long orderId);
    void trackShipment(Long orderId, String trackingNumber);
    void updateShipmentStatus(Long orderId, String status);
    List<Object> getShippingHistory(Long orderId);

    // Supplier Operations (for Purchase Orders)
    List<Order> getOrdersBySupplier(Long supplierId);
    Page<Order> getOrdersBySupplier(Long supplierId, Pageable pageable);
    void assignSupplier(Long orderId, Long supplierId);
    void updateSupplierOrderStatus(Long orderId, String status);
    List<Object> getSupplierOrderHistory(Long supplierId);

    // Bulk Operations
    List<Order> createOrders(List<Order> orders);
    void deleteOrders(List<Long> orderIds);
    void updateOrderStatuses(List<Long> orderIds, OrderStatus status);
    void updatePaymentStatuses(List<Long> orderIds, PaymentStatus status);
    void assignSuppliersToOrders(List<Long> orderIds, Long supplierId);

    // Analytics and Statistics Operations
    long getTotalOrderCount();
    long getOrdersByStatusCount(OrderStatus status);
    long getOrdersByTypeCount(OrderType orderType);
    long getOrdersByPaymentStatusCount(PaymentStatus paymentStatus);
    BigDecimal getTotalOrderValue();
    BigDecimal getAverageOrderValue();
    BigDecimal getTotalOrderValueByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getOrderCreationStats(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getOrderStatusDistribution();
    List<Object> getOrderTypeDistribution();
    List<Object> getPaymentStatusDistribution();
    List<Object> getOrderValueDistribution();
    List<Object> getOrderFulfillmentStats(LocalDateTime startDate, LocalDateTime endDate);

    // Business Logic Operations
    boolean isOrderValid(Order order);
    boolean canOrderBeCancelled(Long orderId);
    boolean canOrderBeRefunded(Long orderId);
    boolean canOrderBeShipped(Long orderId);
    void validateOrderData(Order order);
    void checkOrderPermissions(Long orderId, String operation);
    boolean canUserAccessOrder(Long orderId, String resourceType, Long resourceId);

    // Order Processing Operations
    void processOrderPayment(Long orderId, String paymentMethod, String transactionId);
    void validateOrderItems(Long orderId);
    void checkOrderConstraints(Long orderId);
    void applyOrderDiscounts(Long orderId, BigDecimal discountAmount, String discountCode);
    void applyOrderTaxes(Long orderId, BigDecimal taxAmount);
    void calculateOrderTotals(Long orderId);

    // Audit and History Operations
    void logOrderActivity(Long orderId, String action, String details, String userId);
    List<Object> getOrderAuditLogs(Long orderId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getOrderChangeHistory(Long orderId);
    List<Object> getOrderStatusHistory(Long orderId);

    // Performance and Optimization Operations
    List<Order> getRecentlyCreatedOrders(int limit);
    List<Order> getHighPriorityOrders();
    List<Order> getOrdersNeedingAttention();
    List<Order> getDelayedOrders(int daysThreshold);
    List<Order> getOrdersWithIssues();
    void optimizeOrderProcessing();

    // Import/Export Operations
    List<Order> importOrdersFromCsv(String csvContent);
    String exportOrdersToCsv(List<Long> orderIds);
    List<Order> importOrdersFromJson(String jsonContent);
    String exportOrdersToJson(List<Long> orderIds);
    String exportOrderReport(Long customerId, LocalDateTime startDate, LocalDateTime endDate);

    // Notification Operations
    void sendOrderConfirmation(Long orderId);
    void sendOrderStatusUpdate(Long orderId, OrderStatus newStatus);
    void sendOrderShippedNotification(Long orderId);
    void sendOrderDeliveredNotification(Long orderId);
    void sendOrderCancellationNotification(Long orderId, String reason);
    void sendPaymentConfirmation(Long orderId);
    void sendPaymentFailedNotification(Long orderId, String reason);
    void sendOrderReminder(Long orderId, int daysSinceCreation);

    // Data Validation Operations
    boolean isValidOrderNumber(String orderNumber);
    boolean isValidOrderAmount(BigDecimal amount);
    boolean isValidCustomerEmail(String email);
    boolean isValidCustomerPhone(String phone);
    void validateOrderNumber(String orderNumber);
    void validateOrderAmount(BigDecimal amount);
    void validateCustomerEmail(String email);
    void validateCustomerPhone(String phone);

    // Health Check Operations
    boolean isServiceHealthy();
    long getDatabaseConnectionCount();
    double getAverageResponseTime();
    List<String> getServiceStatus();
    long getOrderCacheSize();
    double getOrderCacheHitRate();
    boolean isOrderDataConsistent();
    List<String> getOrderDataIssues();
    boolean areOrdersBalanced();
    List<String> getOrderBalanceIssues();
} 