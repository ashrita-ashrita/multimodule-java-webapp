package com.example.service;

import com.example.common.dto.ProductDto;

import java.util.List;

/**
 * Service contract for Product business operations.
 * The API layer depends on this interface, not the implementation,
 * which keeps layers loosely coupled.
 */
public interface ProductService {

    ProductDto createProduct(ProductDto productDto);

    ProductDto getProductById(Long id);

    List<ProductDto> getAllProducts();

    ProductDto updateProduct(Long id, ProductDto productDto);

    void deleteProduct(Long id);

    List<ProductDto> searchByName(String namePart);
}
