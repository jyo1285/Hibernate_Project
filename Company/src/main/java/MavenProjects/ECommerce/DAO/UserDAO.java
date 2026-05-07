package MavenProjects.ECommerce.DAO;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import MavenProjects.ECommerce.model.User;
import MavenProjects.ECommerce.util.HibernateUtil;

//first level cache that means  hibernet managages its session by its own.
//second level cache--in cfg enable-cache=true put this then it work.3 object
//transient,persistent,detached-->t-->p-->d-->when we are getting it return back..
//proxyobject

public class UserDAO {

    public void saveUser(User user){
        Session session = HibernateUtil.getSessionFactory().openSession();//transient-object creation.
        Transaction tx = session.beginTransaction();
        session.save(user);//persistent
        tx.commit();
        session.close();//dettached
    }

    public User login(String email, String password){
        Session session = HibernateUtil.getSessionFactory().openSession();
        User user = session.createQuery(
            "from User where email=:email and password=:pass", User.class)
            .setParameter("email", email)
            .setParameter("pass", password)
            .uniqueResult();
        session.close();
        return user;
    }
    public List<User> getAllUsers(){
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<User> list = s.createQuery("from User", User.class).list();
        s.close();
        return list;
    }
    public long getOrderCountByUser(int userId) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        
        long count = (long) s.createQuery(
            "select count(o.id) from Orders o where o.user.id = :uid")
            .setParameter("uid", userId)
            .uniqueResult();

        s.close();
        return count;
    }
    public void deleteUser(int id){

        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();

        try {
            User u = s.get(User.class, id);

            if(u == null){
                System.out.println("User not found!");
                return;
            }

            s.delete(u);
            tx.commit();

        } catch (Exception e) {
            tx.rollback();
            System.out.println("Error: " + e.getMessage());
        } finally {
            s.close();
        }
    }
}