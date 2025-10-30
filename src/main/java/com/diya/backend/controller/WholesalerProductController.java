package com.diya.backend.controller;

import com.diya.backend.entity.Product;
import com.diya.backend.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/wholesaler/products")
@RequiredArgsConstructor
public class WholesalerProductController {

    private final ProductService productService;

    // ✅ Existing endpoint (unchanged)
    @GetMapping("/all")
    public ResponseEntity<?> getAllProducts() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return ResponseEntity.ok(productService.getProductsByWholesalerEmail(email));
    }

    // ✅ New endpoint with pagination, sorting, and search
    @GetMapping
    public ResponseEntity<Page<Product>> getPaginatedProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String search) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Page<Product> paginatedProducts = productService.getPaginatedProductsByWholesaler(
                email, page, size, sortField, sortDir, search);

        return ResponseEntity.ok(paginatedProducts);
    }

    @PostMapping
    public ResponseEntity<Product> addProduct(@RequestBody com.diya.backend.dto.ProductRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Product created = productService.addProduct(email, req);
        return ResponseEntity.ok(created);
    }
}
