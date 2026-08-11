package service;

import dto.VNPayCallbackResult;
import entity.Address;
import entity.CartItem;
import entity.Order;
import entity.OrderDetail;
import entity.Payment;
import entity.Product;
import entity.Shipment;
import entity.User;
import entity.Voucher;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import utils.JpaUtil;
import utils.MailUtil;

public class OrderService {

    private static final String ORDER_PENDING = "PENDING";
    private static final String ORDER_CONFIRMED = "CONFIRMED";
    private static final String ORDER_SHIPPING = "SHIPPING";
    private static final String ORDER_COMPLETED = "COMPLETED";
    private static final String ORDER_CANCELLED = "CANCELLED";

    private static final String PAYMENT_PENDING = "PENDING";
    private static final String PAYMENT_PAID = "PAID";
    private static final String PAYMENT_FAILED = "FAILED";
    private static final String PAYMENT_REFUNDED = "REFUNDED";

    private static final String METHOD_COD = "COD";
    private static final String METHOD_VNPAY = "VNPAY";

    public Order checkout(
            int userID,
            int addressID,
            String voucherCode,
            String paymentMethod,
            String note) {

        String normalizedMethod = normalizePaymentMethod(paymentMethod);
        EntityManager entityManager = JpaUtil.getEntityManager();
        Order order = null;

        try {
            entityManager.getTransaction().begin();

            User user = entityManager.find(User.class, userID);
            Address address = entityManager.find(Address.class, addressID);

            if (user == null
                    || address == null
                    || address.getUser() == null
                    || !address.getUser().getUserID().equals(userID)) {

                throw new IllegalArgumentException(
                        "Invalid user or delivery address."
                );
            }

            List<CartItem> cartItems = entityManager.createQuery(
                    "SELECT i FROM CartItem i "
                    + "JOIN FETCH i.product p "
                    + "WHERE i.cart.user.userID = :userID",
                    CartItem.class
            ).setParameter("userID", userID)
                    .getResultList();

            if (cartItems.isEmpty()) {
                throw new IllegalArgumentException(
                        "Cart is empty."
                );
            }

            BigDecimal subtotal = BigDecimal.ZERO;

            for (CartItem item : cartItems) {
                Product product = item.getProduct();
                entityManager.lock(
                        product,
                        LockModeType.PESSIMISTIC_WRITE
                );

                int stock = product.getStockQuantity() == null
                        ? 0
                        : product.getStockQuantity();

                if (!Boolean.TRUE.equals(product.getIsActive())
                        || item.getQuantity() == null
                        || item.getQuantity() <= 0
                        || item.getQuantity() > stock) {

                    throw new IllegalArgumentException(
                            "Product is inactive or out of stock: "
                            + product.getProductName()
                    );
                }

                subtotal = subtotal.add(item.getLineTotal());
            }

            Voucher voucher = findValidVoucher(
                    entityManager,
                    voucherCode,
                    subtotal
            );

            BigDecimal discount = calculateVoucherDiscount(
                    voucher,
                    subtotal
            );

            if (voucher != null) {
                voucher.setQuantity(voucher.getQuantity() - 1);
            }

            BigDecimal shippingFee
                    = subtotal.compareTo(
                            BigDecimal.valueOf(1_000_000)
                    ) >= 0
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(30_000);

            order = new Order();
            order.setOrderNumber("GG" + System.currentTimeMillis());
            order.setUser(user);
            order.setAddress(address);
            order.setVoucher(voucher);
            order.setOrderStatus(ORDER_PENDING);
            order.setSubtotal(subtotal);
            order.setDiscountAmount(discount);
            order.setShippingFee(shippingFee);
            order.setTotalAmount(
                    subtotal.subtract(discount).add(shippingFee)
            );
            order.setCustomerNote(trimToNull(note));
            order.setCreatedAt(LocalDateTime.now());

            entityManager.persist(order);
            entityManager.flush();

            for (CartItem item : cartItems) {
                Product product = item.getProduct();

                OrderDetail detail = new OrderDetail();
                detail.setOrder(order);
                detail.setProduct(product);
                detail.setProductName(product.getProductName());
                detail.setQuantity(item.getQuantity());
                detail.setUnitPrice(item.getUnitPrice());
                detail.setDiscountPercent(product.getDiscountPercent());
                detail.setLineTotal(item.getLineTotal());

                entityManager.persist(detail);

                product.setStockQuantity(
                        product.getStockQuantity() - item.getQuantity()
                );
                product.setUpdatedAt(LocalDateTime.now());

                entityManager.remove(item);
            }

            Payment payment = new Payment();
            payment.setOrder(order);
            payment.setPaymentMethod(normalizedMethod);
            payment.setPaymentStatus(PAYMENT_PENDING);
            payment.setAmount(order.getTotalAmount());
            payment.setCreatedAt(LocalDateTime.now());
            entityManager.persist(payment);

            Shipment shipment = new Shipment();
            shipment.setOrder(order);
            shipment.setShipmentStatus("PREPARING");
            entityManager.persist(shipment);

            entityManager.getTransaction().commit();

        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;

        } finally {
            entityManager.close();
        }

        sendOrderPlacedEmail(order, normalizedMethod);
        return order;
    }

    public List<Order> byUser(int userID) {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT o FROM Order o "
                    + "LEFT JOIN FETCH o.address "
                    + "WHERE o.user.userID = :userID "
                    + "ORDER BY o.orderID DESC",
                    Order.class
            ).setParameter("userID", userID)
                    .getResultList();

        } finally {
            entityManager.close();
        }
    }

    public List<Order> all() {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT o FROM Order o "
                    + "JOIN FETCH o.user "
                    + "ORDER BY o.orderID DESC",
                    Order.class
            ).getResultList();

        } finally {
            entityManager.close();
        }
    }

    public Order get(int orderID) {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            List<Order> orders = entityManager.createQuery(
                    "SELECT DISTINCT o FROM Order o "
                    + "LEFT JOIN FETCH o.address "
                    + "LEFT JOIN FETCH o.details d "
                    + "LEFT JOIN FETCH d.product "
                    + "WHERE o.orderID = :orderID",
                    Order.class
            ).setParameter("orderID", orderID)
                    .getResultList();

            return orders.isEmpty() ? null : orders.get(0);

        } finally {
            entityManager.close();
        }
    }

    /**
     * Updates an order status while keeping payment status consistent.
     */
    public void status(int orderID, String newStatus) {
        String status = normalizeOrderStatus(newStatus);

        if (ORDER_CANCELLED.equals(status)) {
            cancelByAdmin(orderID);
            return;
        }

        EntityManager entityManager = JpaUtil.getEntityManager();
        String email = null;
        String orderNumber = null;

        try {
            entityManager.getTransaction().begin();

            Order order = entityManager.find(
                    Order.class,
                    orderID,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (order == null) {
                throw new IllegalArgumentException(
                        "Order does not exist."
                );
            }

            if (ORDER_CANCELLED.equals(order.getOrderStatus())) {
                throw new IllegalArgumentException(
                        "A cancelled order cannot be reopened."
                );
            }

            Payment payment = findPaymentForUpdate(
                    entityManager,
                    orderID
            );

            validateOrderPaymentTransition(order, payment, status);

            if (ORDER_COMPLETED.equals(status)
                    && payment != null
                    && METHOD_COD.equals(payment.getPaymentMethod())
                    && PAYMENT_PENDING.equals(payment.getPaymentStatus())) {

                payment.setPaymentStatus(PAYMENT_PAID);
                payment.setPaymentDate(LocalDateTime.now());
                payment.setTransactionCode(
                        "COD-" + order.getOrderNumber()
                );
            }

            order.setOrderStatus(status);
            order.setUpdatedAt(LocalDateTime.now());

            email = order.getUser().getEmail();
            orderNumber = order.getOrderNumber();

            entityManager.getTransaction().commit();

        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;

        } finally {
            entityManager.close();
        }

        sendOrderStatusEmail(email, orderNumber, status);
    }

    public void cancel(int userID, int orderID) {
        EntityManager entityManager = JpaUtil.getEntityManager();
        String email = null;
        String orderNumber = null;
        boolean changed = false;

        try {
            entityManager.getTransaction().begin();

            Order order = entityManager.find(
                    Order.class,
                    orderID,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (order == null
                    || order.getUser() == null
                    || !order.getUser().getUserID().equals(userID)) {

                throw new IllegalArgumentException(
                        "Order does not exist or does not belong to you."
                );
            }

            if (!ORDER_PENDING.equals(order.getOrderStatus())) {
                throw new IllegalArgumentException(
                        "Only a pending order can be cancelled by the customer."
                );
            }

            Payment payment = findPaymentForUpdate(
                    entityManager,
                    orderID
            );

            if (payment != null
                    && METHOD_VNPAY.equals(payment.getPaymentMethod())
                    && PAYMENT_PENDING.equals(payment.getPaymentStatus())) {

                throw new IllegalArgumentException(
                        "A VNPay order cannot be cancelled manually while "
                        + "the payment result is pending. Wait for the VNPay "
                        + "callback or ask an administrator to mark it FAILED."
                );
            }

            if (payment != null
                    && (PAYMENT_PAID.equals(payment.getPaymentStatus())
                    || PAYMENT_REFUNDED.equals(payment.getPaymentStatus()))) {

                throw new IllegalArgumentException(
                        "A paid order cannot be cancelled directly. "
                        + "Please request a refund from the administrator."
                );
            }

            changed = cancelAndRestore(
                    entityManager,
                    order,
                    payment
            );

            email = order.getUser().getEmail();
            orderNumber = order.getOrderNumber();

            entityManager.getTransaction().commit();

        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;

        } finally {
            entityManager.close();
        }

        if (changed) {
            sendCancellationEmail(
                    email,
                    orderNumber,
                    "The order was cancelled by the customer."
            );
        }
    }

    /**
     * Loads order details directly from tblOrderDetails together with Product.
     *
     * This method is intentionally separate from Order.getDetails() because
     * the Order entity is detached after the EntityManager is closed.
     */
    public List<OrderDetail> detailsByOrder(int orderID) {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT d FROM OrderDetail d "
                    + "JOIN FETCH d.product p "
                    + "WHERE d.order.orderID = :orderID "
                    + "ORDER BY d.orderDetailID",
                    OrderDetail.class
            ).setParameter("orderID", orderID)
                    .getResultList();

        } finally {
            entityManager.close();
        }
    }

    public Payment paymentByOrder(int orderID) {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            List<Payment> payments = entityManager.createQuery(
                    "SELECT p FROM Payment p "
                    + "WHERE p.order.orderID = :orderID",
                    Payment.class
            ).setParameter("orderID", orderID)
                    .getResultList();

            return payments.isEmpty() ? null : payments.get(0);

        } finally {
            entityManager.close();
        }
    }

    /**
     * Processes both VNPay return URL and IPN callbacks.
     * The method is idempotent: repeated callbacks do not update stock,
     * vouchers, payment status, or send email more than once.
     */
    public VNPayCallbackResult processVNPayCallback(
            String orderNumber,
            BigDecimal returnedAmount,
            String responseCode,
            String transactionStatus,
            String transactionCode,
            String bankCode) {

        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            return result(
                    "01",
                    "Order number is missing.",
                    false,
                    false,
                    null,
                    null
            );
        }

        EntityManager entityManager = JpaUtil.getEntityManager();
        String email = null;
        String normalizedOrderNumber = orderNumber.trim();
        Integer orderID = null;
        boolean sendPaidEmail = false;
        boolean sendFailedEmail = false;
        VNPayCallbackResult callbackResult;

        try {
            entityManager.getTransaction().begin();

            Order order = findOrderByNumberForUpdate(
                    entityManager,
                    normalizedOrderNumber
            );

            if (order == null) {
                entityManager.getTransaction().commit();

                return result(
                        "01",
                        "Order not found.",
                        false,
                        false,
                        null,
                        normalizedOrderNumber
                );
            }

            orderID = order.getOrderID();
            email = order.getUser().getEmail();

            Payment payment = findPaymentForUpdate(
                    entityManager,
                    orderID
            );

            if (payment == null) {
                entityManager.getTransaction().commit();

                return result(
                        "01",
                        "Payment record not found.",
                        false,
                        false,
                        orderID,
                        normalizedOrderNumber
                );
            }

            if (returnedAmount == null
                    || payment.getAmount() == null
                    || returnedAmount.compareTo(payment.getAmount()) != 0) {

                entityManager.getTransaction().commit();

                return result(
                        "04",
                        "VNPay amount does not match the order amount.",
                        false,
                        false,
                        orderID,
                        normalizedOrderNumber
                );
            }

            if (PAYMENT_PAID.equals(payment.getPaymentStatus())) {
                entityManager.getTransaction().commit();

                return result(
                        "02",
                        "Payment was already confirmed.",
                        true,
                        false,
                        orderID,
                        normalizedOrderNumber
                );
            }

            if (PAYMENT_FAILED.equals(payment.getPaymentStatus())
                    || PAYMENT_REFUNDED.equals(payment.getPaymentStatus())
                    || ORDER_CANCELLED.equals(order.getOrderStatus())) {

                entityManager.getTransaction().commit();

                return result(
                        "02",
                        "This payment was already processed and closed.",
                        false,
                        false,
                        orderID,
                        normalizedOrderNumber
                );
            }

            boolean successful = "00".equals(responseCode)
                    && (transactionStatus == null
                    || transactionStatus.trim().isEmpty()
                    || "00".equals(transactionStatus));

            if (successful) {
                payment.setPaymentStatus(PAYMENT_PAID);
                payment.setTransactionCode(trimToNull(transactionCode));
                payment.setBankCode(trimToNull(bankCode));
                payment.setPaymentDate(LocalDateTime.now());

                order.setOrderStatus(ORDER_CONFIRMED);
                order.setUpdatedAt(LocalDateTime.now());

                sendPaidEmail = true;

                callbackResult = result(
                        "00",
                        "Payment confirmed successfully.",
                        true,
                        true,
                        orderID,
                        normalizedOrderNumber
                );

            } else {
                cancelAndRestore(entityManager, order, payment);
                payment.setPaymentStatus(PAYMENT_FAILED);
                payment.setTransactionCode(trimToNull(transactionCode));
                payment.setBankCode(trimToNull(bankCode));

                sendFailedEmail = true;

                callbackResult = result(
                        "00",
                        "Payment failed. The order was cancelled and reserved resources were restored.",
                        false,
                        true,
                        orderID,
                        normalizedOrderNumber
                );
            }

            entityManager.getTransaction().commit();

        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;

        } finally {
            entityManager.close();
        }

        if (sendPaidEmail) {
            sendPaymentSuccessfulEmail(
                    email,
                    normalizedOrderNumber,
                    returnedAmount,
                    transactionCode,
                    bankCode
            );
        }

        if (sendFailedEmail) {
            sendPaymentFailedEmail(
                    email,
                    normalizedOrderNumber
            );
        }

        return callbackResult;
    }

    /**
     * Manual admin update. It synchronizes Order and Payment instead of
     * changing only the payment row.
     */
    public void updatePaymentByAdmin(
            int paymentID,
            String newStatus,
            String transactionCode) {

        String status = normalizePaymentStatus(newStatus);
        EntityManager entityManager = JpaUtil.getEntityManager();
        String email = null;
        String orderNumber = null;
        BigDecimal amount = null;
        boolean sendPaidEmail = false;
        boolean sendFailedEmail = false;

        try {
            entityManager.getTransaction().begin();

            Payment payment = entityManager.find(
                    Payment.class,
                    paymentID,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (payment == null) {
                throw new IllegalArgumentException(
                        "Payment does not exist."
                );
            }

            Order order = entityManager.find(
                    Order.class,
                    payment.getOrder().getOrderID(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            email = order.getUser().getEmail();
            orderNumber = order.getOrderNumber();
            amount = payment.getAmount();

            if (PAYMENT_REFUNDED.equals(payment.getPaymentStatus())) {
                throw new IllegalArgumentException(
                        "A refunded payment is read-only."
                );
            }

            if (PAYMENT_PAID.equals(status)) {
                String normalizedTransactionCode
                        = trimToNull(transactionCode);

                if (normalizedTransactionCode == null) {
                    throw new IllegalArgumentException(
                            "Transaction code is required for a paid payment."
                    );
                }

                if (ORDER_CANCELLED.equals(order.getOrderStatus())) {
                    throw new IllegalArgumentException(
                            "A cancelled order cannot be marked as paid."
                    );
                }

                sendPaidEmail = !PAYMENT_PAID.equals(
                        payment.getPaymentStatus()
                );

                payment.setPaymentStatus(PAYMENT_PAID);
                payment.setTransactionCode(normalizedTransactionCode);

                if (payment.getPaymentDate() == null) {
                    payment.setPaymentDate(LocalDateTime.now());
                }

                if (ORDER_PENDING.equals(order.getOrderStatus())) {
                    order.setOrderStatus(ORDER_CONFIRMED);
                    order.setUpdatedAt(LocalDateTime.now());
                }

            } else if (PAYMENT_FAILED.equals(status)) {
                if (PAYMENT_PAID.equals(payment.getPaymentStatus())) {
                    throw new IllegalArgumentException(
                            "A paid payment cannot be changed to FAILED. "
                            + "Use the internal refund action instead."
                    );
                }

                if (!ORDER_CANCELLED.equals(order.getOrderStatus())) {
                    cancelAndRestore(entityManager, order, payment);
                    sendFailedEmail = true;
                }

                payment.setPaymentStatus(PAYMENT_FAILED);
                payment.setTransactionCode(trimToNull(transactionCode));

            } else {
                if (!PAYMENT_PENDING.equals(payment.getPaymentStatus())) {
                    throw new IllegalArgumentException(
                            "Only a pending payment can remain PENDING."
                    );
                }

                payment.setTransactionCode(trimToNull(transactionCode));
            }

            entityManager.getTransaction().commit();

        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;

        } finally {
            entityManager.close();
        }

        if (sendPaidEmail) {
            sendPaymentSuccessfulEmail(
                    email,
                    orderNumber,
                    amount,
                    transactionCode,
                    null
            );
        }

        if (sendFailedEmail) {
            sendPaymentFailedEmail(email, orderNumber);
        }
    }

    /**
     * Records an internal refund only. No VNPay refund API is called here.
     */
    public void markInternalRefund(int paymentID) {
        EntityManager entityManager = JpaUtil.getEntityManager();
        String email = null;
        String orderNumber = null;
        boolean resourcesRestored = false;

        try {
            entityManager.getTransaction().begin();

            Payment payment = entityManager.find(
                    Payment.class,
                    paymentID,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (payment == null) {
                throw new IllegalArgumentException(
                        "Payment does not exist."
                );
            }

            if (!PAYMENT_PAID.equals(payment.getPaymentStatus())) {
                throw new IllegalArgumentException(
                        "Only a PAID payment can be marked as refunded."
                );
            }

            Order order = entityManager.find(
                    Order.class,
                    payment.getOrder().getOrderID(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (ORDER_PENDING.equals(order.getOrderStatus())
                    || ORDER_CONFIRMED.equals(order.getOrderStatus())) {

                restoreReservedResources(entityManager, order);
                order.setOrderStatus(ORDER_CANCELLED);
                order.setUpdatedAt(LocalDateTime.now());
                resourcesRestored = true;
            }

            payment.setPaymentStatus(PAYMENT_REFUNDED);

            email = order.getUser().getEmail();
            orderNumber = order.getOrderNumber();

            entityManager.getTransaction().commit();

        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;

        } finally {
            entityManager.close();
        }

        sendInternalRefundEmail(
                email,
                orderNumber,
                resourcesRestored
        );
    }

    private void cancelByAdmin(int orderID) {
        EntityManager entityManager = JpaUtil.getEntityManager();
        String email = null;
        String orderNumber = null;
        boolean changed = false;

        try {
            entityManager.getTransaction().begin();

            Order order = entityManager.find(
                    Order.class,
                    orderID,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (order == null) {
                throw new IllegalArgumentException(
                        "Order does not exist."
                );
            }

            if (ORDER_SHIPPING.equals(order.getOrderStatus())
                    || ORDER_COMPLETED.equals(order.getOrderStatus())) {

                throw new IllegalArgumentException(
                        "A shipping or completed order cannot be soft-deleted."
                );
            }

            Payment payment = findPaymentForUpdate(
                    entityManager,
                    orderID
            );

            if (payment != null
                    && METHOD_VNPAY.equals(payment.getPaymentMethod())
                    && PAYMENT_PENDING.equals(payment.getPaymentStatus())) {

                throw new IllegalArgumentException(
                        "Mark the VNPay payment as FAILED instead of cancelling "
                        + "the order directly. This prevents a late successful "
                        + "callback from conflicting with a cancelled order."
                );
            }

            if (payment != null
                    && PAYMENT_PAID.equals(payment.getPaymentStatus())) {

                throw new IllegalArgumentException(
                        "Mark the payment as internally refunded before cancelling a paid order."
                );
            }

            changed = cancelAndRestore(
                    entityManager,
                    order,
                    payment
            );

            email = order.getUser().getEmail();
            orderNumber = order.getOrderNumber();

            entityManager.getTransaction().commit();

        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;

        } finally {
            entityManager.close();
        }

        if (changed) {
            sendCancellationEmail(
                    email,
                    orderNumber,
                    "The order was cancelled by an administrator."
            );
        }
    }

    private boolean cancelAndRestore(
            EntityManager entityManager,
            Order order,
            Payment payment) {

        if (ORDER_CANCELLED.equals(order.getOrderStatus())) {
            return false;
        }

        restoreReservedResources(entityManager, order);

        order.setOrderStatus(ORDER_CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());

        if (payment != null
                && !PAYMENT_PAID.equals(payment.getPaymentStatus())
                && !PAYMENT_REFUNDED.equals(payment.getPaymentStatus())) {

            payment.setPaymentStatus(PAYMENT_FAILED);
        }

        return true;
    }

    private void restoreReservedResources(
            EntityManager entityManager,
            Order order) {

        List<OrderDetail> details = entityManager.createQuery(
                "SELECT d FROM OrderDetail d "
                + "JOIN FETCH d.product "
                + "WHERE d.order.orderID = :orderID",
                OrderDetail.class
        ).setParameter("orderID", order.getOrderID())
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();

        for (OrderDetail detail : details) {
            Product product = detail.getProduct();
            int currentStock = product.getStockQuantity() == null
                    ? 0
                    : product.getStockQuantity();
            int returnedQuantity = detail.getQuantity() == null
                    ? 0
                    : detail.getQuantity();

            product.setStockQuantity(
                    currentStock + returnedQuantity
            );
            product.setUpdatedAt(LocalDateTime.now());
        }

        Voucher voucher = order.getVoucher();

        if (voucher != null) {
            entityManager.lock(
                    voucher,
                    LockModeType.PESSIMISTIC_WRITE
            );

            int currentQuantity = voucher.getQuantity() == null
                    ? 0
                    : voucher.getQuantity();

            voucher.setQuantity(currentQuantity + 1);
        }
    }

    private Voucher findValidVoucher(
            EntityManager entityManager,
            String voucherCode,
            BigDecimal subtotal) {

        if (voucherCode == null || voucherCode.trim().isEmpty()) {
            return null;
        }

        List<Voucher> vouchers = entityManager.createQuery(
                "SELECT v FROM Voucher v "
                + "WHERE UPPER(v.code) = :code "
                + "AND v.isActive = true",
                Voucher.class
        ).setParameter(
                "code",
                voucherCode.trim().toUpperCase()
        ).setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();

        if (vouchers.isEmpty()) {
            throw new IllegalArgumentException(
                    "Voucher does not exist or is inactive."
            );
        }

        Voucher voucher = vouchers.get(0);
        LocalDateTime now = LocalDateTime.now();
        int quantity = voucher.getQuantity() == null
                ? 0
                : voucher.getQuantity();
        BigDecimal minimumOrder = voucher.getMinOrderAmount() == null
                ? BigDecimal.ZERO
                : voucher.getMinOrderAmount();

        boolean dateValid = voucher.getStartDate() != null
                && voucher.getEndDate() != null
                && !now.isBefore(voucher.getStartDate())
                && !now.isAfter(voucher.getEndDate());

        if (quantity <= 0
                || !dateValid
                || subtotal.compareTo(minimumOrder) < 0) {

            throw new IllegalArgumentException(
                    "Voucher is expired, out of quantity, or does not meet the minimum order value."
            );
        }

        return voucher;
    }

    private BigDecimal calculateVoucherDiscount(
            Voucher voucher,
            BigDecimal subtotal) {

        if (voucher == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal discountValue = voucher.getDiscountValue() == null
                ? BigDecimal.ZERO
                : voucher.getDiscountValue();
        BigDecimal discount;

        if ("PERCENT".equalsIgnoreCase(voucher.getDiscountType())) {
            discount = subtotal.multiply(discountValue)
                    .divide(
                            BigDecimal.valueOf(100),
                            2,
                            RoundingMode.HALF_UP
                    );
        } else {
            discount = discountValue;
        }

        if (voucher.getMaxDiscountAmount() != null
                && discount.compareTo(
                        voucher.getMaxDiscountAmount()
                ) > 0) {

            discount = voucher.getMaxDiscountAmount();
        }

        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }

        return discount.max(BigDecimal.ZERO);
    }

    private Order findOrderByNumberForUpdate(
            EntityManager entityManager,
            String orderNumber) {

        List<Order> orders = entityManager.createQuery(
                "SELECT o FROM Order o "
                + "JOIN FETCH o.user "
                + "LEFT JOIN FETCH o.voucher "
                + "WHERE o.orderNumber = :orderNumber",
                Order.class
        ).setParameter("orderNumber", orderNumber)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();

        return orders.isEmpty() ? null : orders.get(0);
    }

    private Payment findPaymentForUpdate(
            EntityManager entityManager,
            int orderID) {

        List<Payment> payments = entityManager.createQuery(
                "SELECT p FROM Payment p "
                + "WHERE p.order.orderID = :orderID",
                Payment.class
        ).setParameter("orderID", orderID)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();

        return payments.isEmpty() ? null : payments.get(0);
    }

    private void validateOrderPaymentTransition(
            Order order,
            Payment payment,
            String targetStatus) {

        if (payment == null) {
            return;
        }

        boolean vnpay = METHOD_VNPAY.equals(
                payment.getPaymentMethod()
        );

        if ((ORDER_CONFIRMED.equals(targetStatus)
                || ORDER_SHIPPING.equals(targetStatus)
                || ORDER_COMPLETED.equals(targetStatus))
                && vnpay
                && !PAYMENT_PAID.equals(payment.getPaymentStatus())) {

            throw new IllegalArgumentException(
                    "A VNPay order must be PAID before it can be confirmed, shipped, or completed."
            );
        }

        if (ORDER_SHIPPING.equals(targetStatus)
                && ORDER_PENDING.equals(order.getOrderStatus())) {

            throw new IllegalArgumentException(
                    "Confirm the order before changing it to SHIPPING."
            );
        }
    }

    private String normalizePaymentMethod(String paymentMethod) {
        String method = paymentMethod == null
                ? ""
                : paymentMethod.trim().toUpperCase();

        if (!Arrays.asList(METHOD_COD, METHOD_VNPAY)
                .contains(method)) {

            throw new IllegalArgumentException(
                    "Payment method must be COD or VNPAY."
            );
        }

        return method;
    }

    private String normalizeOrderStatus(String status) {
        String normalized = status == null
                ? ""
                : status.trim().toUpperCase();

        if (!Arrays.asList(
                ORDER_PENDING,
                ORDER_CONFIRMED,
                ORDER_SHIPPING,
                ORDER_COMPLETED,
                ORDER_CANCELLED
        ).contains(normalized)) {

            throw new IllegalArgumentException(
                    "Invalid order status."
            );
        }

        return normalized;
    }

    private String normalizePaymentStatus(String status) {
        String normalized = status == null
                ? ""
                : status.trim().toUpperCase();

        if (!Arrays.asList(
                PAYMENT_PENDING,
                PAYMENT_PAID,
                PAYMENT_FAILED
        ).contains(normalized)) {

            throw new IllegalArgumentException(
                    "Invalid payment status."
            );
        }

        return normalized;
    }

    private VNPayCallbackResult result(
            String responseCode,
            String message,
            boolean paymentSuccessful,
            boolean stateChanged,
            Integer orderID,
            String orderNumber) {

        return new VNPayCallbackResult(
                responseCode,
                message,
                paymentSuccessful,
                stateChanged,
                orderID,
                orderNumber
        );
    }

    private void sendOrderPlacedEmail(
            Order order,
            String paymentMethod) {

        if (order == null
                || order.getUser() == null
                || order.getUser().getEmail() == null) {
            return;
        }

        boolean vnpay = METHOD_VNPAY.equals(paymentMethod);

        String subject = vnpay
                ? "GamerGear order awaiting VNPay payment - "
                + order.getOrderNumber()
                : "GamerGear COD order received - "
                + order.getOrderNumber();

        String paymentMessage = vnpay
                ? "Your order has been created and is awaiting VNPay payment confirmation."
                : "Your order has been received. Payment will be collected on delivery.";

        MailUtil.send(
                order.getUser().getEmail(),
                subject,
                "<h2>Order created</h2>"
                + "<p>Order: <strong>"
                + order.getOrderNumber()
                + "</strong></p>"
                + "<p>Total: "
                + order.getTotalAmount()
                + " VND</p>"
                + "<p>"
                + paymentMessage
                + "</p>"
        );
    }

    private void sendPaymentSuccessfulEmail(
            String email,
            String orderNumber,
            BigDecimal amount,
            String transactionCode,
            String bankCode) {

        if (email == null || email.trim().isEmpty()) {
            return;
        }

        MailUtil.send(
                email,
                "GamerGear payment successful - " + orderNumber,
                "<h2>Payment successful</h2>"
                + "<p>Order: <strong>"
                + orderNumber
                + "</strong></p>"
                + "<p>Amount: "
                + amount
                + " VND</p>"
                + "<p>Transaction: "
                + safe(transactionCode)
                + "</p>"
                + "<p>Bank: "
                + safe(bankCode)
                + "</p>"
                + "<p>Your order is now CONFIRMED.</p>"
        );
    }

    private void sendPaymentFailedEmail(
            String email,
            String orderNumber) {

        if (email == null || email.trim().isEmpty()) {
            return;
        }

        MailUtil.send(
                email,
                "GamerGear payment failed - " + orderNumber,
                "<h2>Payment was not completed</h2>"
                + "<p>Order: <strong>"
                + orderNumber
                + "</strong></p>"
                + "<p>The order was cancelled. Reserved product stock "
                + "and voucher quantity were restored.</p>"
        );
    }

    private void sendCancellationEmail(
            String email,
            String orderNumber,
            String reason) {

        if (email == null || email.trim().isEmpty()) {
            return;
        }

        MailUtil.send(
                email,
                "GamerGear order cancelled - " + orderNumber,
                "<h2>Order cancelled</h2>"
                + "<p>Order: <strong>"
                + orderNumber
                + "</strong></p>"
                + "<p>"
                + reason
                + "</p>"
                + "<p>Reserved product stock and voucher quantity "
                + "were restored.</p>"
        );
    }

    private void sendOrderStatusEmail(
            String email,
            String orderNumber,
            String status) {

        if (email == null || email.trim().isEmpty()) {
            return;
        }

        MailUtil.send(
                email,
                "GamerGear order status updated - " + orderNumber,
                "<h2>Order status updated</h2>"
                + "<p>Order: <strong>"
                + orderNumber
                + "</strong></p>"
                + "<p>New status: <strong>"
                + status
                + "</strong></p>"
        );
    }

    private void sendInternalRefundEmail(
            String email,
            String orderNumber,
            boolean resourcesRestored) {

        if (email == null || email.trim().isEmpty()) {
            return;
        }

        String resourceMessage = resourcesRestored
                ? "The order was cancelled and reserved stock/voucher were restored."
                : "The order had already entered shipping/completed processing, so stock was not restored automatically.";

        MailUtil.send(
                email,
                "GamerGear internal refund recorded - " + orderNumber,
                "<h2>Internal refund recorded</h2>"
                + "<p>Order: <strong>"
                + orderNumber
                + "</strong></p>"
                + "<p>This action only records REFUNDED inside GamerGear. "
                + "It does not call the VNPay refund API.</p>"
                + "<p>"
                + resourceMessage
                + "</p>"
        );
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty()
                ? "N/A"
                : value.trim();
    }

    private void rollback(EntityManager entityManager) {
        if (entityManager.getTransaction().isActive()) {
            entityManager.getTransaction().rollback();
        }
    }
}
