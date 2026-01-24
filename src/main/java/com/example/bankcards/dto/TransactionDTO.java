package com.example.bankcards.dto;

import com.example.bankcards.entity.Transaction.TransactionStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionDTO {
    private Long id;
    private Long fromCardId;
    private Long toCardId;
    private String fromCardMask;
    private String toCardMask;
    private BigDecimal amount;
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    private TransactionStatus status;
}
