package com.ecommerce.product.service;

import com.ecommerce.product.dto.PagedResponse;
import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    PagedResponse<ProductResponse> getAllProducts(Long categoryId, String keyword, int page, int size, String sortBy, String sortDir);

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);

    boolean checkAndUpdateStock(Long productId, int quantity);
}
