package com.example.api;

import com.example.api.controller.ProductController;
import com.example.common.dto.ProductDto;
import com.example.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Slice test for ProductController. Mocks the service layer so this
 * test focuses purely on the web layer (request mapping, status codes, JSON).
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllProducts_returnsOkAndList() throws Exception {
        ProductDto dto = new ProductDto(1L, "Laptop", "15-inch laptop", new BigDecimal("999.99"), 10);
        when(productService.getAllProducts()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].name").value("Laptop"));
    }

    @Test
    void createProduct_withValidBody_returnsCreated() throws Exception {
        ProductDto request = new ProductDto(null, "Mouse", "Wireless mouse", new BigDecimal("19.99"), 50);
        ProductDto saved = new ProductDto(1L, "Mouse", "Wireless mouse", new BigDecimal("19.99"), 50);
        when(productService.createProduct(any(ProductDto.class))).thenReturn(saved);

        mockMvc.perform(post("/api/v1/products")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Mouse"));
    }

    @Test
    void createProduct_withBlankName_returnsBadRequest() throws Exception {
        ProductDto invalidRequest = new ProductDto(null, "", "desc", new BigDecimal("10.00"), 5);

        mockMvc.perform(post("/api/v1/products")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
