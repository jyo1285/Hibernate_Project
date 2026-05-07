package MavenProjects.ECommerce.DAO;


import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;

import MavenProjects.ECommerce.model.Product;
import MavenProjects.ECommerce.util.HibernateUtil;

public class ProductDAO {

    public void addProduct(Product p){
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();
        s.save(p);
        tx.commit();
        s.close();
    }

    public List<Product> getAllProducts(){
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<Product> list = s.createQuery("from Product", Product.class).list();
        s.close();
        return list;
    }
    public void updateProduct(Product p){
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        s.update(p);

        tx.commit();
        s.close();
    }
    public boolean hasProducts(int sellerId){
        Session s = HibernateUtil.getSessionFactory().openSession();

        Long count = s.createQuery(
            "select count(p) from Product p where p.seller.id = :sid", Long.class)
            .setParameter("sid", sellerId)
            .uniqueResult();

        s.close();
        return count > 0;
    }
}
