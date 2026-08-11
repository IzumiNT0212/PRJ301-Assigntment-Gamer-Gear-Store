package repository;
import java.util.*; import javax.persistence.*; import utils.JpaUtil;
public class BaseRepository<T> {
 private final Class<T> type; public BaseRepository(Class<T> type){this.type=type;}
 public T find(Object id){EntityManager em=JpaUtil.getEntityManager(); try{return em.find(type,id);}finally{em.close();}}
 public List<T> findAll(){EntityManager em=JpaUtil.getEntityManager(); try{return em.createQuery("SELECT e FROM "+type.getSimpleName()+" e",type).getResultList();}finally{em.close();}}
 public T save(T e){EntityManager em=JpaUtil.getEntityManager(); try{em.getTransaction().begin(); T r=em.merge(e); em.getTransaction().commit(); return r;}catch(RuntimeException x){if(em.getTransaction().isActive())em.getTransaction().rollback(); throw x;}finally{em.close();}}
 public void create(T e){EntityManager em=JpaUtil.getEntityManager(); try{em.getTransaction().begin(); em.persist(e); em.getTransaction().commit();}catch(RuntimeException x){if(em.getTransaction().isActive())em.getTransaction().rollback(); throw x;}finally{em.close();}}
 public void delete(Object id){EntityManager em=JpaUtil.getEntityManager(); try{em.getTransaction().begin(); T e=em.find(type,id); if(e!=null)em.remove(e); em.getTransaction().commit();}catch(RuntimeException x){if(em.getTransaction().isActive())em.getTransaction().rollback(); throw x;}finally{em.close();}}
}
