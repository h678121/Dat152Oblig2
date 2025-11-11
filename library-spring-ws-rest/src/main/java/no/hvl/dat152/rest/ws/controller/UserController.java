package no.hvl.dat152.rest.ws.controller;

import java.util.List;
import java.util.Set;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import no.hvl.dat152.rest.ws.exceptions.OrderNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UserNotFoundException;
import no.hvl.dat152.rest.ws.model.Order;
import no.hvl.dat152.rest.ws.model.User;
import no.hvl.dat152.rest.ws.service.UserService;

@RestController
@RequestMapping("/elibrary/api/v1")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsers() {
        List<User> users = userService.findAllUsers();
        return ResponseEntity.ok(users == null ? List.of() : users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) throws UserNotFoundException {
        User user = userService.findUser(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User saved = userService.saveUser(user);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@RequestBody User user, @PathVariable Long id) {
        User updated = userService.updateUser(user, id);
        if (updated == null) {
            // Explicit typed body to satisfy ResponseEntity<User>
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body((User) null);
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok().build();
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/users/{id}/orders")
    public ResponseEntity<List<Order>> getUserOrders(@PathVariable Long id) throws UserNotFoundException {
        // This will throw UserNotFoundException if user not found
        userService.findUser(id);
        List<Order> orders = userService.getUserOrders(id);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/users/{uid}/orders/{oid}")
    public ResponseEntity<Order> getUserOrder(@PathVariable Long uid, @PathVariable Long oid)
            throws UserNotFoundException, OrderNotFoundException {
        // This will throw UserNotFoundException if user not found
        userService.findUser(uid);
        Order order = userService.getUserOrder(uid, oid);
        if (order == null) {
            throw new OrderNotFoundException("Order with id = " + oid + " not found for user " + uid);
        }
        return ResponseEntity.ok(order);
    }

    @DeleteMapping("/users/{uid}/orders/{oid}")
    public ResponseEntity<Void> deleteUserOrder(@PathVariable Long uid, @PathVariable Long oid) {
        userService.deleteOrderForUser(uid, oid);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/users/{id}/orders")
    public ResponseEntity<Order> createUserOrder(@PathVariable Long id, @RequestBody Order order)
            throws UserNotFoundException {
        User user = userService.createOrdersForUser(id, order);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        // Find the newly created order in the user's orders
        Order createdOrder = user.getOrders().stream()
            .filter(o -> o.getIsbn().equals(order.getIsbn()))
            .findFirst()
            .orElse(null);

        if (createdOrder != null && createdOrder.getId() != null) {
            Link self = linkTo(methodOn(OrderController.class).getBorrowOrder(createdOrder.getId())).withSelfRel();
            createdOrder.add(self);
        }

        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }
}
