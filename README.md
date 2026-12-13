# Sandbox Bank QA

[![CI](https://github.com/bekadanelia/sandbox-bank-qa/actions/workflows/ci.yml/badge.svg)](https://github.com/bekadanelia/sandbox-bank-qa/actions/workflows/ci.yml)

A small fake bank and a test automation project around it. Customers register, open accounts in GEL, USD and EUR, add money, send transfers and convert between currencies. The tests check the bank through its API, through the browser and directly in its database.

![The web client of Sandbox Bank](docs/img/web-client.png)

## What is tested

| Part | Tools | Tests |
|------|-------|------:|
| API tests | REST Assured, TestNG | 36 |
| Concurrency test | TestNG, Java threads | 1 |
| UI tests | Selenium WebDriver, Java, TestNG, Page Object Model | 10 |
| SQL checks | JDBC, PostgreSQL | 8 |
| Playwright module | Playwright, TypeScript | 3 |
| Bank unit tests | Node test runner | 34 |

The API tests cover registration, login, accounts, deposits, transfers and conversion. They check status codes, response bodies and validation errors, and they test limits on both sides of the boundary.

The SQL checks look for duplicates, orphaned records, stuck transactions and balances that do not match the ledger. They run last, so they also check every row the other tests created.

## How the tests are built

* Each page of the web client has a page object with its locators and actions.
* Every wait is an explicit WebDriverWait. There is no Thread.sleep and no implicit wait.
* Each thread gets its own WebDriver through a ThreadLocal, so UI test classes can run in parallel.
* Every test creates its own customer through the API, so tests never share data.
* Chrome runs headless by default, so the tests never take over the screen.
* Passwords live in a .env file that git ignores. The repository holds only an example file.

## The double conversion bug

Two people share one account with 100.00 GEL. Both press Convert at the same moment and each asks to convert the full 100.00 to USD. A correct bank converts once and refuses the second request because the money is gone.

The bank has a bug flag that removes the database row lock. With the flag on, both requests read the balance before either one saves it, both pass the funds check, and the money is converted twice. [DoubleConversionTest](tests/src/test/java/io/github/bekadanelia/sandboxbank/tests/concurrency/DoubleConversionTest.java) sends both requests at the same instant and expects one success and one refusal.

| Bank | Test result |
|------|-------------|
| Healthy | passes |
| Bug flag on | fails, both conversions were accepted |

The pipeline proves both cases on every push. After a run with the bug on, the SQL reconciliation check also fails, because the ledger shows two conversions while the stored balance shows one.

## Run it

You need Docker, JDK 21, Maven 3.9 and Node 22.

```
git clone https://github.com/bekadanelia/sandbox-bank-qa.git
cd sandbox-bank-qa
cp .env.example .env

docker compose up -d --build --wait                # the bank on http://localhost:8080
mvn -f tests/pom.xml test                          # API, concurrency, Selenium UI and SQL
cd playwright && npm ci && npx playwright install chromium && npx playwright test
```

| Command | Runs |
|---------|------|
| `mvn -f tests/pom.xml test -Dgroups=api` | API tests |
| `mvn -f tests/pom.xml test -Dgroups=ui` | Selenium tests |
| `mvn -f tests/pom.xml test -Dgroups=sql` | SQL checks |
| `mvn -f tests/pom.xml test -Dtest=TransferApiTest` | One class |
| `mvn -f tests/pom.xml test -Dheadless=false` | Tests with a visible browser |
| `mvn -f tests/pom.xml allure:serve` | Opens the Allure report |

To see the bug demonstration yourself

```
SANDBOX_FAULTS=NO_ROW_LOCK docker compose up -d --build --wait
mvn -f tests/pom.xml test -Dtest=DoubleConversionTest     # fails, as it should
docker compose up -d --build --wait                        # back to a healthy bank
```

In PowerShell put each `-D` argument in quotes, for example `"-Dgroups=api"`.

To explore the bank by hand, sign in at `http://localhost:8080` as `demo@sandbox.bank` with the password `Sandbox#2026`. The API reference is at `http://localhost:8080/docs/`.

## Allure report

Every test writes Allure results. The report shows each step, every HTTP request and response of the API tests, the SQL of every check, and a screenshot of every failed UI test.

## Pipeline

[.github/workflows/ci.yml](.github/workflows/ci.yml) runs on every push and pull request.

1. Bank unit tests.
2. The bank starts in Docker, then the Java tests run, then the Playwright tests. The Allure report, the TestNG results and the Playwright report are kept as a build artifact.
3. The bank restarts with the bug flag on, and the job passes only if the concurrency test fails for the right reason.

## Repository layout

```
sut/                 the bank (Node, Express, PostgreSQL) and its web client
tests/               Java tests (Maven, TestNG)
  testng.xml         the order the test blocks run in
  src/test/java/
    api/             REST Assured client and test customer
    ui/              WebDriver per thread, base test, page objects
    db/              database helper
    tests/           the tests, one package per layer
  src/test/resources/sql/   the SQL checks
playwright/          Playwright TypeScript tests
docs/                business rules of the bank
INTERVIEW_NOTES.md   every part explained in simple words, with likely interview questions
```

## Documents

* [INTERVIEW_NOTES.md](INTERVIEW_NOTES.md) explains each part and lists questions an interviewer is likely to ask.
* [docs/requirements.md](docs/requirements.md) lists the business rules of the bank.
