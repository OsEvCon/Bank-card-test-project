package com.example.bankcards.controller;

import com.example.bankcards.dto.TransactionDTO;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    // Перевод между своими картами
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<TransactionDTO> transferBetweenMyCards(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        TransactionDTO transaction = transferService.transferBetweenMyCards(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    // История моих транзакций
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Page<TransactionDTO>> getMyTransactions(
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        Page<TransactionDTO> transactions = transferService.getMyTransactions(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(transactions);
    }

    // Получить конкретную транзакцию
    @GetMapping("/{transactionId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<TransactionDTO> getTransaction(
            @PathVariable Long transactionId,
            @AuthenticationPrincipal UserDetails userDetails) {
        TransactionDTO transaction = transferService.getTransactionById(transactionId, userDetails.getUsername());
        return ResponseEntity.ok(transaction);
    }

    // Для админа: все транзакции
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<TransactionDTO>> getAllTransactions(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<TransactionDTO> transactions = transferService.getAllTransactions(pageable);
        return ResponseEntity.ok(transactions);
    }
}
