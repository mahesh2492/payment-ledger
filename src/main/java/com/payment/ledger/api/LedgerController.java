package com.payment.ledger.api;

import com.payment.ledger.domain.LedgerEntry;
import com.payment.ledger.domain.LedgerTransaction;
import com.payment.ledger.repository.LedgerEntryRepository;
import com.payment.ledger.repository.LedgerTransactionRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ledger")
public class LedgerController {

    private final LedgerTransactionRepository ledgerTransactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public LedgerController(LedgerTransactionRepository ledgerTransactionRepository,
                            LedgerEntryRepository ledgerEntryRepository) {
        this.ledgerTransactionRepository = ledgerTransactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @GetMapping("/transactions")
    public List<LedgerTransaction> getTransactions() {
        return ledgerTransactionRepository.findAll();
    }

    @GetMapping("/entries")
    public List<LedgerEntry> getEntries() {
        return ledgerEntryRepository.findAll();
    }
}
