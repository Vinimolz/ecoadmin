package com.vinicius.ecoadmin.controller;

import com.vinicius.ecoadmin.dto.CreateProductDTO;
import com.vinicius.ecoadmin.dto.ProductDTO;
import com.vinicius.ecoadmin.service.ProductService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc; // Our fake "Postman" to send HTTP requests

    @Autowired
    private ObjectMapper objectMapper; // Converts Java objects to JSON strings

    @MockitoBean // Spring's version of @Mock. It replaces the real service in the Application
    private ProductService productService;

    @Test
    void getProductById_ShouldReturn200_AndProductJSON() throws Exception {
        // --- ARRANGE ---
        Long productId = 1L;
        ProductDTO mockDto = new ProductDTO(productId, "Macbook", BigDecimal.valueOf(2000), 10);

        // Mock the service so we don't hit a real database
        when(productService.getProductById(productId)).thenReturn(mockDto);
        // --- ACT & ASSERT ---
        // We use MockMvc to literally send a fake HTTP GET request!
        mockMvc.perform(get("/products/{id}", productId))
                .andExpect(status().isOk()) // Asserts HTTP 200
                .andExpect(content().contentType(MediaType.APPLICATION_JSON)) // Asserts it returned JSON
                .andExpect(jsonPath("$.id").value(1)) // Asserts the JSON "id" field is 1
                .andExpect(jsonPath("$.name").value("Macbook")) // Asserts the JSON "name" field
                .andExpect(jsonPath("$.currentPrice").value(2000.0));
    }

    @Test
    void createProduct_ShouldReturn201_AndCreatedProductJSON() throws Exception {
        // --- ARRANGE ---
        CreateProductDTO requestDto = new CreateProductDTO("Macbook", BigDecimal.valueOf(2000), 10);
        ProductDTO responseDto = new ProductDTO(1L, "Macbook", BigDecimal.valueOf(2000), 10);
        // Tell the mock service what to return when the controller calls it
        when(productService.createProduct(any(CreateProductDTO.class))).thenReturn(responseDto);
        // --- ACT & ASSERT ---
        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON) // Tell the server we are sending JSON
                .content(objectMapper.writeValueAsString(requestDto))) // Attach the JSON body!
                .andExpect(status().isCreated()) // Asserts HTTP 201 (Because of your ResponseEntity.status(HttpStatus.CREATED)!)
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Macbook"));
    }
}
