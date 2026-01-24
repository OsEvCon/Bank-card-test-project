package com.example.bankcards.service;

import com.example.bankcards.dto.TransactionDTO;
import com.example.bankcards.dto.TransferRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransferService {
    TransactionDTO transferBetweenMyCards(TransferRequest request, String username);
    Page<TransactionDTO> getMyTransactions(String username, Pageable pageable);

    // Для админа
    Page<TransactionDTO> getAllTransactions(Pageable pageable);
    TransactionDTO getTransactionById(Long transactionId, String username);
}
