package com.example.service;

import com.example.model.Category;
import com.example.model.Product;
import com.example.service.ImporterService.ImportedProduct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.util.List;

public class ProductService {

    private final EntityManagerFactory emf;

    public ProductService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void insertAll(List<ImportedProduct> imported) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            int i = 0;
            for (ImportedProduct ip : imported) {
                Product p = ip.product();
                String categoryName = ip.categoryName();

                Category cat = findOrCreateCategory(em, categoryName);
                p.setCategory(cat);

                em.persist(p);

                // batching “manual” (útil si el CSV es grande)
                i++;
                if (i % 50 == 0) {
                    em.flush();
                    em.clear();
                }
            }

            em.getTransaction().commit();
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally {
            em.close();
        }
    }

    public List<Product> findLowStock(Integer min) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Product> q = em.createQuery(
                    "select p from Product p where p.stock < :min order by p.stock asc",
                    Product.class
            );
            q.setParameter("min", min);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Product> priceIn(Double min, Double max) {
        // por compatibilidad con el enunciado (Double), convertimos a BigDecimal:
        BigDecimal bMin = BigDecimal.valueOf(min);
        BigDecimal bMax = BigDecimal.valueOf(max);

        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Product> q = em.createQuery(
                    "select p from Product p where p.price between :min and :max order by p.price asc",
                    Product.class
            );
            q.setParameter("min", bMin);
            q.setParameter("max", bMax);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    private Category findOrCreateCategory(EntityManager em, String categoryName) {
        try {
            return em.createQuery(
                            "select c from Category c where c.name = :name",
                            Category.class
                    )
                    .setParameter("name", categoryName)
                    .getSingleResult();
        } catch (NoResultException ignored) {
            Category c = new Category(categoryName);
            em.persist(c);
            return c;
        }
    }
}