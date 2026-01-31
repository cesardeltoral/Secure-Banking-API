package com.example.demo.service;

import com.example.demo.dto.TransactionResponse;
import com.example.demo.entity.Account;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public List<TransactionResponse> getTransactionHistory(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));

        return transactionRepository
                .findByFromAccountIdOrToAccountIdOrderByTimestampDesc(account.getId(), account.getId())
                .stream()
                .map(tx -> new TransactionResponse(
                        tx.getId(),
                        tx.getFromAccount() != null ? tx.getFromAccount().getAccountNumber() : null,
                        tx.getToAccount() != null ? tx.getToAccount().getAccountNumber() : null,
                        tx.getAmount(),
                        tx.getType(),
                        tx.getTimestamp()
                ))
                .toList();
    }
}
