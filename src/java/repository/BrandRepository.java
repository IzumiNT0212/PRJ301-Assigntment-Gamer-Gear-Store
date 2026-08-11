package repository;

import entity.Brand;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import utils.JpaUtil;

public class BrandRepository
        extends BaseRepository<Brand> {

    public BrandRepository() {
        super(Brand.class);
    }

    public List<Brand> findAllActive() {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT b "
                    + "FROM Brand b "
                    + "WHERE b.isActive = TRUE "
                    + "ORDER BY b.brandID",
                    Brand.class
            ).getResultList();
        } finally {
            entityManager.close();
        }
    }

    public Brand findByNameIgnoreCase(
            String brandName) {

        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            TypedQuery<Brand> query
                    = entityManager.createQuery(
                            "SELECT b "
                            + "FROM Brand b "
                            + "WHERE LOWER(b.brandName) "
                            + "= LOWER(:brandName)",
                            Brand.class
                    );

            query.setParameter(
                    "brandName",
                    brandName
            );
            query.setMaxResults(1);

            return query.getSingleResult();

        } catch (NoResultException exception) {
            return null;
        } finally {
            entityManager.close();
        }
    }
}
