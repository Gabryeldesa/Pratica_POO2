package org.model;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {
    private static final EntityManagerFactory FACTORY = Persistence.createEntityManagerFactory("jpa-crud-unit");

    public static EntityManager getEntityManager() {
        return FACTORY.createEntityManager();
    }
}