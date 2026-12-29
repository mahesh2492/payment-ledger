package com.payment.ledger.service;

import com.payment.ledger.domain.Account;
import com.payment.ledger.exception.InsufficientFundsException;
import com.payment.ledger.repository.AccountRepository;
import com.payment.ledger.repository.LedgerEntryRepository;
import com.payment.ledger.repository.LedgerTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TransferConcurrencyTest {

    @Autowired
    private TransferService transferService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private LedgerTransactionRepository ledgerTransactionRepository;

    private Long aliceId;
    private Long charlieId;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute(
                "TRUNCATE TABLE ledger_entries, ledger_transactions, accounts RESTART IDENTITY CASCADE"
        );

        aliceId = accountRepository.save(new Account("Alice", "INR", 100L)).getId();
        charlieId = accountRepository.save(new Account("Charlie", "INR", 0L)).getId();
    }

    @Test
    void concurrentTransfersShouldNotDoubleSpend() throws Exception {
        int threads = 10;
        long transferAmount = 80L;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);

        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        List<Throwable> unexpectedErrors = new CopyOnWriteArrayList<>();

        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    transferService.transfer(aliceId, charlieId, transferAmount, java.util.UUID.randomUUID().toString());
                    succeeded.incrementAndGet();
                } catch (InsufficientFundsException e) {
                    rejected.incrementAndGet();
                } catch (Throwable t) {
                    unexpectedErrors.add(t);
                }
            }));
        }

        // Wait until all 10 threads are ready, then release them simultaneously
        ready.await();
        start.countDown();

        for (Future<?> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        pool.shutdown();

        Account alice = accountRepository.findById(aliceId).orElseThrow();
        Account charlie = accountRepository.findById(charlieId).orElseThrow();

        System.out.printf(
                "succeeded=%d, rejected=%d, unexpected=%d, alice=%d, charlie=%d%n",
                succeeded.get(), rejected.get(), unexpectedErrors.size(),
                alice.getBalance(), charlie.getBalance()
        );

        // Assertions that MUST hold in a safe ledger:
        assertThat(unexpectedErrors).isEmpty();
        assertThat(succeeded.get()).isEqualTo(1);
        assertThat(rejected.get()).isEqualTo(threads - 1);
        assertThat(alice.getBalance()).isEqualTo(20L);
        assertThat(charlie.getBalance()).isEqualTo(80L);
    }
}