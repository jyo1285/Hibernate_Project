package MavenProjects.ECommerce.DAO;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import MavenProjects.ECommerce.model.Cart;
import MavenProjects.ECommerce.util.HibernateUtil;

public class CartDAO {

    public void addToCart(Cart c){
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();
        s.save(c);
        tx.commit();
        s.close();
    }

    public List<Cart> getCartByUser(int userId){
        Session s = HibernateUtil.getSessionFactory().openSession();

        List<Cart> list = s.createQuery(
            "from Cart where user.id = :uid", Cart.class)
            .setParameter("uid", userId)
            .list();

        s.close();
        return list;
    }

    public void clearCartByUser(int userId) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        s.createQuery("delete from Cart where user.id = :uid")
            .setParameter("uid", userId)
            .executeUpdate();

        tx.commit();
        s.close();
    }
}