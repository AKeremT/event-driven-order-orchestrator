package com.akt.order_orchestrator.service;

import com.akt.order_orchestrator.dto.product.CreateProductRequest;
import com.akt.order_orchestrator.dto.product.ProductResponse;
import com.akt.order_orchestrator.dto.product.UpdateProductRequest;
import com.akt.order_orchestrator.exception.DuplicateResourceException;
import com.akt.order_orchestrator.exception.ResourceNotFoundException;
import com.akt.order_orchestrator.model.entity.Product;
import com.akt.order_orchestrator.repository.ProductRepository;
import com.akt.order_orchestrator.repository.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public static final String PRODUCT_CACHE = "products";

    @Transactional
    public ProductResponse createProduct(CreateProductRequest productRequest) {

        if (productRepository.existsBySku(productRequest.sku()))
            throw new DuplicateResourceException("Product with sku " + productRequest.sku() + " already exists");

        Product product = Product.builder()
                .sku(productRequest.sku())
                .name(productRequest.name())
                .category(productRequest.category())
                .price(productRequest.price())
                .availableStock(productRequest.availableStock())
                .reservedStock(0)
                .build();

        Product savedProduct = productRepository.save(product);

        return ProductResponse.from(savedProduct);
    }

    @Cacheable(value = PRODUCT_CACHE, key = "#id")
    public ProductResponse getProductById(UUID id) {

        return ProductResponse.from(productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product with id " + id + " not found")));
    }

    public Page<ProductResponse> searchProducts(
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStockOnly,
            String keyword,
            Pageable pageable
    ) {
        Specification<Product> product = ProductSpecification.filterBy(category, minPrice, maxPrice, inStockOnly, keyword);
        return productRepository.findAll(product, pageable).map(ProductResponse::from);
    }

    @Transactional
    @CachePut(value = PRODUCT_CACHE, key = "#id")
    public ProductResponse updateProduct(UUID id, UpdateProductRequest updateProductRequest) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product with id " + id + " not found"));

        if (updateProductRequest.name() != null && !updateProductRequest.name().isBlank()) {
            product.setName(updateProductRequest.name());
        }
        if (updateProductRequest.category() != null && !updateProductRequest.category().isBlank()) {
            product.setCategory(updateProductRequest.category());
        }
        if (updateProductRequest.price() != null) {
            product.setPrice(updateProductRequest.price());
        }
        if (updateProductRequest.availableStock() != null) {
            product.setAvailableStock(updateProductRequest.availableStock());
        }

        Product updatedProduct = productRepository.save(product);
        return ProductResponse.from(updatedProduct);
    }

    @Transactional
    @CacheEvict(value = PRODUCT_CACHE, key = "#id")
    public void deleteProduct(UUID id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product with id " + id + " not found"));

        product.setDeleted(true);
        productRepository.save(product);
    }
}
