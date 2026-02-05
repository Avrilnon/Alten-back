package com.alten.back.service;

import com.alten.back.dto.ProductRequest;
import com.alten.back.model.InventoryStatus;
import com.alten.back.model.Product;
import com.alten.back.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product createProduct(ProductRequest request, String currentUserEmail) {
        checkAdminAccess(currentUserEmail);

        if (productRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Product code already exists");
        }

        Product product = new Product();
        mapRequestToProduct(request, product);

        return productRepository.save(product);
    }

    public Product updateProduct(Long id, ProductRequest request, String currentUserEmail) {
        checkAdminAccess(currentUserEmail);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        mapRequestToProduct(request, product);

        return productRepository.save(product);
    }

    public void deleteProduct(Long id, String currentUserEmail) {
        checkAdminAccess(currentUserEmail);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        productRepository.delete(product);
    }

    private void mapRequestToProduct(ProductRequest request, Product product) {
        product.setCode(request.getCode());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setImage(request.getImage());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setInternalReference(request.getInternalReference());
        product.setShellId(request.getShellId());
        product.setInventoryStatus(request.getInventoryStatus());
        product.setRating(request.getRating());

        // Auto-calculate inventory status based on quantity
        if (request.getInventoryStatus() == null) {
            if (product.getQuantity() == 0) {
                product.setInventoryStatus(InventoryStatus.OUTOFSTOCK);
            } else if (product.getQuantity() < 10) {
                product.setInventoryStatus(InventoryStatus.LOWSTOCK);
            } else {
                product.setInventoryStatus(InventoryStatus.INSTOCK);
            }
        }
    }

    private void checkAdminAccess(String currentUserEmail) {
        if (!"admin@admin.com".equals(currentUserEmail)) {
            throw new RuntimeException("Only admin can perform this action");
        }
    }
}