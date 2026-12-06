package com.example.banking;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountRepository accountRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Account create(@RequestBody AccountRequest request) {
        validate(request);
        Account account = Account.builder()
                .accountNumber(request.getAccountNumber())
                .accountHolder(request.getAccountHolder())
                .balance(request.getBalance())
                .build();
        return accountRepository.save(account);
    }

    @GetMapping
    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    @GetMapping("/{id}")
    public Account getById(@PathVariable Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    @PutMapping("/{id}")
    public Account update(@PathVariable Long id, @RequestBody AccountRequest request) {
        Account account = getById(id);
        validate(request);
        account.setAccountNumber(request.getAccountNumber());
        account.setAccountHolder(request.getAccountHolder());
        account.setBalance(request.getBalance());
        return accountRepository.save(account);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        getById(id);
        accountRepository.deleteById(id);
    }

    private void validate(AccountRequest request) {
        if (request.getAccountNumber() == null || request.getAccountNumber().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "accountNumber is required");
        }
        if (request.getAccountHolder() == null || request.getAccountHolder().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "accountHolder is required");
        }
        if (request.getBalance() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "balance is required");
        }
        if (request.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "balance must not be negative");
        }
    }
}
