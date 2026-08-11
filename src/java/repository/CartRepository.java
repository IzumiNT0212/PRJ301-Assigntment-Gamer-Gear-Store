package repository;

import entity.Cart;
import entity.CartItem;
import java.util.List;
import javax.persistence.EntityManager;
import utils.JpaUtil;

public class CartRepository extends BaseRepository<Cart> {

    public CartRepository() {
        super(Cart.class);
    }

    public Cart findByUser(int userID) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Cart> result = em.createQuery(
                    "SELECT c FROM Cart c "
                    + "JOIN FETCH c.user "
                    + "WHERE c.user.userID = :userID",
                    Cart.class
            )
                    .setParameter("userID", userID)
                    .getResultList();

            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    public List<Cart> findAllDetailed() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT c FROM Cart c "
                    + "JOIN FETCH c.user "
                    + "LEFT JOIN FETCH c.items "
                    + "ORDER BY c.cartID",
                    Cart.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Cart findDetailed(int cartID) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Cart> result = em.createQuery(
                    "SELECT DISTINCT c FROM Cart c "
                    + "JOIN FETCH c.user "
                    + "LEFT JOIN FETCH c.items "
                    + "WHERE c.cartID = :cartID",
                    Cart.class
            )
                    .setParameter("cartID", cartID)
                    .getResultList();

            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    public List<CartItem> items(int userID) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT i FROM CartItem i "
                    + "JOIN FETCH i.product p "
                    + "WHERE i.cart.user.userID = :userID "
                    + "ORDER BY i.cartItemID",
                    CartItem.class
            )
                    .setParameter("userID", userID)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public void deleteWithItems(int cartID) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            em.createQuery(
                    "DELETE FROM CartItem i WHERE i.cart.cartID = :cartID"
            )
                    .setParameter("cartID", cartID)
                    .executeUpdate();

            Cart cart = em.find(Cart.class, cartID);
            if (cart != null) {
                em.remove(cart);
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
