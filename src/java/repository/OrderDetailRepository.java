package repository;

import entity.OrderDetail;
import java.math.BigDecimal;
import java.util.List;
import javax.persistence.EntityManager;
import utils.JpaUtil;

public class OrderDetailRepository extends BaseRepository<OrderDetail> {

    public OrderDetailRepository() {
        super(OrderDetail.class);
    }

    public List<OrderDetail> findAllDetailed() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT d FROM OrderDetail d "
                    + "JOIN FETCH d.order o "
                    + "JOIN FETCH d.product p "
                    + "ORDER BY d.orderDetailID",
                    OrderDetail.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public OrderDetail findDetailed(int orderDetailID) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<OrderDetail> result = em.createQuery(
                    "SELECT d FROM OrderDetail d "
                    + "JOIN FETCH d.order o "
                    + "JOIN FETCH d.product p "
                    + "WHERE d.orderDetailID = :id",
                    OrderDetail.class
            )
                    .setParameter("id", orderDetailID)
                    .getResultList();

            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    public void recalculateOrder(int orderID) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            BigDecimal subtotal = em.createQuery(
                    "SELECT SUM(d.lineTotal) FROM OrderDetail d "
                    + "WHERE d.order.orderID = :orderID",
                    BigDecimal.class
            )
                    .setParameter("orderID", orderID)
                    .getSingleResult();

            entity.Order order = em.find(entity.Order.class, orderID);
            if (order != null) {
                subtotal = subtotal == null
                        ? BigDecimal.ZERO
                        : subtotal;

                BigDecimal discount = order.getDiscountAmount() == null
                        ? BigDecimal.ZERO
                        : order.getDiscountAmount();

                BigDecimal shipping = order.getShippingFee() == null
                        ? BigDecimal.ZERO
                        : order.getShippingFee();

                BigDecimal total = subtotal
                        .subtract(discount)
                        .add(shipping);

                if (total.compareTo(BigDecimal.ZERO) < 0) {
                    total = BigDecimal.ZERO;
                }

                order.setSubtotal(subtotal);
                order.setTotalAmount(total);
                order.setUpdatedAt(java.time.LocalDateTime.now());
            }

            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
