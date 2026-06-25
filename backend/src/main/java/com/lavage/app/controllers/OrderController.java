package com.lavage.app.controllers;

import com.lavage.app.models.Order;
import com.lavage.app.payload.request.OrderRequest;
import com.lavage.app.repository.OrderRepository;
import com.lavage.app.services.OrderService;
import com.lavage.app.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    OrderService orderService;

    @Autowired
    OrderRepository orderRepository;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Order> createOrder(Authentication authentication, @RequestBody OrderRequest request) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Order order = orderService.createOrder(userDetails.getId(), request);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Order>> getMyOrders(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(orderRepository.findByUserIdOrderByCreatedAtDesc(userDetails.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Order> cancelOrder(Authentication authentication, @PathVariable Long id) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null || !order.getUser().getId().equals(userDetails.getId())) {
            return ResponseEntity.badRequest().build();
        }
        if ("PENDING".equals(order.getStatus()) || "CONFIRMED".equals(order.getStatus())) {
            order.setStatus("CANCELLED");
            return ResponseEntity.ok(orderRepository.save(order));
        }
        return ResponseEntity.badRequest().build();
    }
}
