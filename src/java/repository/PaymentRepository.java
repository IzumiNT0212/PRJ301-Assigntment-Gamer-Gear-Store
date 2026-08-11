package repository;

import entity.Payment;
import java.util.List;
import javax.persistence.EntityManager;
import utils.JpaUtil;

public class PaymentRepository extends BaseRepository<Payment> {

    public PaymentRepository() {
        super(Payment.class);
    }

    public List<Payment> findAllDetailed() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Payment p "
                    + "JOIN FETCH p.order o "
                    + "ORDER BY p.paymentID DESC",
                    Payment.class
            ).getResultList();
        } finally {
            em.close();
        }
    }
}
