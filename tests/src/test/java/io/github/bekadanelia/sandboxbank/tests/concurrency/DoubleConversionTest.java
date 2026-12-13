package io.github.bekadanelia.sandboxbank.tests.concurrency;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.github.bekadanelia.sandboxbank.api.TestCustomer.Account;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.testng.annotations.Test;

/**
 * Two people share one GEL account holding 100.00. Both press Convert at the same moment,
 * each converting the full 100.00 to USD.
 *
 * Correct bank: one conversion completes, the other is refused because the money is gone.
 * Bank started with the bug flag SANDBOX_FAULTS=NO_ROW_LOCK: both read the balance before
 * either one saves, both pass the funds check, and the conversion runs twice. This test fails.
 */
@Feature("Concurrency")
public class DoubleConversionTest {

    @Test(groups = "concurrency")
    @Description("Two users press convert at the same time. The money must be converted only once.")
    public void convertingTheSameMoneyTwiceAtOnceHappensOnlyOnce() throws Exception {
        TestCustomer firstUser = TestCustomer.create();
        TestCustomer secondUser = firstUser.secondSession();
        Account gel = firstUser.accountWithBalance("GEL", "100.00");
        Account usd = firstUser.openAccount("USD");

        List<Response> responses = atTheSameMoment(
                () -> firstUser.api.transfer(gel.id(), usd.number(), "100.00"),
                () -> secondUser.api.transfer(gel.id(), usd.number(), "100.00"));

        List<Integer> statuses = responses.stream().map(Response::statusCode).sorted().toList();
        assertThat(statuses)
                .as("one conversion completes (201), the other finds no money left (422)")
                .containsExactly(201, 422);
        assertThat(firstUser.balance(gel)).isEqualByComparingTo("0.00");
        assertThat(firstUser.balance(usd)).isEqualByComparingTo("37.00");
    }

    /** Starts both calls on their own thread and releases them together with a latch. */
    private static List<Response> atTheSameMoment(Callable<Response> first, Callable<Response> second)
            throws Exception {
        CountDownLatch startSignal = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Response> a = pool.submit(() -> {
                startSignal.await();
                return first.call();
            });
            Future<Response> b = pool.submit(() -> {
                startSignal.await();
                return second.call();
            });
            startSignal.countDown();
            return List.of(a.get(), b.get());
        } finally {
            pool.shutdown();
        }
    }
}
