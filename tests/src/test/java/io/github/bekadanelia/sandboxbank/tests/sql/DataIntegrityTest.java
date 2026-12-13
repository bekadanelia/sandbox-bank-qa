package io.github.bekadanelia.sandboxbank.tests.sql;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.github.bekadanelia.sandboxbank.api.TestCustomer.Account;
import io.github.bekadanelia.sandboxbank.db.Database;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Checks the data the bank stored. Each SQL file selects the rows that break one rule,
 * so a healthy database returns no rows. This class runs last, after the API and UI tests,
 * so it also checks every row those tests created.
 */
@Feature("Data integrity")
@Test(groups = "sql")
public class DataIntegrityTest {

    @DataProvider
    public Object[][] checks() {
        return new Object[][] {
                {"duplicate_customer_emails.sql"},
                {"duplicate_ledger_entries.sql"},
                {"orphaned_audit_events.sql"},
                {"stuck_transfers.sql"},
                {"balances_match_ledger.sql"},
                {"every_transfer_balances.sql"},
                {"money_is_conserved.sql"},
        };
    }

    @Test(dataProvider = "checks")
    public void queryFindsNoBadRows(String sqlFile) {
        List<Map<String, Object>> badRows = Database.query(Database.sqlFile(sqlFile));

        assertThat(badRows).as(sqlFile + " found rows that break the rule").isEmpty();
    }

    public void depositIsStoredWithTwoLedgerEntries() {
        TestCustomer customer = TestCustomer.create();
        Account account = customer.openAccount("GEL");
        String transferId = customer.api.deposit(account.id(), "75.00")
                .then().statusCode(201)
                .extract().path("id");

        List<Map<String, Object>> transfer = Database.query(
                "SELECT status, source_amount FROM transfers WHERE id = ?", UUID.fromString(transferId));
        List<Map<String, Object>> entries = Database.query(
                "SELECT direction, amount FROM ledger_entries WHERE transfer_id = ? ORDER BY direction",
                UUID.fromString(transferId));

        assertThat(transfer).hasSize(1);
        assertThat(transfer.get(0).get("status")).isEqualTo("COMPLETED");
        assertThat(entries).extracting(row -> row.get("direction")).containsExactly("CREDIT", "DEBIT");
        assertThat(entries).extracting(row -> row.get("amount").toString()).containsOnly("75.00");
    }
}
