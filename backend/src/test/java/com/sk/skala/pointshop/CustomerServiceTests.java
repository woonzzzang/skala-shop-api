package com.sk.skala.pointshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sk.skala.pointshop.common.Response;
import com.sk.skala.pointshop.data.dto.CustomerSession;
import com.sk.skala.pointshop.data.dto.LoginResultDto;
import com.sk.skala.pointshop.data.table.Customer;
import com.sk.skala.pointshop.exception.ErrorCode;
import com.sk.skala.pointshop.exception.ResponseException;
import com.sk.skala.pointshop.repository.CustomerRepository;
import com.sk.skala.pointshop.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class CustomerServiceTests {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void createCustomerSucceedsWithInitialPointAndHashedPassword() {
        CustomerSession session = session("skala01", "스칼라", "pw1234");

        Response<LoginResultDto> response = customerService.createCustomer(session);

        assertThat(response.body().customerId()).isEqualTo("skala01");
        assertThat(response.body().customerPoint()).isEqualTo(1_000_000.0);
        assertThat(response.body().profileImageUrl()).matches("/images/profile/basic_[0-4]\\.svg");

        Customer stored = customerRepository.findById("skala01").orElseThrow();
        assertThat(stored.getCustomerPassword()).isNotEqualTo("pw1234");
        assertThat(passwordEncoder.matches("pw1234", stored.getCustomerPassword())).isTrue();
    }

    @Test
    void createCustomerFailsWhenDuplicated() {
        CustomerSession session = session("skala02", "스칼라2", "pw1234");
        customerService.createCustomer(session);

        assertThatThrownBy(() -> customerService.createCustomer(session))
            .isInstanceOf(ResponseException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DATA_DUPLICATED);
    }

    @Test
    void loginCustomerSucceedsWithValidPassword() {
        CustomerSession session = session("skala03", "스칼라3", "pw1234");
        customerService.createCustomer(session);

        Response<LoginResultDto> response = customerService.loginCustomer(session("skala03", null, "pw1234"));

        assertThat(response.body().customerId()).isEqualTo("skala03");
    }

    @Test
    void loginCustomerFailsWithInvalidPassword() {
        customerService.createCustomer(session("skala04", "스칼라4", "pw1234"));

        assertThatThrownBy(() -> customerService.loginCustomer(session("skala04", null, "bad-password")))
            .isInstanceOf(ResponseException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.NOT_AUTHENTICATED);
    }

    private CustomerSession session(String id, String name, String password) {
        CustomerSession session = new CustomerSession();
        session.setCustomerId(id);
        session.setCustomerName(name);
        session.setCustomerPassword(password);
        return session;
    }
}
