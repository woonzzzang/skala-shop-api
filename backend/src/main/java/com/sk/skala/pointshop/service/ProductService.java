package com.sk.skala.pointshop.service;

import com.sk.skala.pointshop.common.PagedList;
import com.sk.skala.pointshop.common.Response;
import com.sk.skala.pointshop.data.table.Product;
import com.sk.skala.pointshop.exception.ErrorCode;
import com.sk.skala.pointshop.exception.ParameterException;
import com.sk.skala.pointshop.exception.ResponseException;
import com.sk.skala.pointshop.repository.ProductRepository;
import com.sk.skala.pointshop.tools.StringUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Response<PagedList<Product>> getAllProducts(int offset, int count) {
        return getProducts(offset, count, null);
    }

    @Transactional(readOnly = true)
    public Response<PagedList<Product>> getProducts(int offset, int count, String category) {
        if (offset < 0) {
            throw new ParameterException("offset must be zero or greater");
        }
        if (count <= 0) {
            throw new ParameterException("count must be greater than zero");
        }

        PageRequest pageRequest = PageRequest.of(offset, count);
        Page<Product> page = StringUtil.isBlank(category) || "전체메뉴".equals(category)
            ? productRepository.findAll(pageRequest)
            : productRepository.findByProductCategory(category, pageRequest);
        return Response.ok(new PagedList<>(
            page.getContent(),
            offset,
            page.getNumberOfElements(),
            page.getTotalElements(),
            page.getTotalPages()
        ));
    }

    @Transactional(readOnly = true)
    public Response<Product> getProductById(Long id) {
        validateId(id);
        return Response.ok(findProduct(id));
    }

    @Transactional
    public Response<Product> createProduct(Product product) {
        validateProduct(product, false);
        productRepository.findByProductName(product.getProductName())
            .ifPresent(existing -> {
                throw new ResponseException(ErrorCode.DATA_DUPLICATED, "Product name already exists");
            });
        product.setId(null);
        return Response.ok(productRepository.save(product));
    }

    @Transactional
    public Response<Product> updateProduct(Product product) {
        validateProduct(product, true);
        Product existing = findProduct(product.getId());
        productRepository.findByProductName(product.getProductName())
            .filter(found -> !found.getId().equals(product.getId()))
            .ifPresent(found -> {
                throw new ResponseException(ErrorCode.DATA_DUPLICATED, "Product name already exists");
            });

        existing.setProductName(product.getProductName());
        existing.setProductPrice(product.getProductPrice());
        existing.setProductImageUrl(product.getProductImageUrl());
        existing.setProductCategory(product.getProductCategory());
        return Response.ok(productRepository.save(existing));
    }

    @Transactional
    public Response<Void> deleteProduct(Long id) {
        validateId(id);
        Product product = findProduct(id);
        productRepository.delete(product);
        return Response.ok();
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ResponseException(ErrorCode.DATA_NOT_FOUND, "Product not found"));
    }

    private void validateProduct(Product product, boolean requireId) {
        if (product == null) {
            throw new ParameterException("product is required");
        }
        if (requireId) {
            validateId(product.getId());
        }
        if (StringUtil.isBlank(product.getProductName())) {
            throw new ParameterException("productName is required");
        }
        if (product.getProductPrice() == null || product.getProductPrice() <= 0) {
            throw new ParameterException("productPrice must be greater than zero");
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new ParameterException("id must be greater than zero");
        }
    }
}
