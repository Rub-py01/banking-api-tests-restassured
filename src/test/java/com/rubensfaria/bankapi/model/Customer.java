package com.rubensfaria.bankapi.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Customer as returned by the login endpoint. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Customer(long id, String firstName, String lastName) {
}
