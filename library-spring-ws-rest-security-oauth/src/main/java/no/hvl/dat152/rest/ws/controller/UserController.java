/**
 * 
 */
package no.hvl.dat152.rest.ws.controller;

import java.util.List;
import java.util.Set;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import no.hvl.dat152.rest.ws.exceptions.OrderNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UserNotFoundException;
import no.hvl.dat152.rest.ws.model.Order;
import no.hvl.dat152.rest.ws.model.User;
import no.hvl.dat152.rest.ws.service.UserService;

/**
 * @author tdoy
 */
@RestController
@RequestMapping("/elibrary/api/v1")
public class UserController {

	@Autowired
	private UserService userService;
	
	@PreAuthorize("hasAuthority('ADMIN')")
	@GetMapping("/users")
	public ResponseEntity<Object> getUsers(){
		
		List<User> users = userService.findAllUsers();
		
		if(users.isEmpty())
			
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		else
			return new ResponseEntity<>(users, HttpStatus.OK);
	}
	
	@PreAuthorize("hasAuthority('ADMIN') or #id == authentication.principal.id")
	@GetMapping(value = "/users/{id}")
	public ResponseEntity<Object> getUser(@PathVariable Long id) throws UserNotFoundException, OrderNotFoundException{
		
		User user = userService.findUser(id);
		
		return new ResponseEntity<>(user, HttpStatus.OK);	
		
	}
	
	@PostMapping("/users")
	public ResponseEntity<Object> createUser(@RequestBody User user) 
			throws UserNotFoundException, OrderNotFoundException{
	    User saved = userService.saveUser(user);

	    
	    Link self = linkTo(methodOn(UserController.class).getUser(saved.getUserid()))
	            .withSelfRel();
	    Link orders = linkTo(methodOn(UserController.class).getUserOrders(saved.getUserid()))
	            .withRel("orders");
	    saved.add(self, orders);

	    return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	@PreAuthorize("hasAuthority('ADMIN') or #id == authentication.principal.id")
	@PutMapping("/users/{id}")
	public ResponseEntity<Object> updateUser(@PathVariable Long id, @RequestBody User user)
	        throws UserNotFoundException, OrderNotFoundException {
	    User updated = userService.updateUser(user, id);
	    Link self = linkTo(methodOn(UserController.class).getUser(updated.getUserid())).withSelfRel();
	    Link orders = linkTo(methodOn(UserController.class).getUserOrders(updated.getUserid())).withRel("orders");
	    updated.add(self, orders);
	    return new ResponseEntity<>(updated, HttpStatus.OK);
	}
	
	@PreAuthorize("hasAuthority('ADMIN') or #id == authentication.principal.id")
	@DeleteMapping("/users/{id}")
	public ResponseEntity<Object> deleteUser(@PathVariable Long id) 
			throws UserNotFoundException {
	    userService.deleteUser(id);
	    return new ResponseEntity<>(HttpStatus.OK);
	}

	@PreAuthorize("hasAuthority('ADMIN') or #id == authentication.principal.id")
	@GetMapping("/users/{id}/orders")
	public ResponseEntity<Object> getUserOrders(@PathVariable Long id) 
			throws UserNotFoundException, OrderNotFoundException {
	    Set<Order> orders = userService.getUserOrders(id);
	    if (orders == null || orders.isEmpty()) {
	        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	    }
	    for (Order o : orders) {
	        Link self = linkTo(methodOn(UserController.class).getUserOrder(id, o.getId())).withSelfRel();
	        Link user = linkTo(methodOn(UserController.class).getUser(id)).withRel("user");
	        Link all = linkTo(methodOn(UserController.class).getUserOrders(id)).withRel("orders");
	        o.add(self, user, all);
	    }
	    return new ResponseEntity<>(orders, HttpStatus.OK);
	}
	
	@PreAuthorize("hasAuthority('ADMIN') or #id == authentication.principal.id")
	@GetMapping("/users/{uid}/orders/{oid}")
	public ResponseEntity<Object> getUserOrder(@PathVariable Long uid, @PathVariable Long oid)
	        throws UserNotFoundException, OrderNotFoundException {
	    Order order = userService.getUserOrder(uid, oid);
	    Link self = linkTo(methodOn(UserController.class).getUserOrder(uid, oid)).withSelfRel();
	    Link user = linkTo(methodOn(UserController.class).getUser(uid)).withRel("user");
	    Link all = linkTo(methodOn(UserController.class).getUserOrders(uid)).withRel("orders");
	    order.add(self, user, all);
	    return new ResponseEntity<>(order, HttpStatus.OK);
	}

	@PreAuthorize("hasAuthority('ADMIN') or #id == authentication.principal.id")
	@DeleteMapping("/users/{uid}/orders/{oid}")
	public ResponseEntity<Object> deleteUserOrder(@PathVariable Long uid, @PathVariable Long oid)
	        throws UserNotFoundException, OrderNotFoundException {
	    userService.deleteOrderForUser(uid, oid);
	    return new ResponseEntity<>(HttpStatus.OK);
	}
	
	@PreAuthorize("hasAuthority('ADMIN') or #id == authentication.principal.id")
	@PostMapping("/users/{id}/orders")
	public ResponseEntity<Object> createUserOrder(@PathVariable("id") Long uid, @RequestBody Order order)
	        throws UserNotFoundException, OrderNotFoundException {

	    // Save the order for the user
	    Order savedOrder = userService.createOrdersForUser(uid, order);

	    // Add HATEOAS links
	    Link self = linkTo(methodOn(UserController.class).getUserOrder(uid, savedOrder.getId())).withSelfRel();
	    Link user = linkTo(methodOn(UserController.class).getUser(uid)).withRel("user");
	    Link all = linkTo(methodOn(UserController.class).getUserOrders(uid)).withRel("orders");
	    savedOrder.add(self, user, all);

	    // Return the created order with 201 status
	    return new ResponseEntity<>(savedOrder, HttpStatus.CREATED);
	}

	
}
