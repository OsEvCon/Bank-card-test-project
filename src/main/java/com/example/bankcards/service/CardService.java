package com.example.bankcards.service;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.dto.CreateCardRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CardService {
    CardDTO createCard(CreateCardRequest request, String currentUsername);
    CardDTO getCardById(Long cardId, String currentUsername);
    Page<CardDTO> getUserCards(String username, Pageable pageable);
    CardDTO blockCard(Long cardId, String currentUsername);
    CardDTO activateCard(Long cardId, String currentUsername);
    void deleteCard(Long cardId, String currentUsername);
    CardDTO requestBlockCard(Long cardId, String currentUsername);

    // Для админа
    Page<CardDTO> getAllCards(Pageable pageable,  String currentUsername);
}
