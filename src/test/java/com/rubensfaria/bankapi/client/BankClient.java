package com.rubensfaria.bankapi.client;

import com.rubensfaria.bankapi.config.ApiConfig;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Thin client over the bank REST API. Each method performs one call and returns the raw
 * Response, so tests decide what to assert (status, body, schema, headers).
 */
public class BankClient {

    public static final int CHECKING = 0;
    public static final int SAVINGS = 1;

    private final RequestSpecification spec = ApiConfig.restSpec();

    public Response login(String username, String password) {
        return given().spec(spec).get("/login/{username}/{password}", username, password);
    }

    public Response customerAccounts(long customerId) {
        return given().spec(spec).get("/customers/{id}/accounts", customerId);
    }

    public Response account(long accountId) {
        return given().spec(spec).get("/accounts/{id}", accountId);
    }

    public Response transactions(long accountId) {
        return given().spec(spec).get("/accounts/{id}/transactions", accountId);
    }

    public Response createAccount(long customerId, int accountType, long fundingAccountId) {
        return given().spec(spec)
                .queryParam("customerId", customerId)
                .queryParam("newAccountType", accountType)
                .queryParam("fromAccountId", fundingAccountId)
                .post("/createAccount");
    }

    public Response transfer(long fromAccountId, long toAccountId, String amount) {
        return given().spec(spec)
                .queryParam("fromAccountId", fromAccountId)
                .queryParam("toAccountId", toAccountId)
                .queryParam("amount", amount)
                .post("/transfer");
    }

    public Response deposit(long accountId, String amount) {
        return given().spec(spec)
                .queryParam("accountId", accountId)
                .queryParam("amount", amount)
                .post("/deposit");
    }
}
