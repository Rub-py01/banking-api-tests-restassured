package com.rubensfaria.bankapi.support;

import com.rubensfaria.bankapi.client.BankClient;
import com.rubensfaria.bankapi.model.Account;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;

import java.math.BigDecimal;
import java.util.List;

/** Common setup: failure-only logging, one client and one customer per test class. */
public abstract class ApiTestBase {

    protected static final BankClient bank = new BankClient();
    protected static TestCustomer customer;

    @BeforeAll
    static void setUpCustomer() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        customer = CustomerFactory.createCustomer();
    }

    protected static List<Account> accountsOf(long customerId) {
        return List.of(bank.customerAccounts(customerId).then().statusCode(200)
                .extract().as(Account[].class));
    }

    protected static BigDecimal balanceOf(long accountId) {
        return bank.account(accountId).then().statusCode(200)
                .extract().as(Account.class).balance();
    }
}
