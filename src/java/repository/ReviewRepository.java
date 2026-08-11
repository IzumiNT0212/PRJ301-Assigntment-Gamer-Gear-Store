package repository;

import entity.Review;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import utils.JpaUtil;

public class ReviewRepository extends BaseRepository<Review> {

    public ReviewRepository() {
        super(Review.class);
    }

    public List<Review> findAllDetailed() {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT r FROM Review r "
                    + "JOIN FETCH r.user u "
                    + "JOIN FETCH r.product p "
                    + "JOIN FETCH r.order o "
                    + "ORDER BY r.reviewID DESC",
                    Review.class
            ).getResultList();

        } finally {
            entityManager.close();
        }
    }

    public Review findByUserProductOrder(
            int userID,
            int productID,
            int orderID) {

        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            TypedQuery<Review> query = entityManager.createQuery(
                    "SELECT r FROM Review r "
                    + "JOIN FETCH r.user u "
                    + "JOIN FETCH r.product p "
                    + "JOIN FETCH r.order o "
                    + "WHERE u.userID = :userID "
                    + "AND p.productID = :productID "
                    + "AND o.orderID = :orderID",
                    Review.class
            );

            query.setParameter("userID", userID);
            query.setParameter("productID", productID);
            query.setParameter("orderID", orderID);
            query.setMaxResults(1);

            return query.getSingleResult();

        } catch (NoResultException exception) {
            return null;

        } finally {
            entityManager.close();
        }
    }

    public List<Review> findByOrderAndUser(
            int orderID,
            int userID) {

        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT r FROM Review r "
                    + "JOIN FETCH r.product p "
                    + "JOIN FETCH r.order o "
                    + "JOIN FETCH r.user u "
                    + "WHERE o.orderID = :orderID "
                    + "AND u.userID = :userID "
                    + "ORDER BY r.reviewID DESC",
                    Review.class
            ).setParameter("orderID", orderID)
                    .setParameter("userID", userID)
                    .getResultList();

        } finally {
            entityManager.close();
        }
    }
}
