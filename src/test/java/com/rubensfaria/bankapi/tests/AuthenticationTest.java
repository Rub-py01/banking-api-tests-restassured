package com.rubensfaria.bankapi.tests;

import com.rubensfaria.bankapi.support.ApiTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;

@DisplayName("Authentication")
class AuthenticationTest extends ApiTestBase {

    @Test
    @Tag("smoke")
    @DisplayName("valid credentials return the customer and match the contract")
    void validLoginReturnsCustomer() {
        bank.login(customer.username(), customer.password())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/customer.schema.json"))
                .body("id", equalTo((int) customer.id()))
                .body("firstName", equalTo("Alex"));
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @DisplayName("wrong password is rejected with a client error")
    void wrongPasswordIsRejected() {
        bank.login(customer.username(), "definitely-wrong")
                .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @DisplayName("unknown user is rejected with a client error")
    void unknownUserIsRejected() {
        bank.login("no_such_user_qa_" + System.nanoTime(), "whatever")
                .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }
}
