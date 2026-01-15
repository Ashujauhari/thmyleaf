package com.example.demo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import com.example.demo.entity.Product;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.ProductService;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepo;

    @InjectMocks
    private ProductService productService;

    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        product1 = new Product();
        product1.setId(1L);
        product1.setPname("Chair");
        product1.setPrice(1000.0);

        product2 = new Product();
        product2.setId(2L);
        product2.setPname("Table");
        product2.setPrice(2000.0);
    }

    // ---------------- getProductsFromDatabase ----------------
    @Test
    void shouldReturnAllProducts() {
        when(productRepo.findAll()).thenReturn(List.of(product1, product2));

        List<Product> products = productService.getProductsFromDatabase();

        assertEquals(2, products.size());
        verify(productRepo, times(1)).findAll();
    }

    // ---------------- getProductsWithCategory ----------------
    @Test
    void shouldReturnProductsWithCategory() {
        when(productRepo.getProductsWithCategory()).thenReturn(List.of(product1));

        List<Product> products = productService.getProductsWithCategory();

        assertEquals(1, products.size());
        verify(productRepo, times(1)).getProductsWithCategory();
    }

    // ---------------- getProductById ----------------
    @Test
    void shouldReturnProductById() {
        when(productRepo.findById(1L)).thenReturn(Optional.of(product1));

        Optional<Product> product = productService.getProductById(1L);

        assertTrue(product.isPresent());
        assertEquals("Chair", product.get().getPname());
    }

    @Test
    void shouldReturnEmptyOptionalWhenProductNotFoundById() {
        when(productRepo.findById(99L)).thenReturn(Optional.empty());

        Optional<Product> product = productService.getProductById(99L);

        assertFalse(product.isPresent());
    }

    // ---------------- createProduct ----------------
    @Test
    void shouldCreateProduct() {
        when(productRepo.save(product1)).thenReturn(product1);

        Product savedProduct = productService.createProduct(product1);

        assertEquals("Chair", savedProduct.getPname());
        verify(productRepo, times(1)).save(product1);
    }

    // ---------------- updateProduct ----------------
    @Test
    void shouldUpdateProductSuccessfully() throws ResourceNotFoundException {
        Product changedProduct = new Product();
        changedProduct.setPname("Updated Chair");
        changedProduct.setPrice(1200.0);

        when(productRepo.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepo.save(any(Product.class))).thenReturn(product1);

        ResponseEntity<Product> response = productService.updateProduct(1L, changedProduct);

        assertEquals("Updated Chair", response.getBody().getPname());
        assertEquals(1200.0, response.getBody().getPrice());
        verify(productRepo).findById(1L);
        verify(productRepo).save(product1);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {
        when(productRepo.findById(99L)).thenReturn(Optional.empty());

        Product changedProduct = new Product();
        changedProduct.setPname("Nonexistent");
        changedProduct.setPrice(0.0);

        assertThrows(ResourceNotFoundException.class,
                () -> productService.updateProduct(99L, changedProduct));
        verify(productRepo).findById(99L);
        verify(productRepo, never()).save(any(Product.class));
    }

    // ---------------- deleteProduct ----------------
    @Test
    void shouldDeleteProductSuccessfully() throws ResourceNotFoundException {
        when(productRepo.findById(1L)).thenReturn(Optional.of(product1));

        Map<String, Boolean> result = productService.deleteProduct(1L);

        assertTrue(result.get("deleted"));
        verify(productRepo).delete(product1);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingProduct() {
        when(productRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.deleteProduct(99L));
        verify(productRepo, never()).delete(any(Product.class));
    }

    // ---------------- getProductByName ----------------
    @Test
    void shouldReturnProductByName() throws ResourceNotFoundException {
        when(productRepo.findByPname("Chair")).thenReturn(Optional.of(product1));

        Product p = productService.getProductByName("Chair");

        assertEquals("Chair", p.getPname());
        verify(productRepo).findByPname("Chair");
    }

    @Test
    void shouldThrowExceptionWhenProductNameNotFound() {
        when(productRepo.findByPname("Unknown")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.getProductByName("Unknown"));
    }

    // ---------------- getProductsByName ----------------
    @Test
    void shouldReturnProductsByName() throws ResourceNotFoundException {
        when(productRepo.findAllByPname("Chair")).thenReturn(List.of(product1));

        List<Product> products = productService.getProductsByName("Chair");

        assertEquals(1, products.size());
        verify(productRepo).findAllByPname("Chair");
    }

    @Test
    void shouldThrowExceptionWhenProductsByNameNotFound() {
        when(productRepo.findAllByPname("Unknown")).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.getProductsByName("Unknown"));
    }

    // ---------------- countProductsByName ----------------
    @Test
    void shouldReturnCountByProductName() {
        when(productRepo.countByPname("Chair")).thenReturn(3L);

        Long count = productService.countProductsByName("Chair");

        assertEquals(3L, count);
        verify(productRepo).countByPname("Chair");
    }
}
