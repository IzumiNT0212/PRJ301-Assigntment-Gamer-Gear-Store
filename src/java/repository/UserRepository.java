package repository;

import entity.User;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import utils.JpaUtil;

public class UserRepository extends BaseRepository<User> {

    public UserRepository() {
        super(User.class);
    }

    private User findOne(
            String jpql,
            String parameterName,
            Object value) {

        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            TypedQuery<User> query = entityManager.createQuery(
                    jpql,
                    User.class
            );

            query.setParameter(parameterName, value);
            query.setMaxResults(1);

            return query.getSingleResult();

        } catch (NoResultException exception) {
            return null;
        } finally {
            entityManager.close();
        }
    }

    public User findByUsername(String username) {
        return findOne(
                "SELECT u "
                + "FROM User u "
                + "JOIN FETCH u.role "
                + "WHERE LOWER(u.username) = LOWER(:username)",
                "username",
                username
        );
    }

    public User findByEmail(String email) {
        return findOne(
                "SELECT u "
                + "FROM User u "
                + "JOIN FETCH u.role "
                + "WHERE LOWER(u.email) = LOWER(:email)",
                "email",
                email
        );
    }

    public User findByResetToken(String token) {
        return findOne(
                "SELECT u "
                + "FROM User u "
                + "WHERE u.resetToken = :token",
                "token",
                token
        );
    }

    public User findByVerificationToken(String token) {
        return findOne(
                "SELECT u "
                + "FROM User u "
                + "WHERE u.verificationToken = :token",
                "token",
                token
        );
    }

    public List<User> findAllNotDeleted() {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT u "
                    + "FROM User u "
                    + "JOIN FETCH u.role "
                    + "WHERE UPPER(u.status) <> 'DELETED' "
                    + "ORDER BY u.userID",
                    User.class
            ).getResultList();
        } finally {
            entityManager.close();
        }
    }

    public long countActiveUsersByRoleName(String roleName) {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            Long count = entityManager.createQuery(
                    "SELECT COUNT(u) "
                    + "FROM User u "
                    + "WHERE UPPER(u.status) = 'ACTIVE' "
                    + "AND LOWER(u.role.roleName) = LOWER(:roleName)",
                    Long.class
            ).setParameter("roleName", roleName)
                    .getSingleResult();

            return count == null ? 0L : count;
        } finally {
            entityManager.close();
        }
    }

    public long countOrdersByUser(int userID) {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            Long count = entityManager.createQuery(
                    "SELECT COUNT(o) "
                    + "FROM Order o "
                    + "WHERE o.user.userID = :userID",
                    Long.class
            ).setParameter("userID", userID)
                    .getSingleResult();

            return count == null ? 0L : count;
        } finally {
            entityManager.close();
        }
    }

    /**
     * Permanently deletes a user who has no orders.
     *
     * Cart items, cart, wishlist entries and addresses are deleted first
     * because they reference tblUsers through foreign keys.
     */
    public void deletePermanently(int userID) {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            entityManager.getTransaction().begin();

            Long orderCount = entityManager.createQuery(
                    "SELECT COUNT(o) "
                    + "FROM Order o "
                    + "WHERE o.user.userID = :userID",
                    Long.class
            ).setParameter("userID", userID)
                    .getSingleResult();

            if (orderCount != null && orderCount > 0L) {
                throw new IllegalStateException(
                        "Users with order history cannot be permanently deleted."
                );
            }

            entityManager.createQuery(
                    "DELETE FROM Review r "
                    + "WHERE r.user.userID = :userID"
            ).setParameter("userID", userID)
                    .executeUpdate();

            entityManager.createQuery(
                    "DELETE FROM Wishlist w "
                    + "WHERE w.user.userID = :userID"
            ).setParameter("userID", userID)
                    .executeUpdate();

            entityManager.createQuery(
                    "DELETE FROM CartItem ci "
                    + "WHERE ci.cart.cartID IN ("
                    + "SELECT c.cartID "
                    + "FROM Cart c "
                    + "WHERE c.user.userID = :userID"
                    + ")"
            ).setParameter("userID", userID)
                    .executeUpdate();

            entityManager.createQuery(
                    "DELETE FROM Cart c "
                    + "WHERE c.user.userID = :userID"
            ).setParameter("userID", userID)
                    .executeUpdate();

            entityManager.createQuery(
                    "DELETE FROM Address a "
                    + "WHERE a.user.userID = :userID"
            ).setParameter("userID", userID)
                    .executeUpdate();

            entityManager.clear();

            User user = entityManager.find(
                    User.class,
                    userID
            );

            if (user != null) {
                entityManager.remove(user);
            }

            entityManager.getTransaction().commit();

        } catch (RuntimeException exception) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }

            throw exception;
        } finally {
            entityManager.close();
        }
    }

    public List<User> search(
            String keyword,
            int page,
            int size) {

        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            String normalizedKeyword = keyword == null
                    ? ""
                    : keyword.trim().toLowerCase();

            return entityManager.createQuery(
                    "SELECT u "
                    + "FROM User u "
                    + "JOIN FETCH u.role "
                    + "WHERE UPPER(u.status) <> 'DELETED' "
                    + "AND (:keyword = '' "
                    + "OR LOWER(u.username) LIKE :pattern "
                    + "OR LOWER(u.email) LIKE :pattern "
                    + "OR LOWER(u.fullName) LIKE :pattern) "
                    + "ORDER BY u.userID DESC",
                    User.class
            ).setParameter("keyword", normalizedKeyword)
                    .setParameter(
                            "pattern",
                            "%" + normalizedKeyword + "%"
                    )
                    .setFirstResult((page - 1) * size)
                    .setMaxResults(size)
                    .getResultList();

        } finally {
            entityManager.close();
        }
    }
}
