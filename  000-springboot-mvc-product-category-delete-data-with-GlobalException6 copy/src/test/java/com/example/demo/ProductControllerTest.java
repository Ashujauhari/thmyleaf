package com.example.demo;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.controller.ProductController;
import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.service.CategoryService;
import com.example.demo.service.ProductService;

@WebMvcTest(ProductController.class)
class ProductControllerTest {
//@MockBean is typically used when you run Spring Boot context tests:
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private CategoryService categoryService; // Mock CategoryService

    // ---------------- ADD PRODUCT PAGE ----------------
    @Test
    void shouldLoadAddProductPage() throws Exception {
        Category category = new Category();
        category.setId(1L);
        category.setCname("Electronics");

        Mockito.when(categoryService.getAllCategories())
                .thenReturn(List.of(category));

        mockMvc.perform(get("/api/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("product/add-product"))
                .andExpect(model().attributeExists("product"))
                .andExpect(model().attributeExists("categories"));
    }

    // ---------------- VALIDATION FAILURE ----------------
    @Test
    void shouldFailValidationWhenFieldsAreEmpty() throws Exception {
        mockMvc.perform(post("/api/add")
                .param("pname", "")
                .param("price", "")
                .param("categoryId", "1"))
            .andExpect(status().isOk())
            .andExpect(model().hasErrors())
            .andExpect(model().attributeHasFieldErrors("product", "pname", "price"))
            .andExpect(view().name("product/add-product"));
    }

    // ---------------- ADD PRODUCT SUCCESS ----------------
    @Test
    void shouldCreateProductSuccessfully() throws Exception {
        Category category = new Category();
        category.setId(1L);

        Mockito.when(categoryService.getCategoryById(1L))
                .thenReturn(Optional.of(category));

        mockMvc.perform(post("/api/add")
                .param("pname", "Laptop")
                .param("price", "45000")
                .param("categoryId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/api/list"));
    }

    // ---------------- LIST PRODUCTS ----------------
    @Test
    void shouldListProducts() throws Exception {
        Category category = new Category();
        category.setId(1L);
        category.setCname("Furniture");

        Product p1 = new Product();
        p1.setId(1L);
        p1.setPname("Chair");
        p1.setPrice(1000.0);
        p1.setCategory(category);

        Product p2 = new Product();
        p2.setId(2L);
        p2.setPname("Table");
        p2.setPrice(2000.0);
        p2.setCategory(category);

        Mockito.when(productService.getProductsWithCategory())
                .thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/api/list"))
            .andExpect(status().isOk())
            .andExpect(view().name("product/list-product"))
            .andExpect(model().attributeExists("products"));
    }

    // ---------------- EDIT PRODUCT ----------------
    @Test
    void shouldLoadEditProductPage() throws Exception {
        Category category = new Category();
        category.setId(1L);
        category.setCname("Electronics");

        Product product = new Product();
        product.setId(1L);
        product.setPname("Laptop");
        product.setPrice(50000.0);
        product.setCategory(category);

        Mockito.when(productService.getProductById(1L))
                .thenReturn(Optional.of(product));

        Mockito.when(categoryService.getAllCategories())
                .thenReturn(List.of(category));

        mockMvc.perform(get("/api/edit/1"))
            .andExpect(status().isOk())
            .andExpect(view().name("product/edit-product"))
            .andExpect(model().attributeExists("product"))
            .andExpect(model().attributeExists("categories"));
    }

    // ---------------- UPDATE PRODUCT ----------------
    @Test
    void shouldUpdateProduct() throws Exception {
        Category category = new Category();
        category.setId(1L);

        Mockito.when(categoryService.getCategoryById(1L))
                .thenReturn(Optional.of(category));

        mockMvc.perform(post("/api/update/1")
                .param("pname", "Updated Laptop")
                .param("price", "55000")
                .param("categoryId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/api/list"));
    }

    // ---------------- DELETE PRODUCT ----------------
    @Test
    void shouldDeleteProduct() throws Exception {
        mockMvc.perform(get("/api/delete/1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/api/list"));
    }

}