package com.example.demo;

import com.example.demo.controller.AccountController;
import com.example.demo.controller.AuthController;
import com.example.demo.controller.TransactionController;
import com.example.demo.security.JwtService;
import com.example.demo.service.AccountService;
import com.example.demo.service.AuthService;
import com.example.demo.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class DemoApplicationTests {

    @Autowired
    private AuthController authController;

    @Autowired
    private AccountController accountController;

    @Autowired
    private TransactionController transactionController;

    @Autowired
    private AuthService authService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private JwtService jwtService;

    @Test
    void contextLoads() {
        assertThat(authController).isNotNull();
        assertThat(accountController).isNotNull();
        assertThat(transactionController).isNotNull();
        assertThat(authService).isNotNull();
        assertThat(accountService).isNotNull();
        assertThat(transactionService).isNotNull();
        assertThat(jwtService).isNotNull();
    }
}
