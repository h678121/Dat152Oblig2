/**
 * 
 */
package no.hvl.dat152.rest.ws.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import no.hvl.dat152.rest.ws.exceptions.OrderNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UserNotFoundException;
import no.hvl.dat152.rest.ws.model.Order;
import no.hvl.dat152.rest.ws.service.OrderService;

/**
 * @author tdoy
 */
@RestController
@RequestMapping("/elibrary/api/v1")
@PreAuthorize("hasAuthority('ADMIN')")
public class OrderController {

	@Autowired
	private OrderService orderService;
	
	@GetMapping("/orders")
	public ResponseEntity<Object> getAllBorrowOrders(
	        @RequestParam(required = false) String expiry,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "5") int size) {

	    Pageable pageable = PageRequest.of(page, size);
	    List<Order> orders;

	    if (expiry != null) {
	        LocalDate exp = LocalDate.parse(expiry);
	        orders = orderService.findByExpiryDate(exp, pageable);
	    } else {
	        orders = orderService.findAllOrders();
	    }

	    if (orders.isEmpty()) {
	        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	    }

	    for (Order o : orders) {
	        Link self = linkTo(OrderController.class)
	                .slash("orders").slash(o.getId()).withSelfRel();
	        o.add(self);
	    }

	    return new ResponseEntity<>(orders, HttpStatus.OK);
	}
	
	@GetMapping("/orders/{id}")
	public ResponseEntity<Object> getBorrowOrder(@PathVariable Long id)
	        throws OrderNotFoundException {

	    Order order = orderService.findOrder(id);

	    Link self = linkTo(OrderController.class)
	            .slash("orders").slash(id).withSelfRel();
	    Link all = linkTo(OrderController.class)
	            .slash("orders").withRel("allOrders");
	    order.add(self, all);

	    return new ResponseEntity<>(order, HttpStatus.OK);
	}
	
	@PutMapping("/orders/{id}")
	public ResponseEntity<Object> updateOrder(@PathVariable Long id,
	                                          @RequestBody Order order)
	        throws OrderNotFoundException {

	    Order updated = orderService.updateOrder(order, id);

	    Link self = linkTo(OrderController.class)
	            .slash("orders").slash(id).withSelfRel();
	    Link all = linkTo(OrderController.class)
	            .slash("orders").withRel("allOrders");
	    updated.add(self, all);

	    return new ResponseEntity<>(updated, HttpStatus.OK);
	}
	
	@DeleteMapping("/orders/{id}")
	public ResponseEntity<Object> deleteBookOrder(@PathVariable Long id)
	        throws OrderNotFoundException {
	    orderService.deleteOrder(id);
	    return new ResponseEntity<>(HttpStatus.OK);
	}
	
}
