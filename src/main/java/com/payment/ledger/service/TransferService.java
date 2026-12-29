package com.payment.ledger.service;

import com.payment.ledger.domain.Account;
import com.payment.ledger.domain.Direction;
import com.payment.ledger.domain.LedgerEntry;
import com.payment.ledger.domain.LedgerTransaction;
import com.payment.ledger.exception.InsufficientFundsException;
import com.payment.ledger.repository.AccountRepository;
import com.payment.ledger.repository.LedgerEntryRepository;
import com.payment.ledger.repository.LedgerTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final LedgerTransactionRepository ledgerTransactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public TransferService(AccountRepository accountRepository,
                           LedgerTransactionRepository ledgerTransactionRepository,
                           LedgerEntryRepository ledgerEntryRepository) {
        this.accountRepository = accountRepository;
        this.ledgerTransactionRepository = ledgerTransactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        // Acquire row locks in ascending ID order to prevent deadlocks
        Long firstId = fromId < toId ? fromId : toId;
        Long secondId = fromId < toId ? toId : fromId;

        Account first = accountRepository.findByIdForUpdate(firstId).orElseThrow();
        Account second = accountRepository.findByIdForUpdate(secondId).orElseThrow();

        Account sender = fromId.equals(firstId) ? first : second;
        Account receiver = fromId.equals(firstId) ? second : first;

        if (sender.getBalance() < amount) {
            throw new InsufficientFundsException(sender.getId(), sender.getBalance(), amount);
        }

        if (!sender.getCurrency().equals(receiver.getCurrency())) {
            throw new IllegalArgumentException(
                    "Currency mismatch: " + sender.getCurrency() + " vs " + receiver.getCurrency()
            );
        }

        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        // New entities: still require save()
        LedgerTransaction tx = ledgerTransactionRepository.save(
                new LedgerTransaction("Transfer from " + fromId + " to " + toId)
        );
        ledgerEntryRepository.save(
                new LedgerEntry(tx.getId(), fromId, Direction.DEBIT, amount, sender.getCurrency())
        );
        ledgerEntryRepository.save(
                new LedgerEntry(tx.getId(), toId, Direction.CREDIT, amount, receiver.getCurrency())
        );

    }
}
