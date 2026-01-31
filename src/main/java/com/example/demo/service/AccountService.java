package com.example.demo.service;

import com.example.demo.dto.AccountResponse;
import com.example.demo.dto.CreateAccountRequest;
import com.example.demo.dto.TransferRequest;
import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.TransactionType;
import com.example.demo.entity.User;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountResponse createAccount(CreateAccountRequest request, User owner) {
        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .balance(request.getInitialDeposit())
                .owner(owner)
                .build();

        account = accountRepository.save(account);
        return mapToResponse(account);
    }

    public List<AccountResponse> getAccountsByOwner(Long ownerId) {
        return accountRepository.findByOwnerId(ownerId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AccountResponse getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        return mapToResponse(account);
    }

    @Transactional
    public void transfer(TransferRequest request) {
        if (request.getFromAccountNumber().equals(request.getToAccountNumber())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account fromAccount = accountRepository.findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        Account toAccount = accountRepository.findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Destination account not found"));

        // Lock accounts ordered by ID to prevent deadlocks
        Account firstLock, secondLock;
        if (fromAccount.getId() < toAccount.getId()) {
            firstLock = accountRepository.findByIdForUpdate(fromAccount.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
            secondLock = accountRepository.findByIdForUpdate(toAccount.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Destination account not found"));
        } else {
            secondLock = accountRepository.findByIdForUpdate(toAccount.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Destination account not found"));
            firstLock = accountRepository.findByIdForUpdate(fromAccount.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        }

        // Reassign after locking
        fromAccount = fromAccount.getId() < toAccount.getId() ? firstLock : secondLock;
        toAccount = fromAccount.getId() < toAccount.getId() ? secondLock : firstLock;

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction transaction = Transaction.builder()
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .amount(request.getAmount())
                .type(TransactionType.TRANSFER)
                .build();

        transactionRepository.save(transaction);
    }

    private String generateAccountNumber() {
        return "ACC" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }

    private AccountResponse mapToResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getOwner().getUsername(),
                account.getCreatedAt()
        );
    }
}
