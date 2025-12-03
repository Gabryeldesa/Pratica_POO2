package org.DAO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.model.JPAUtil;
import org.model.Produto;

import java.util.List;

public class DAO {

    public void salvar(Produto p) {
        EntityManager em = JPAUtil.getEntityManager();
        em.getTransaction().begin();
        em.persist(p);
        em.getTransaction().commit();
        em.close();
    }

    public void atualizar(Produto p) {
        EntityManager em = JPAUtil.getEntityManager();
        em.getTransaction().begin();
        em.merge(p);
        em.getTransaction().commit();
        em.close();
    }

    public void excluir(Produto p) {
        EntityManager em = JPAUtil.getEntityManager();
        em.getTransaction().begin();
        Produto encontrado = em.find(Produto.class, p.getId());
        if (encontrado != null) em.remove(encontrado);
        em.getTransaction().commit();
        em.close();
    }

    public List<Produto> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        TypedQuery<Produto> q = em.createQuery("FROM Produto", Produto.class);
        List<Produto> lista = q.getResultList();
        em.close();
        return lista;
    }
}
