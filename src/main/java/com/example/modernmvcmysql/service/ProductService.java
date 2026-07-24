package com.example.modernmvcmysql.service;

import com.example.modernmvcmysql.exception.DuplicateSkuException;
import com.example.modernmvcmysql.exception.ProductNotFoundException;
import com.example.modernmvcmysql.model.Product;
import com.example.modernmvcmysql.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Page<Product> searchProducts(String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        Pageable pageable = PageRequest.of(safePage, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return productRepository.search(keyword == null ? "" : keyword.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Product getProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public Product createProduct(Product product) {
        String sku = normalizeSku(product.getSku());
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new DuplicateSkuException(sku);
        }
        product.setSku(sku);
        product.setName(normalizeText(product.getName()));
        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, Product formProduct) {
        Product existingProduct = getProduct(id);
        String sku = normalizeSku(formProduct.getSku());

        if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new DuplicateSkuException(sku);
        }

        existingProduct.setName(normalizeText(formProduct.getName()));
        existingProduct.setSku(sku);
        existingProduct.setDescription(formProduct.getDescription());
        existingProduct.setPrice(formProduct.getPrice());
        existingProduct.setStockQuantity(formProduct.getStockQuantity());
        existingProduct.setActive(formProduct.isActive());

        return productRepository.save(existingProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProduct(id);
        productRepository.delete(product);
    }

    private String normalizeSku(String sku) {
        return sku == null ? null : sku.trim().toUpperCase();
    }

    private String normalizeText(String value) {
        return value == null ? null : value.trim();
    }
}
