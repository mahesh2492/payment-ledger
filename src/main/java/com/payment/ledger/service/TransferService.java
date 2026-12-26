package com.payment.ledger.service;

import com.payment.ledger.domain.Account;
import com.payment.ledger.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class TransferService {

    private final AccountRepository accountRepository;

    public TransferService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, long amount) {
        Account sender = accountRepository.findById(fromId).orElseThrow();
        Account receiver = accountRepository.findById(toId).orElseThrow();

        sender.setBalance(sender.getBalance() - amount);
        accountRepository.save(sender);

        receiver.setBalance(receiver.getBalance() + amount);
        accountRepository.save(receiver);

    }
}
