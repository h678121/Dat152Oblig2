/**
 * 
 */
package no.hvl.dat152.rest.ws.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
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
import no.hvl.dat152.rest.ws.security.UserDetailsImpl;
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
	public ResponseEntity<List<User>> getUsers() {
		List<User> users = userService.findAllUsers();
		return ResponseEntity.ok(users == null ? List.of() : users);
	}

	@PreAuthorize("hasAnyAuthority('ADMIN','USER')")
	@GetMapping("/users/{id}")
	public ResponseEntity<User> getUser(@PathVariable Long id) throws UserNotFoundException {
		User user = userService.findUser(id);
		if (!hasAccessToUser(user)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}
		return ResponseEntity.ok(user);
	}

	@PreAuthorize("hasAuthority('ADMIN')")
	@PostMapping("/users")
	public ResponseEntity<User> createUser(@RequestBody User user) {
		User saved = userService.saveUser(user);
		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyAuthority('ADMIN','USER')")
	@PutMapping("/users/{id}")
	public ResponseEntity<User> updateUser(@RequestBody User user, @PathVariable Long id) throws UserNotFoundException {
		User existing = userService.findUser(id);
		if (!hasAccessToUser(existing)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}
		User updated = userService.updateUser(user, id);
		if (updated == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
		return ResponseEntity.ok(updated);
	}

	@PreAuthorize("hasAuthority('ADMIN')")
	@DeleteMapping("/users/{id}")
	public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
		try {
			userService.deleteUser(id);
			return ResponseEntity.ok().build();
		} catch (UserNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
	}

	@PreAuthorize("hasAnyAuthority('ADMIN','USER')")
	@GetMapping("/users/{id}/orders")
	public ResponseEntity<List<Order>> getUserOrders(@PathVariable Long id) throws UserNotFoundException {
		User user = userService.findUser(id);
		if (!hasAccessToUser(user)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}
		Set<Order> orders = userService.getUserOrders(id);
		if (orders == null) {
			return ResponseEntity.ok(new ArrayList<>());
		}
		return ResponseEntity.ok(new ArrayList<>(orders));
	}

	@PreAuthorize("hasAnyAuthority('ADMIN','USER')")
	@GetMapping("/users/{uid}/orders/{oid}")
	public ResponseEntity<Order> getUserOrder(@PathVariable Long uid, @PathVariable Long oid)
			throws UserNotFoundException, OrderNotFoundException {
		User user = userService.findUser(uid);
		if (!hasAccessToUser(user)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}
		Order order = userService.getUserOrder(uid, oid);
		if (order == null) {
			throw new OrderNotFoundException("Order with id = " + oid + " not found for user " + uid);
		}
		return ResponseEntity.ok(order);
	}

	@PreAuthorize("hasAnyAuthority('ADMIN','USER')")
	@DeleteMapping("/users/{uid}/orders/{oid}")
	public ResponseEntity<Void> deleteUserOrder(@PathVariable Long uid, @PathVariable Long oid)
			throws UserNotFoundException, OrderNotFoundException {
		User user = userService.findUser(uid);
		if (!hasAccessToUser(user)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}
		userService.deleteOrderForUser(uid, oid);
		return ResponseEntity.ok().build();
	}

	@PreAuthorize("hasAnyAuthority('ADMIN','USER')")
	@PostMapping("/users/{id}/orders")
	public ResponseEntity<Object> createUserOrder(@PathVariable("id") Long uid, @RequestBody Order order)
	        throws UserNotFoundException, OrderNotFoundException {

	    Order savedOrder = userService.createOrdersForUser(uid, order);

	    Link self = linkTo(methodOn(UserController.class).getUserOrder(uid, savedOrder.getId())).withSelfRel();
	    Link user = linkTo(methodOn(UserController.class).getUser(uid)).withRel("user");
	    Link all = linkTo(methodOn(UserController.class).getUserOrders(uid)).withRel("orders");
	    savedOrder.add(self, user, all);

	    return new ResponseEntity<>(savedOrder, HttpStatus.CREATED);
	}

	private boolean hasAccessToUser(User targetUser) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null) {
			return false;
		}
		if (hasAuthority(authentication, "ADMIN")) {
			return true;
		}
		return isOwner(authentication, targetUser);
	}

	private boolean hasAuthority(Authentication authentication, String authority) {
		return authentication.getAuthorities().stream()
				.anyMatch(granted -> authority.equals(granted.getAuthority()));
	}

	private boolean isOwner(Authentication authentication, User targetUser) {
		if (targetUser == null) {
			return false;
		}
		
		UserDetailsImpl details = extractUserDetails(authentication);
		if (details != null && details.getUserid() != null) {
			return details.getUserid().equals(targetUser.getUserid());
		}
		
		String email = null;
		if (authentication instanceof JwtAuthenticationToken jwtAuth) {
			email = jwtAuth.getToken().getClaimAsString("email");
		}
		if (email == null && details != null) {
			email = details.getEmail();
		}
		
		return email != null && email.equalsIgnoreCase(targetUser.getEmail());
	}

	private UserDetailsImpl extractUserDetails(Authentication authentication) {
		Object details = authentication.getDetails();
		if (details instanceof UserDetailsImpl userDetails) {
			return userDetails;
		}
		return null;
	}
	
	// For later
	/*@PreAuthorize("hasAnyAuthority('ADMIN','USER')")
	@PostMapping("/users/{id}/orders")
	public ResponseEntity<Object> createUserOrder(@PathVariable("id") Long uid, @RequestBody Order order)
	        throws UserNotFoundException, OrderNotFoundException {

	    Order savedOrder = userService.createOrdersForUser(uid, order);

	    Link self = linkTo(methodOn(UserController.class).getUserOrder(uid, savedOrder.getId())).withSelfRel();
	    Link user = linkTo(methodOn(UserController.class).getUser(uid)).withRel("user");
	    Link all = linkTo(methodOn(UserController.class).getUserOrders(uid)).withRel("orders");
	    savedOrder.add(self, user, all);

	    return new ResponseEntity<>(savedOrder, HttpStatus.CREATED);
	}*/
}
