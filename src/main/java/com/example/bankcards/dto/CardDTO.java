package com.example.bankcards.dto;

import com.example.bankcards.entity.Card;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CardDTO {
    private Long id;
    private String maskedCardNumber;  // только для отображения
    private String ownerName;

    @JsonFormat(pattern = "MM/yy")
    private LocalDate expiryDate;

    private Card.CardStatus status;
    private BigDecimal balance;
    private Long userId;

    // Для админа - полный номер (зашифрованный)
    private String encryptedCardNumber;
}
