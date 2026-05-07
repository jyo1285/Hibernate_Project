package MavenProjects.ECommerce.DAO;

import org.hibernate.Session;
import org.hibernate.Transaction;

import MavenProjects.ECommerce.model.Orders;
import MavenProjects.ECommerce.util.HibernateUtil;

public class OrderDAO {

    public void placeOrder(Orders order){
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        s.save(order);

        tx.commit();
        s.close();
    }
}
