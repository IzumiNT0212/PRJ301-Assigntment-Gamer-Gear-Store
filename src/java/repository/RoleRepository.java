package repository;

import entity.Role;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import utils.JpaUtil;

public class RoleRepository extends BaseRepository<Role> {

    public RoleRepository() {
        super(Role.class);
    }

    public List<Role> findAllActive() {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT r "
                    + "FROM Role r "
                    + "WHERE r.isActive = TRUE "
                    + "ORDER BY r.roleID",
                    Role.class
            ).getResultList();
        } finally {
            entityManager.close();
        }
    }

    public Role findByNameIgnoreCase(String roleName) {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            TypedQuery<Role> query = entityManager.createQuery(
                    "SELECT r "
                    + "FROM Role r "
                    + "WHERE LOWER(r.roleName) = LOWER(:roleName)",
                    Role.class
            );

            query.setParameter("roleName", roleName);
            query.setMaxResults(1);

            return query.getSingleResult();

        } catch (NoResultException exception) {
            return null;
        } finally {
            entityManager.close();
        }
    }

    public long countUsersByRole(Integer roleID) {
        EntityManager entityManager = JpaUtil.getEntityManager();

        try {
            Long count = entityManager.createQuery(
                    "SELECT COUNT(u) "
                    + "FROM User u "
                    + "WHERE u.role.roleID = :roleID",
                    Long.class
            ).setParameter("roleID", roleID)
                    .getSingleResult();

            return count == null ? 0L : count;
        } finally {
            entityManager.close();
        }
    }
}
