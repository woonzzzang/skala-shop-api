package com.sk.skala.pointshop.controller;

import com.sk.skala.pointshop.common.PagedList;
import com.sk.skala.pointshop.common.Response;
import com.sk.skala.pointshop.data.table.Product;
import com.sk.skala.pointshop.service.ProductService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping({"", "/list"})
    public Response<PagedList<Product>> getProducts(
        @RequestParam(defaultValue = "0") int offset,
        @RequestParam(defaultValue = "10") int count,
        @RequestParam(required = false) String category
    ) {
        return productService.getProducts(offset, count, category);
    }

    @GetMapping("/{id}")
    public Response<Product> getProduct(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @PostMapping
    public Response<Product> createProduct(@RequestBody Product product) {
        return productService.createProduct(product);
    }

    @PutMapping
    public Response<Product> updateProduct(@RequestBody Product product) {
        return productService.updateProduct(product);
    }

    @DeleteMapping("/{id}")
    public Response<Void> deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

    @DeleteMapping
    public Response<Void> deleteProductByBody(@RequestBody Product product) {
        return productService.deleteProduct(product.getId());
    }
}
