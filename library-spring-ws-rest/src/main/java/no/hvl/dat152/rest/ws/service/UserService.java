/**
 * 
 */
package no.hvl.dat152.rest.ws.service;

import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import no.hvl.dat152.rest.ws.repository.OrderRepository;

import no.hvl.dat152.rest.ws.exceptions.OrderNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UserNotFoundException;
import no.hvl.dat152.rest.ws.model.Order;
import no.hvl.dat152.rest.ws.model.User;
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
	
	
	// TODO public User saveUser(User user)

	public User saveUser(User user) {
		return userRepository.save(user);
	}
	

	// TODO public void deleteUser(Long id) throws UserNotFoundException 
	public void deleteUser(Long id) throws UserNotFoundException {
		User user = userRepository.findById(id)
			.orElseThrow(() -> new UserNotFoundException("User with id: "+id+" not found"));
		userRepository.delete(user);
	}
	

	// TODO public User updateUser(User user, Long id)
	public User updateUser(User user, Long id) {
		User existing = userRepository.findById(id).orElse(null);
		if (existing == null) {
			// nothing to update, return null or could throw
			return null;
		}
		existing.setFirstname(user.getFirstname());
		existing.setLastname(user.getLastname());
		return userRepository.save(existing);
	}
	

	// TODO public Set<Order> getUserOrders(Long userid) 
	public List<Order> getUserOrders(Long userid) {
		// Use repository query to reliably load orders for a user (avoids lazy/detached issues)
		return orderRepository.findByUserId(userid);
	}
	

	// TODO public Order getUserOrder(Long userid, Long oid)
	public Order getUserOrder(Long userid, Long oid) {
		// Fetch order and verify it belongs to the given user
		Order o = orderRepository.findById(oid).orElse(null);
		if (o == null) return null;
		Long ownerId = orderRepository.findUserID(oid);
		if (ownerId == null || !ownerId.equals(userid)) return null;
		return o;
	}
	

	// TODO public void deleteOrderForUser(Long userid, Long oid)
	@Transactional
	public void deleteOrderForUser(Long userid, Long oid) {
		// Ensure order belongs to user before deleting
		Long ownerId = orderRepository.findUserID(oid);
		if (ownerId == null || !ownerId.equals(userid)) return;
		// remove association by deleting the order row (cascade will handle relationships)
		orderRepository.deleteById(oid);
	}
	

	// TODO public User createOrdersForUser(Long userid, Order order)
	@Transactional
	public User createOrdersForUser(Long userid, Order order) {
		User user = userRepository.findById(userid).orElse(null);
		if (user == null) return null;
		Order saved = orderRepository.save(order);
		user.addOrder(saved);
		user = userRepository.save(user);
		return user;
	}
	
	/*@Transactional
	public Order createOrdersForUser(Long userid, Order order) {
		User user = userRepository.findById(userid).orElse(null);
		if (user == null) return null;
		Order saved = orderRepository.save(order);
		user.addOrder(saved);
		user = userRepository.save(user);
		return saved;
	}*/
}
