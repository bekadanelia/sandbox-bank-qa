# Interview notes

Simple explanations of every part of this project, so each one can be explained out loud, followed by questions an interviewer is likely to ask and short answers.

## The project in one minute

I built a small fake bank and tested it on four levels. The API tests use REST Assured and TestNG. The UI tests use Selenium WebDriver with Java and the Page Object Model. The SQL checks look straight into the PostgreSQL database for bad data. A small Playwright TypeScript module shows the same kind of UI test in a second tool. One concurrency test proves that the bank does not convert the same money twice when two people press Convert at the same moment. Everything runs in GitHub Actions on every push and produces an Allure report.

## 1. The bank (system under test)

A Node.js and Express backend with a PostgreSQL database and a plain HTML and JavaScript web client. It runs with one command, `docker compose up`.

Why a bank of my own and not a public demo site? A public site can change or go down, it cannot be reset, and I cannot look into its database. With my own bank I control everything, including bug flags that switch on a real defect on purpose.

Money is stored as exact decimals, never as floating point numbers. Every money movement writes ledger entries (double entry bookkeeping): one account is debited and another is credited with the same amount. That is what makes the SQL reconciliation checks possible.

## 2. TestNG

* `@Test` marks a test. `groups` tags it, for example `api`, `ui`, `sql`, `concurrency`.
* `@DataProvider` feeds one test with many rows of data. I use it for invalid amounts, boundary values and the list of SQL checks.
* `@BeforeMethod` and `@AfterMethod` open and close the browser around each UI test.
* `testng.xml` sets the order of the blocks (API, concurrency, UI, SQL) and runs classes in parallel inside a block.

**Why TestNG and not JUnit?** TestNG has groups, data providers, parallel runs and suite files built in, and it is common in Selenium projects.

## 3. Selenium UI tests

**Page Object Model.** Each page (LoginPage, RegistrationPage, DashboardPage) is a class that holds its locators and offers actions such as `signIn` or `transfer`. Tests only call these actions. If the HTML changes, I fix one page class and not twenty tests.

**Explicit waits only.** `BasePage` wraps `WebDriverWait`. Before typing it waits for the field to be visible, before clicking it waits for the button to be clickable, and before checking a balance it waits until the cell shows the expected text. There is no `Thread.sleep` and no implicit wait. Sleeps make tests slow and still flaky. Mixing implicit and explicit waits causes unpredictable timeouts.

**One WebDriver per thread.** `DriverFactory` keeps the driver in a `ThreadLocal`. When TestNG runs classes in parallel, each thread has its own browser, so two tests never click in the same window.

**Headless.** Chrome runs without a window by default. `-Dheadless=false` shows it.

**Fast setup through the API.** A UI test creates its customer and accounts through the API, then uses the browser only for the behaviour it tests. That keeps UI tests short and stable.

**Screenshots.** When a UI test fails, `BaseUiTest` attaches a screenshot to the Allure report.

## 4. API tests with REST Assured

REST Assured reads like a sentence: given a request, when I call the endpoint, then I check the status code and the body.

What the API tests cover

* Status codes: 201 created, 200 ok, 400 validation error, 401 not logged in, 404 not found, 409 conflict, 422 business rule broken.
* Validation errors: the response lists every wrong field, for example a missing amount or an invalid account number.
* Boundary values: the transfer limit is 10000.00, so I test 9999.99, 10000.00 and 10000.01.
* Currency conversion: the rate is applied and rounded half up, for example 1.35 GEL at 0.37 gives 0.50 USD, not 0.49.
* Idempotency: sending the same request twice with the same `Idempotency-Key` header moves the money only once.
* Access control: one customer cannot read another customer's account.

**400 or 422?** 400 means the request itself is wrong (bad format, missing field). 422 means the request is well formed but breaks a business rule (not enough money, limit exceeded).

## 5. SQL checks

Each SQL file selects the rows that break one rule. A healthy database returns nothing, so the test simply asserts the result is empty. If it is not empty, the bad rows are printed in the failure message.

| Check | What it finds |
|-------|---------------|
| duplicate_customer_emails | Two customers with the same email |
| duplicate_ledger_entries | The same transfer posted twice to one account |
| orphaned_audit_events | Audit rows that point to something that does not exist |
| stuck_transfers | Transfers left in PENDING |
| balances_match_ledger | Stored balance different from credits minus debits (reconciliation) |
| every_transfer_balances | A transfer whose debits and credits differ |
| money_is_conserved | Money created or lost in the bank as a whole |

The checks connect with a read only database user, so a test can never change data by mistake. They run last, after the API and UI tests, so they also check every row those tests created.

## 6. The concurrency test

Two sessions of the same customer convert the full 100.00 GEL at the same instant. A `CountDownLatch` holds both threads until both are ready, then releases them together.

A correct bank locks the account row (`SELECT ... FOR NO KEY UPDATE`) before checking the balance. The second request waits, then sees 0.00 and is refused with 422. With the bug flag `SANDBOX_FAULTS=NO_ROW_LOCK` the lock is gone, both requests read 100.00, both pass, and the money is converted twice.

The test expects exactly one 201 and one 422. It passes on a healthy bank and fails with the flag on. The pipeline checks both.

A good detail to mention: after a run with the bug on, the SQL reconciliation check also failed. The stored balance said 0.00 but the ledger said minus 100.00, because two conversions were written. The API looked fine, only the database showed the damage.

## 7. Playwright TypeScript module

Three tests: sign in, wrong password, add funds. Playwright waits automatically before each action and each `expect`, so there are no manual waits at all. Locators use roles and labels, the way a user finds things.

**Selenium or Playwright?** Selenium has a huge community, supports many languages and browsers, and is what most companies already use. Playwright is newer, faster, waits automatically and has traces for debugging. I use Selenium with Java as my main tool and know Playwright as well.

## 8. Allure

Allure collects the results and builds an HTML report with steps (`@Step`), the HTTP request and response of every API call, the SQL of each check, and screenshots of failed UI tests. In the pipeline the report is saved as a build artifact.

## 9. GitHub Actions pipeline

On every push: the bank's own unit tests, then the bank starts in Docker and all Java tests run, then the Playwright tests, then the Allure report is built. A last job starts the bank with the bug flag on and passes only if the concurrency test fails because both conversions were accepted. That proves the test really catches the bug.

## 10. Secrets

No passwords are in the code. They live in `.env`, which git ignores. The repository has `.env.example` with sandbox values, and the pipeline copies it for its throwaway database.

## Likely interview questions

**How do you handle flaky tests?** Find the cause instead of adding retries. Usually it is a missing wait, shared test data or test order. Here every wait is explicit, every test makes its own data, and failed tests are never retried into a pass.

**How do you choose locators?** Stable ids or data attributes first, then CSS. Avoid long XPath that depends on layout.

**Implicit wait vs explicit wait?** An implicit wait applies to every element lookup. An explicit wait waits for one specific condition. I use only explicit waits because they are clear and predictable.

**Why ThreadLocal for WebDriver?** WebDriver is not thread safe. ThreadLocal gives every thread its own driver, so parallel tests do not interfere.

**What is the Page Object Model and why use it?** One class per page with its locators and actions. Tests become short and readable, and a UI change is fixed in one place.

**How do you test an API without a UI?** Check status codes, the response body, the headers, the validation messages for wrong input, and the effect in the database.

**What is idempotency?** Sending the same request twice gives the same result as sending it once. For payments it stops a double charge when the customer presses the button twice.

**What is a race condition?** Two operations run at the same time and the result depends on which finishes first. In a bank it can spend the same money twice. Database row locks prevent it.

**What is boundary value analysis?** Test just below, exactly on and just above a limit, because bugs hide at the edges.

**What is equivalence partitioning?** Group inputs that should behave the same and test one value from each group, for example one valid amount, one negative amount, one with too many decimals.

**Why test the database directly?** The API can return the right answer while the data underneath is wrong. Reconciliation queries catch lost money, duplicates and orphaned records that no screen shows.

**Smoke, sanity and regression testing?** Smoke checks that the main functions work after a build. Sanity checks one fixed area quickly. Regression reruns the existing tests to make sure nothing old broke.

**How would you report a bug?** Title that names the problem, steps to reproduce, expected result, actual result, evidence (request id, screenshot, logs), severity and environment.

**Severity or priority?** Severity is how bad the impact is. Priority is how soon it must be fixed.

**What would you add next?** Load tests on transfers, API contract tests against the OpenAPI file, more browsers in the pipeline, and a test for an expired login token.
