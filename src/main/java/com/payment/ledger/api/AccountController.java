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
    public Account createAccount(@RequestBody CreateAccountRequest request) {
        return accountRepository.save(new Account(request.name(),request.currency(), request.balance()));
    }

    @GetMapping("/accounts")
    public List<Account> listAccounts() {
        return accountRepository.findAll();
    }

    @PostMapping("/transfers")
    public String transfer(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody TransferRequest request) {
        transferService.transfer(request.fromId(), request.toId(), request.amount(), idempotencyKey);
        return "OK";
    }

    public record CreateAccountRequest(String name, String currency, long balance) {}
    public record TransferRequest(Long fromId, Long toId, long amount) {}
}
