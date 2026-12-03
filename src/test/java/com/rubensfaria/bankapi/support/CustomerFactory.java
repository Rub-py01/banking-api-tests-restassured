package com.rubensfaria.bankapi.support;

import com.rubensfaria.bankapi.client.BankClient;
import com.rubensfaria.bankapi.config.ApiConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

/**
 * Gives each test class its own customer, so tests never depend on shared demo data.
 * The REST API has no "create customer" call, so a new customer is registered through the
 * same HTML form the web app uses (open the page to get a session, then post the form).
 * Use -Dapi.username and -Dapi.password to run against an existing customer instead.
 */
public final class CustomerFactory {

    private static final String PASSWORD = "Passw0rd!";

    private CustomerFactory() {
    }

    public static TestCustomer createCustomer() {
        String existingUser = ApiConfig.existingUsername();
        if (existingUser != null && !existingUser.isBlank()) {
            return loginAs(existingUser, ApiConfig.existingPassword());
        }

        String username = "api_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);

        // Step 1: open the registration page, like a browser would, to get the session cookie.
        Response page = given()
                .baseUri(ApiConfig.siteUrl())
                .accept(ContentType.HTML)
                .get("/register.htm");
        Map<String, String> cookies = page.getCookies();

        // Step 2: submit the same form fields the page sends.
        Response registration = given()
                .baseUri(ApiConfig.siteUrl())
                .accept(ContentType.HTML)
                .contentType(ContentType.URLENC)
                .cookies(cookies)
                .header("Referer", ApiConfig.siteUrl() + "/register.htm")
                .formParam("customer.firstName", "Alex")
                .formParam("customer.lastName", "Tester")
                .formParam("customer.address.street", "100 Main Street")
                .formParam("customer.address.city", "Charlotte")
                .formParam("customer.address.state", "NC")
                .formParam("customer.address.zipCode", "28202")
                .formParam("customer.phoneNumber", "7045550123")
                .formParam("customer.ssn", "123-45-6789")
                .formParam("customer.username", username)
                .formParam("customer.password", PASSWORD)
                .formParam("repeatedPassword", PASSWORD)
                .post("/register.htm");

        if (!registration.asString().contains("created successfully")) {
            throw new IllegalStateException("Could not register a test customer (page HTTP "
                    + page.statusCode() + ", form HTTP " + registration.statusCode() + "). "
                    + "Response started with: [" + summarize(registration.asString()) + "]. "
                    + "Tip: run with -Dapi.username=... -Dapi.password=... to use an existing customer.");
        }
        return loginAs(username, PASSWORD);
    }

    private static TestCustomer loginAs(String username, String password) {
        Response login = new BankClient().login(username, password);
        if (login.statusCode() != 200) {
            throw new IllegalStateException("Login failed for '" + username + "' (HTTP " + login.statusCode() + ")");
        }
        return new TestCustomer(login.jsonPath().getLong("id"), username, password);
    }

    /** Strips HTML tags and collapses whitespace so the start of a response is readable in an error. */
    private static String summarize(String body) {
        String text = body.replaceAll("(?s)<script.*?</script>|<style.*?</style>", " ")
                .replaceAll("<[^>]+>", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return text.length() > 300 ? text.substring(0, 300) + "..." : text;
    }
}