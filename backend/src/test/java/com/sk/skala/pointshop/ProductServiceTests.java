package com.sk.skala.pointshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sk.skala.pointshop.common.PagedList;
import com.sk.skala.pointshop.common.Response;
import com.sk.skala.pointshop.data.table.Product;
import com.sk.skala.pointshop.exception.ErrorCode;
import com.sk.skala.pointshop.exception.ResponseException;
import com.sk.skala.pointshop.repository.ProductRepository;
import com.sk.skala.pointshop.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ProductServiceTests {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void getProductByIdFailsWhenMissing() {
        assertThatThrownBy(() -> productService.getProductById(999_999L))
            .isInstanceOf(ResponseException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DATA_NOT_FOUND);
    }

    @Test
    void createProductFailsWhenNameDuplicated() {
        Product seedProduct = productRepository.findAll().stream().findFirst().orElseThrow();
        Product product = new Product(seedProduct.getProductName(), seedProduct.getProductPrice());

        assertThatThrownBy(() -> productService.createProduct(product))
            .isInstanceOf(ResponseException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DATA_DUPLICATED);
    }

    @Test
    void createAndUpdateAndDeleteProduct() {
        Response<Product> created = productService.createProduct(new Product("스탠드 조명", 24000.0));

        assertThat(created.body().getId()).isNotNull();
        assertThat(created.body().getProductName()).isEqualTo("스탠드 조명");

        Product update = new Product(created.body().getId(), "데스크 조명", 27000.0);
        Response<Product> updated = productService.updateProduct(update);

        assertThat(updated.body().getProductName()).isEqualTo("데스크 조명");
        assertThat(updated.body().getProductPrice()).isEqualTo(27000.0);

        productService.deleteProduct(created.body().getId());

        assertThatThrownBy(() -> productService.getProductById(created.body().getId()))
            .isInstanceOf(ResponseException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DATA_NOT_FOUND);
    }

    @Test
    void getProductsFiltersByCategory() {
        Response<PagedList<Product>> response = productService.getProducts(0, 20, "치이카와");

        assertThat(response.body().items()).hasSize(10);
        assertThat(response.body().items()).allMatch(product -> "치이카와".equals(product.getProductCategory()));
    }
}
