package repository;

import entity.ProductImage;
import java.util.List;
import javax.persistence.EntityManager;
import utils.JpaUtil;

public class ProductImageRepository extends BaseRepository<ProductImage> {

    public ProductImageRepository() {
        super(ProductImage.class);
    }

    public List<ProductImage> findByProduct(int productID) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT i FROM ProductImage i "
                    + "WHERE i.product.productID = :productID "
                    + "ORDER BY i.sortOrder, i.imageID",
                    ProductImage.class
            )
                    .setParameter("productID", productID)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public void clearMainImage(int productID, Integer exceptImageID) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            String jpql = "UPDATE ProductImage i "
                    + "SET i.isMain = FALSE "
                    + "WHERE i.product.productID = :productID";

            if (exceptImageID != null) {
                jpql += " AND i.imageID <> :imageID";
            }

            javax.persistence.Query query = em.createQuery(jpql)
                    .setParameter("productID", productID);

            if (exceptImageID != null) {
                query.setParameter("imageID", exceptImageID);
            }

            query.executeUpdate();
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
