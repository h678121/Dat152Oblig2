/**
 * 
 */
package no.hvl.dat152.rest.ws.service;

import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import no.hvl.dat152.rest.ws.exceptions.OrderNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UserNotFoundException;
import no.hvl.dat152.rest.ws.model.Order;
import no.hvl.dat152.rest.ws.model.User;
import no.hvl.dat152.rest.ws.repository.OrderRepository;
import no.hvl.dat152.rest.ws.repository.UserRepository;

/**
 * @author tdoy
 */
@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private OrderRepository orderRepository;

	
	public List<User> findAllUsers(){
		
		List<User> allUsers = (List<User>) userRepository.findAll();
		
		return allUsers;
	}
	
	public User findUser(Long userid) throws UserNotFoundException {
		
		User user = userRepository.findById(userid)
				.orElseThrow(()-> new UserNotFoundException("User with id: "+userid+" not found"));
		
		return user;
	}
	
	
	public User saveUser(User user) {
	    return userRepository.save(user);
	}
	
	public void deleteUser(Long id) throws UserNotFoundException {
    User u = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException("User with id: " + id + " not found"));
    userRepository.delete(u);
}
	
	public User updateUser(User user, Long id) throws UserNotFoundException {
	    
	    findUser(id);
	    
	    user.setUserid(id);
	    return userRepository.save(user);
	}
	
	public Set<Order> getUserOrders(Long userid) throws UserNotFoundException {
	    User u = findUser(userid);
	    return u.getOrders();
	} 
	
	public Order getUserOrder(Long userid, Long oid)
            throws UserNotFoundException, OrderNotFoundException {
        User u = findUser(userid);
        for (Order o : u.getOrders()) {
            if (o.getId().equals(oid)) {
                return o;
            }
        }
        throw new OrderNotFoundException("Order with id: " + oid + " for user " + userid + " not found");
    }
	
	
	public void deleteOrderForUser(Long userid, Long oid)
            throws UserNotFoundException, OrderNotFoundException {
        User u = findUser(userid);
        Set<Order> orders = u.getOrders();

        boolean removed = false;
        for (Iterator<Order> it = orders.iterator(); it.hasNext();) {
            Order o = it.next();
            if (o.getId().equals(oid)) {
                it.remove();
                removed = true;
                break;
            }
        }

        if (!removed) {
            throw new OrderNotFoundException("Order with id: " + oid + " for user " + userid + " not found");
        }

        userRepository.save(u);
    }
	
	
	public Order createOrdersForUser(Long userId, Order order) throws UserNotFoundException {
	    User user = findUser(userId);
	    order.setId(user.getUserid());; // ensure bidirectional relationship if applicable

	    // persist the order (best practice: use orderRepository, not userRepository)
	    Order savedOrder = orderRepository.save(order);

	    return savedOrder;
	}
}
