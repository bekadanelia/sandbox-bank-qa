package io.github.bekadanelia.sandboxbank.tests.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.github.bekadanelia.sandboxbank.api.TestCustomer.Account;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** A transfer between accounts in different currencies converts the money at a fixed rate. */
@Feature("Currency conversion")
@Test(groups = "api")
public class ConversionApiTest {

    public void bankPublishesSixRates() {
        TestCustomer.create().api.fxRates()
                .then()
                .statusCode(200)
                .body("items", hasSize(6));
    }

    public void gelToUsdUsesTheRate() {
        TestCustomer customer = TestCustomer.create();
        Account gel = customer.accountWithBalance("GEL", "100.00");
        Account usd = customer.openAccount("USD");

        customer.api.transfer(gel.id(), usd.number(), "100.00")
                .then()
                .statusCode(201)
                .body("fxRate", equalTo("0.370000"))
                .body("targetAmount", equalTo("37.00"))
                .body("targetCurrency", equalTo("USD"));

        assertThat(customer.balance(gel)).isEqualByComparingTo("0.00");
        assertThat(customer.balance(usd)).isEqualByComparingTo("37.00");
    }

    @DataProvider
    public Object[][] rounding() {
        // GEL to USD at 0.37. Results are rounded half up to 2 decimals.
        return new Object[][] {
                {"1.35", "0.50"},   // 0.4995 rounds up, cutting it off would give 0.49
                {"0.15", "0.06"},   // 0.0555 rounds up
                {"10.01", "3.70"},  // 3.7037 rounds down
        };
    }

    @Test(dataProvider = "rounding")
    public void convertedAmountIsRoundedHalfUp(String gelAmount, String expectedUsd) {
        TestCustomer customer = TestCustomer.create();
        Account gel = customer.accountWithBalance("GEL", "100.00");
        Account usd = customer.openAccount("USD");

        customer.api.transfer(gel.id(), usd.number(), gelAmount)
                .then()
                .statusCode(201)
                .body("targetAmount", equalTo(expectedUsd));
    }

    public void conversionThatWouldGiveZeroIsRejected() {
        TestCustomer customer = TestCustomer.create();
        Account gel = customer.accountWithBalance("GEL", "1.00");
        Account usd = customer.openAccount("USD");

        customer.api.transfer(gel.id(), usd.number(), "0.01")
                .then()
                .statusCode(422)
                .body("code", equalTo("AMOUNT_TOO_SMALL"));

        assertThat(customer.balance(gel)).isEqualByComparingTo("1.00");
    }
}
