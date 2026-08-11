package utils; import javax.persistence.*;
public final class JpaUtil{private static final EntityManagerFactory EMF=Persistence.createEntityManagerFactory("GamerGearStorePU"); private JpaUtil(){} public static EntityManager getEntityManager(){return EMF.createEntityManager();} public static void close(){if(EMF.isOpen())EMF.close();}}
