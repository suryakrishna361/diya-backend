package com.diya.backend.service;

import com.diya.backend.entity.Product;
import com.diya.backend.entity.Wholesaler;
import com.diya.backend.repository.ProductRepository;
import com.diya.backend.repository.WholesalerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.diya.backend.dto.ProductRequest;

import java.util.UUID;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final WholesalerRepository wholesalerRepository;

    public List<Product> getProductsByWholesalerEmail(String email) {
        Wholesaler wholesaler = wholesalerRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Wholesaler not found for email: " + email));
        return productRepository.findByWholesaler(wholesaler);
    }

    // ✅ New method: Paginated + Searchable product listing
    public Page<Product> getPaginatedProductsByWholesaler(
            String email,
            int page,
            int size,
            String sortField,
            String sortDir,
            String search) {
        Wholesaler wholesaler = wholesalerRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Wholesaler not found for email: " + email));

        // Default sorting: ascending by name
        Sort sort = Sort.by(sortField);
        if ("desc".equalsIgnoreCase(sortDir)) {
            sort = sort.descending();
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        // If search term is empty/null, set to ""
        if (search == null) {
            search = "";
        }

        return productRepository.findByWholesalerAndNameContainingIgnoreCase(
                wholesaler,
                search,
                pageable);
    }

    public Product addProduct(String wholesalerEmail, ProductRequest req) {
        var wholesaler = wholesalerRepository.findByUserEmail(wholesalerEmail)
                .orElseThrow(() -> new RuntimeException("Wholesaler not found"));

        Product product = Product.builder()
                .wholesaler(wholesaler)
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .mrp(req.getMrp())
                .stock(req.getStock())
                .unit(req.getUnit())
                .imageUrl(req.getImageUrl())
                .isActive(true)
                .build();

        return productRepository.save(product);
    }
}
