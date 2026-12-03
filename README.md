# Banking API Tests (Rest Assured)

[![API tests](https://github.com/Rub-py01/banking-api-tests-restassured/actions/workflows/ci.yml/badge.svg)](https://github.com/Rub-py01/banking-api-tests-restassured/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-blue)
![Rest Assured 5](https://img.shields.io/badge/Rest%20Assured-5-green)
![JUnit 5](https://img.shields.io/badge/JUnit-5-25A162)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

REST API test suite for an online banking application, built with **Java, Rest Assured and JUnit 5**. It checks status codes, response contracts (**JSON Schema**) and, above all, **money rules**: a transfer must move the exact amount between two accounts, and a deposit must raise the balance by exactly the deposited value.

![Test run](docs/images/test-run.png)

The system under test is the REST service of [ParaBank](https://parabank.parasoft.com/parabank), a public demo bank published by Parasoft for testing practice. All data is fictional, and each test class registers its own customer, so tests never depend on shared demo data.

> This is a personal portfolio project. It does not contain code, data or naming from any employer or client.

## What is covered

| Area | Checks |
|---|---|
| Authentication | valid login returns the customer and matches the contract; wrong password and unknown user are rejected |
| Accounts | a new customer owns at least one account; account details match the JSON Schema; opening a savings account adds it to the list; an unknown account is rejected |
| Transfers | exact-amount movement between two accounts; consistent balances for several amounts (parameterized); one transaction added to each account; transfer to an unknown account is rejected and changes nothing |
| Deposits | balance increases by exactly the deposited amount |

Tests are tagged `smoke`, `regression` and `negative`, so fast feedback and the full run can be executed separately.

## Tech stack

| Area | Choice |
|---|---|
| Language | Java 17 |
| API testing | Rest Assured 5 (+ JSON Schema Validator) |
| Test framework | JUnit 5 (tags, parameterized tests) |
| Assertions | AssertJ and Hamcrest |
| Serialization | Jackson (records mapped from JSON) |
| CI | GitHub Actions |

## Design

- **Client layer.** `BankClient` has one method per endpoint and returns the raw `Response`. Tests decide what to assert, so the same client serves positive and negative cases.
- **Contract tests.** `src/test/resources/schemas` holds JSON Schemas that responses must match.
- **Isolated data.** `CustomerFactory` registers a new customer per test class. The REST API has no "create customer" call, so registration uses the same form POST as the web app (no browser involved). Set `-Dapi.username` and `-Dapi.password` to use an existing customer instead.
- **Debuggable failures.** Request and response are printed to the console only when an assertion fails.
- **Configuration from the outside.** The base URL is a `-D` option with a default.

## Project structure

```
.
├── .github/
│   ├── workflows/ci.yml
│   ├── ISSUE_TEMPLATE/bug_report.md
│   └── pull_request_template.md
├── docs/images/                          # screenshots used in this README
├── src/test/
│   ├── java/com/rubensfaria/bankapi/
│   │   ├── client/BankClient.java        # one method per endpoint
│   │   ├── config/ApiConfig.java         # base URL and shared request spec
│   │   ├── model/                        # Account, Customer (records)
│   │   ├── support/                      # CustomerFactory, ApiTestBase
│   │   └── tests/                        # AuthenticationTest, AccountsTest, TransfersTest
│   └── resources/schemas/                # JSON Schemas
├── pom.xml
├── LICENSE
└── README.md
```

## Getting started

**Prerequisites:** JDK 17+ and Maven 3.9+.

```bash
git clone https://github.com/Rub-py01/banking-api-tests-restassured.git
cd banking-api-tests-restassured

# smoke tests
mvn test "-Dgroups=smoke"

# everything
mvn test "-Dgroups=smoke | regression"

# another environment
mvn test "-Dapi.base.url=https://parabank.parasoft.com/parabank"
```

| Option | Default | Description |
|---|---|---|
| `groups` | all tests | JUnit tag expression, e.g. `smoke`, `negative`, `smoke \| regression` |
| `api.base.url` | ParaBank public URL | application under test |
| `api.username`, `api.password` | none | use an existing customer instead of registering one |

Reports are written to `target/surefire-reports`. In CI they are uploaded as the `test-reports` artifact of each run.

## Continuous integration

`.github/workflows/ci.yml` runs on push and pull request to `main` (smoke), every Monday (smoke and regression) and on demand with a custom tag expression. Dependency downloads are retried to tolerate short network failures, and reports are always uploaded, even when tests fail.

## Known limitations

- ParaBank is a shared public demo. It can be slow or temporarily unavailable, which can fail a run for reasons unrelated to the tests. Re-run before investigating.
- Negative tests assert "a client error (4xx)" instead of an exact code, because the demo does not document its error codes.

## Roadmap

- [ ] Allure report published to GitHub Pages
- [ ] Bill payment endpoint coverage
- [ ] Request/response logging filter attached to the report

## Author

**Rubens Faria**: Senior QA Automation Engineer · [LinkedIn](https://www.linkedin.com/in/rubens-faria) · [GitHub](https://github.com/Rub-py01)

## License

Released under the [MIT License](LICENSE).
