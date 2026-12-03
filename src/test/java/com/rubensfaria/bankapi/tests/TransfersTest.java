package com.rubensfaria.bankapi.tests;

import com.rubensfaria.bankapi.client.BankClient;
import com.rubensfaria.bankapi.model.Account;
import com.rubensfaria.bankapi.support.ApiTestBase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;

@DisplayName("Transfers and deposits")
class TransfersTest extends ApiTestBase {

    private static long sourceId;
    private static long targetId;

    @BeforeAll
    static void createTwoAccounts() {
        Account checking = accountsOf(customer.id()).get(0);
        Account savings = bank.createAccount(customer.id(), BankClient.SAVINGS, checking.id())
                .then().statusCode(200).extract().as(Account.class);
        sourceId = checking.id();
        targetId = savings.id();
    }

    @Test
    @Tag("smoke")
    @DisplayName("a transfer moves the exact amount between two accounts")
    void transferMovesExactAmount() {
        BigDecimal sourceBefore = balanceOf(sourceId);
        BigDecimal targetBefore = balanceOf(targetId);

        bank.transfer(sourceId, targetId, "25.00")
                .then()
                .statusCode(200)
                .body(containsString("Successfully transferred"));

        assertThat(balanceOf(sourceId)).isEqualByComparingTo(sourceBefore.subtract(new BigDecimal("25.00")));
        assertThat(balanceOf(targetId)).isEqualByComparingTo(targetBefore.add(new BigDecimal("25.00")));
    }

    @ParameterizedTest(name = "transfer of {0} keeps both balances consistent")
    @ValueSource(strings = {"1.00", "10.50", "100.00"})
    @Tag("regression")
    void transferKeepsBalancesConsistent(String amount) {
        BigDecimal value = new BigDecimal(amount);
        BigDecimal sourceBefore = balanceOf(sourceId);
        BigDecimal targetBefore = balanceOf(targetId);

        bank.transfer(sourceId, targetId, amount).then().statusCode(200);

        assertThat(balanceOf(sourceId)).isEqualByComparingTo(sourceBefore.subtract(value));
        assertThat(balanceOf(targetId)).isEqualByComparingTo(targetBefore.add(value));
    }

    @Test
    @Tag("regression")
    @DisplayName("a transfer adds one transaction to each account")
    void transferCreatesTransactionOnBothAccounts() {
        int sourceBefore = transactionCount(sourceId);
        int targetBefore = transactionCount(targetId);

        bank.transfer(sourceId, targetId, "5.00").then().statusCode(200);

        assertThat(transactionCount(sourceId)).isEqualTo(sourceBefore + 1);
        assertThat(transactionCount(targetId)).isEqualTo(targetBefore + 1);
    }

    @Test
    @Tag("regression")
    @DisplayName("a deposit increases the balance by the deposited amount")
    void depositIncreasesBalance() {
        BigDecimal before = balanceOf(sourceId);

        bank.deposit(sourceId, "100.00")
                .then()
                .statusCode(200)
                .body(containsString("Successfully deposited"));

        assertThat(balanceOf(sourceId)).isEqualByComparingTo(before.add(new BigDecimal("100.00")));
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @DisplayName("a transfer to an unknown account is rejected and leaves the balance unchanged")
    void transferToUnknownAccountIsRejected() {
        BigDecimal before = balanceOf(sourceId);

        int status = bank.transfer(sourceId, 999_999_999L, "10.00").statusCode();

        assertThat(status).isGreaterThanOrEqualTo(400);
        assertThat(balanceOf(sourceId)).isEqualByComparingTo(before);
    }

    private static int transactionCount(long accountId) {
        return bank.transactions(accountId).then().statusCode(200).extract().jsonPath().getList("$").size();
    }
}
