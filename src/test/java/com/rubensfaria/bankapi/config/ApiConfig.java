package com.rubensfaria.bankapi.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Central place for the settings and the shared request specification. */
public final class ApiConfig {

    private ApiConfig() {
    }

    /** Application root, e.g. https://parabank.parasoft.com/parabank (override with -Dapi.base.url). */
    public static String siteUrl() {
        String url = System.getProperty("api.base.url", "https://parabank.parasoft.com/parabank").trim();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String restUrl() {
        return siteUrl() + "/services/bank";
    }

    /** Optional existing user, used instead of registering a new one (-Dapi.username / -Dapi.password). */
    public static String existingUsername() {
        return System.getProperty("api.username");
    }

    public static String existingPassword() {
        return System.getProperty("api.password");
    }

    /** Specification shared by every REST call: base URI, JSON responses and no logging (tests enable logging only on failure). */
    public static RequestSpecification restSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(restUrl())
                .setAccept(ContentType.JSON)
                .build();
    }
}
