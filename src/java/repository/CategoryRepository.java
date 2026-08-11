package repository;

import entity.Category;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import utils.JpaUtil;

public class CategoryRepository
        extends BaseRepository<Category> {

    public CategoryRepository() {
        super(Category.class);
    }

    public List<Category> findAllActive() {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT c "
                    + "FROM Category c "
                    + "WHERE c.isActive = TRUE "
                    + "ORDER BY c.categoryID",
                    Category.class
            ).getResultList();
        } finally {
            entityManager.close();
        }
    }

    public Category findByNameIgnoreCase(
            String categoryName) {

        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            TypedQuery<Category> query
                    = entityManager.createQuery(
                            "SELECT c "
                            + "FROM Category c "
                            + "WHERE LOWER(c.categoryName) "
                            + "= LOWER(:categoryName)",
                            Category.class
                    );

            query.setParameter(
                    "categoryName",
                    categoryName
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
