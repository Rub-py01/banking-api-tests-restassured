package com.rubensfaria.bankapi.tests;

import com.rubensfaria.bankapi.client.BankClient;
import com.rubensfaria.bankapi.model.Account;
import com.rubensfaria.bankapi.support.ApiTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;

@DisplayName("Accounts")
class AccountsTest extends ApiTestBase {

    @Test
    @Tag("smoke")
    @DisplayName("a new customer has at least one account that belongs to them")
    void newCustomerHasAnAccount() {
        List<Account> accounts = accountsOf(customer.id());

        assertThat(accounts).isNotEmpty();
        assertThat(accounts).allSatisfy(a -> assertThat(a.customerId()).isEqualTo(customer.id()));
    }

    @Test
    @Tag("regression")
    @DisplayName("account details match the contract and the listed account")
    void accountByIdMatchesContract() {
        Account listed = accountsOf(customer.id()).get(0);

        bank.account(listed.id())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/account.schema.json"));

        Account fetched = bank.account(listed.id()).as(Account.class);
        assertThat(fetched.id()).isEqualTo(listed.id());
        assertThat(fetched.type()).isEqualTo(listed.type());
    }

    @Test
    @Tag("smoke")
    @DisplayName("opening a savings account adds it to the customer's accounts")
    void openSavingsAccount() {
        Account funding = accountsOf(customer.id()).get(0);

        Account created = bank.createAccount(customer.id(), BankClient.SAVINGS, funding.id())
                .then()
                .statusCode(200)
                .extract().as(Account.class);

        assertThat(created.type()).isEqualTo("SAVINGS");
        assertThat(accountsOf(customer.id())).extracting(Account::id).contains(created.id());
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @DisplayName("an account that does not exist is rejected with a client error")
    void unknownAccountIsRejected() {
        bank.account(999_999_999L)
                .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }
}
