package repository;
import entity.*; import java.util.*; import javax.persistence.*; import utils.JpaUtil;
public class CartRepository extends BaseRepository<Cart>{
 public CartRepository(){super(Cart.class);} public Cart findByUser(int uid){EntityManager em=JpaUtil.getEntityManager();try{List<Cart> r=em.createQuery("SELECT c FROM Cart c WHERE c.user.userID=:u",Cart.class).setParameter("u",uid).getResultList();return r.isEmpty()?null:r.get(0);}finally{em.close();}}
 public List<CartItem> items(int uid){EntityManager em=JpaUtil.getEntityManager();try{return em.createQuery("SELECT i FROM CartItem i JOIN FETCH i.product p WHERE i.cart.user.userID=:u ORDER BY i.cartItemID",CartItem.class).setParameter("u",uid).getResultList();}finally{em.close();}}
}
