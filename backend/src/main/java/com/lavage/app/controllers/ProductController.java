package com.lavage.app.controllers;

import com.lavage.app.models.Product;
import com.lavage.app.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/shop")
public class ProductController {

    @Autowired
    ProductRepository productRepository;

    @GetMapping("/carwash/{carWashId}/products")
    public ResponseEntity<List<Product>> getProductsByCarWash(@PathVariable Long carWashId) {
        return ResponseEntity.ok(productRepository.findByCarWashId(carWashId));
    }

    @PostMapping("/products")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<Product> addProduct(@RequestBody Product product) {
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.ok(savedProduct);
    }
    @PutMapping("/products/{id}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setImageUrl(productDetails.getImageUrl());
        product.setStockQuantity(productDetails.getStockQuantity());
        
        return ResponseEntity.ok(productRepository.save(product));
    }

    @DeleteMapping("/products/{id}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
