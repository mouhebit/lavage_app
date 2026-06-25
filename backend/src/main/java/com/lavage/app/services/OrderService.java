package com.lavage.app.services;

import com.lavage.app.models.Order;
import com.lavage.app.models.OrderLine;
import com.lavage.app.models.Product;
import com.lavage.app.models.User;
import com.lavage.app.models.CarWash;
import com.lavage.app.payload.request.OrderRequest;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.OrderRepository;
import com.lavage.app.repository.ProductRepository;
import com.lavage.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CarWashRepository carWashRepository;

    @Autowired
    LoyaltyService loyaltyService;

    @Transactional
    public Order createOrder(Long userId, OrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        CarWash carWash = carWashRepository.findById(request.getCarWashId())
                .orElseThrow(() -> new RuntimeException("Error: CarWash not found."));

        Order order = new Order(user, carWash, 0.0, "CONFIRMED", request.getDeliveryMode());
        if ("IN_VEHICLE".equals(request.getDeliveryMode())) {
            order.setWashSessionId(request.getWashSessionId());
        }

        double totalAmount = 0.0;

        for (OrderRequest.OrderLineRequest item : request.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Error: Product not found."));

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Error: Insufficient stock for product " + product.getName());
            }

            // Déstockage
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);

            OrderLine line = new OrderLine(order, product, item.getQuantity(), product.getPrice());
            order.getLines().add(line);
            totalAmount += (product.getPrice() * item.getQuantity());
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        // Attribution des points (règle: après achat)
        int earnedPoints = loyaltyService.calculatePoints(totalAmount);
        if (earnedPoints > 0) {
            loyaltyService.addPoints(user.getId(), earnedPoints, "Gain suite à commande Boutique", savedOrder.getId().toString());
        }

        return savedOrder;
    }
}
