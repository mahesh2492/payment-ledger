package com.payment.ledger.api;

import com.payment.ledger.domain.Account;
import com.payment.ledger.repository.AccountRepository;
import com.payment.ledger.service.TransferService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AccountController {

    private final AccountRepository accountRepository;
    private final TransferService transferService;

    public AccountController(AccountRepository accountRepository, TransferService transferService) {
        this.accountRepository = accountRepository;
        this.transferService = transferService;
    }

    @PostMapping("/accounts")
    public Account createAccount(@RequestParam String name,
                                 @RequestParam String currency,
                                 @RequestParam double balance) {
        return accountRepository.save(new Account(name, currency, balance));
    }

    @GetMapping("/accounts")
    public List<Account> listAccounts() {
        return accountRepository.findAll();
    }

    @PostMapping("/transfers")
    public String transfer(@RequestParam Long fromId,
                           @RequestParam Long toId,
                           @RequestParam double amount) {
        transferService.transfer(fromId, toId, amount);
        return "OK";
    }
}
