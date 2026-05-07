package MavenProjects.ECommerce;

import java.util.List;
import java.util.Scanner;

import MavenProjects.ECommerce.DAO.CartDAO;
import MavenProjects.ECommerce.DAO.OrderDAO;
import MavenProjects.ECommerce.DAO.ProductDAO;
import MavenProjects.ECommerce.DAO.UserDAO;
import MavenProjects.ECommerce.model.Cart;   // ✅ IMPORTANT (missing)
import MavenProjects.ECommerce.model.Orders;
import MavenProjects.ECommerce.model.Product;
import MavenProjects.ECommerce.model.User;

public class App {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UserDAO userDAO = new UserDAO();
        ProductDAO productDAO = new ProductDAO();
        OrderDAO orderDAO = new OrderDAO();
       // CartDAO cartDAO = new CartDAO();

        int choice;

        do {
            System.out.println("\n**** E-Commerce System ****");
            System.out.println("1.Register \n2.Login \n3.Exit");
            choice = sc.nextInt();

            // ================= REGISTER =================
            if (choice == 1) {
                User user = new User();

                sc.nextLine(); // clear buffer

                System.out.print("Name: ");
                user.setName(sc.nextLine());

                System.out.print("Email: ");
                user.setEmail(sc.nextLine());

                System.out.print("Password: ");
                user.setPassword(sc.nextLine());

                System.out.print("Role (ADMIN/SELLER/CUSTOMER): ");
                user.setRole(sc.nextLine());

                userDAO.saveUser(user);
                System.out.println("Registered Successfully!");
            }

            // ================= LOGIN =================
            else if (choice == 2) {

                sc.nextLine(); // clear buffer

                System.out.print("Email: ");
                String email = sc.nextLine();

                System.out.print("Password: ");
                String pass = sc.nextLine();

                User loggedInUser = userDAO.login(email, pass);

                if (loggedInUser != null) {

                    // ================= ADMIN =================
                	if (loggedInUser.getRole().equalsIgnoreCase("ADMIN")) {
                	    System.out.println("Welcome Admin");

                	    int ch;
                	    do {
                	        System.out.println("\n===== ADMIN DASHBOARD =====");
                	        System.out.println("1. View Users");
                	        System.out.println("2. Delete User");
                	        System.out.println("3. View Products");
                	        System.out.println("4. Exit");

                	        ch = sc.nextInt();

                	        switch (ch) {

                	            case 1:
                	                List<User> users = userDAO.getAllUsers();
                	                users.forEach(u ->
                	                        System.out.println(u.getId() + " " + u.getName() + " " + u.getEmail() + " " + u.getRole()));
                	                break;

                	            case 2:
                	                System.out.print("Enter User ID to delete: ");
                	                int userId = sc.nextInt();

                	                if(productDAO.hasProducts(userId)){
                	                    System.out.println("Cannot delete user! This user has products.");
                	                }
                	                else {
                	                    long orderCount = userDAO.getOrderCountByUser(userId);

                	                    if(orderCount > 0){
                	                        System.out.println("Cannot delete user! This user has orders.");
                	                    }
                	                    else{
                	                        userDAO.deleteUser(userId);
                	                        System.out.println("User deleted successfully.");
                	                    }
                	                }
                	                break;
                	            case 3:
                	                List<Product> products = productDAO.getAllProducts();
                	                products.forEach(p ->
                	                        System.out.println(p.getId() + " " + p.getName() + " ₹" + p.getPrice()));
                	                break;

                	            case 4:
                	                System.out.println("Exiting Admin Panel...");
                	                break;
                	        }

                	    } while (ch != 4);
                	}
                    // ================= SELLER =================
                	else if (loggedInUser.getRole().equalsIgnoreCase("SELLER")) {
                	    System.out.println("Welcome Seller");

                	    int ch;
                	    do {
                	        System.out.println("\n1. Add Product");
                	        System.out.println("2. View My Products");
                	        System.out.println("3. Exit");

                	        ch = sc.nextInt();

                	        switch (ch) {

                	            case 1:
                	                sc.nextLine();

                	                Product p = new Product();

                	                System.out.print("Enter Product Name: ");
                	                p.setName(sc.nextLine());

                	                System.out.print("Enter Price: ");
                	                p.setPrice(sc.nextDouble());

                	                System.out.print("Enter Quantity: ");
                	                p.setQuantity(sc.nextInt());

                	                p.setSeller(loggedInUser);

                	                productDAO.addProduct(p);
                	                System.out.println("Product Added Successfully!");
                	                break;

                	            case 2:
                	                List<Product> myProducts = productDAO.getAllProducts(); // simple version
                	                myProducts.forEach(prod ->
                	                        System.out.println(prod.getId() + " " + prod.getName() + " ₹" + prod.getPrice()));
                	                break;

                	            case 3:
                	                System.out.println("Exiting Seller Panel...");
                	                break;
                	        }

                	    } while (ch != 3);
                	}

                    // ================= CUSTOMER =================
                    else {
                        System.out.println("Welcome Customer");

                        CartDAO cartDAO= new CartDAO();

                        int ch;
                        do {
                            System.out.println("\n1. View Products");
                            System.out.println("2. Add to Cart");
                         
                            System.out.println("3. Place Order");
                            System.out.println("4. Exit");

                            ch = sc.nextInt();

                            switch (ch) {

                                case 1:
                                    List<Product> list = productDAO.getAllProducts();

                                    System.out.println("\nAvailable Products:");
                                    System.out.println("----------------------");

                                    list.forEach(prod ->
                                        System.out.println(prod.getId() + " " + prod.getName() + " ₹" + prod.getPrice()));
                                    break;

                                case 2:
                                    System.out.print("Enter Product ID: ");
                                    int pid = sc.nextInt();

                                    System.out.print("Enter Quantity: ");
                                    int qty = sc.nextInt();

                                    Product product = new Product();
                                    product.setId(pid);

                                    Cart cart = new Cart();
                                    cart.setUser(loggedInUser);
                                    Product product1 = new Product();
                                    product1.setId(pid);   // set only ID

                                    cart.setProduct(product1);

                                    cart.setQuantity(qty);
                                    cartDAO.addToCart(cart);

                                    System.out.println("Added to Cart ");
                                    break;
                                  
                                case 3:
                                	List<Cart> cartItems = cartDAO.getCartByUser(loggedInUser.getId());

                                	double total = 0;

                                	for(Cart c : cartItems){

                                	    Product prod = c.getProduct();

                                	    int newQty = prod.getQuantity() - c.getQuantity();

                                	    prod.setQuantity(newQty);

                                	    productDAO.updateProduct(prod);  

                                	    total += prod.getPrice() * c.getQuantity();
                                	}

                                	Orders order = new Orders();
                                	order.setUser(loggedInUser);
                                	order.setTotal(total);
                                	order.setStatus("PLACED");

                                	orderDAO.placeOrder(order);

                                	// clear cart
                                	cartDAO.clearCartByUser(loggedInUser.getId());

                                	System.out.println("Order placed successfully! ₹" + total);

                                case 4:
                                    System.out.println("Exiting Customer Panel...");
                                    break;
                            }

                        } while (ch != 3);
                    }

                } else {
                    System.out.println("Invalid Login!");
                }
            }

        } while (choice != 3);

        System.out.println("\nThank you for using E-Commerce System ");
    }
}