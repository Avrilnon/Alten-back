package com.alten.back.service;

import com.alten.back.dto.ProductRequest;
import com.alten.back.model.InventoryStatus;
import com.alten.back.model.Product;
import com.alten.back.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void getAllProducts_returnsList() {
        when(productRepository.findAll()).thenReturn(List.of(new Product()));

        var list = productService.getAllProducts();

        assertNotNull(list);
        assertEquals(1, list.size());
        verify(productRepository).findAll();
    }

    @Test
    void getProductById_found_returnsProduct() {
        Product p = new Product();
        p.setId(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        Optional<Product> res = productService.getProductById(1L);

        assertTrue(res.isPresent());
        assertEquals(1L, res.get().getId());
    }

    @Test
    void createProduct_nonAdmin_throws() {
        ProductRequest req = new ProductRequest();
        req.setCode("C1");
        req.setName("N");
        req.setPrice(10.0);
        req.setQuantity(5);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> productService.createProduct(req, "notadmin@example.com"));
        assertTrue(ex.getMessage().toLowerCase().contains("only admin"));
    }

    @Test
    void createProduct_admin_saves() {
        ProductRequest req = new ProductRequest();
        req.setCode("C2");
        req.setName("N2");
        req.setPrice(1.0);
        req.setQuantity(0);

        when(productRepository.existsByCode("C2")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product saved = productService.createProduct(req, "admin@admin.com");

        assertNotNull(saved);
        assertEquals(InventoryStatus.OUTOFSTOCK, saved.getInventoryStatus());
        verify(productRepository).save(any(Product.class));
    }
}
