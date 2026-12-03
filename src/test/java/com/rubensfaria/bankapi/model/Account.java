package com.rubensfaria.bankapi.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Bank account as returned by the REST API. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Account(long id, long customerId, String type, BigDecimal balance) {
}
