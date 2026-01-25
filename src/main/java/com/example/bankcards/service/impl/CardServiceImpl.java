package com.example.bankcards.service.impl;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    @Value("${app.encryption.aes-key}")
    private String AES_KEY;

    @Override
    @Transactional
    public CardDTO createCard(CreateCardRequest request, String currentUsername) {
        // Проверка существования пользователя
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Проверка уникальности номера карты
        if (cardRepository.findByCardNumber(encryptCardNumber(request.getCardNumber())).isPresent()) {
            throw new RuntimeException("Card number already exists");
        }

        // Создание карты
        Card card = new Card();
        card.setCardNumber(encryptCardNumber(request.getCardNumber()));
        card.setOwnerName(request.getOwnerName());
        card.setExpiryDate(request.getExpiryDate());
        card.setStatus(Card.CardStatus.ACTIVE);
        card.setBalance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO);
        card.setUser(user);

        Card savedCard = cardRepository.save(card);
        return convertToDTO(savedCard, false);
    }

    @Override
    public CardDTO getCardById(Long cardId, String currentUsername) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        // Проверка прав доступа
        checkAccess(card, currentUsername);

        return convertToDTO(card, true);
    }

    @Override
    public Page<CardDTO> getUserCards(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Page<Card> cards = cardRepository.findByUserId(user.getId(), pageable);
        return cards.map(card -> convertToDTO(card, false));
    }

    @Override
    public CardDTO blockCard(Long cardId, String adminUsername) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!admin.getRoles().contains("ADMIN")) {
            throw new RuntimeException("Only admin can block card");
        }

        if (card.getStatus().equals(Card.CardStatus.BLOCKED)) {
            throw new RuntimeException("Card already blocked");
        }

        card.setStatus(Card.CardStatus.BLOCKED);
        cardRepository.save(card);

        return convertToDTO(card, true);
    }

    @Override
    public CardDTO activateCard(Long cardId, String adminUsername) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!admin.getRoles().contains("ADMIN")) {
            throw new RuntimeException("Only admin can activate card");
        }

        if (card.getStatus().equals(Card.CardStatus.ACTIVE)) {
            throw new RuntimeException("Card already active");
        }
        card.setStatus(Card.CardStatus.ACTIVE);
        cardRepository.save(card);

        return convertToDTO(card, true);
    }

    @Override
    public void deleteCard(Long cardId, String adminUsername) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!admin.getRoles().contains("ADMIN")) {
            throw new RuntimeException("Only admin can delete card");
        }

        cardRepository.delete(card);
    }

    @Override
    public CardDTO requestBlockCard(Long cardId, String currentUsername) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getRoles().contains("USER")) {
            throw new RuntimeException("Only user can request a card block.");
        }

        if (card.getStatus().equals(Card.CardStatus.BLOCKED) ||
            card.getStatus().equals(Card.CardStatus.PENDING_BLOCK)) {
            throw new RuntimeException("Card already blocked");
        }

        card.setStatus(Card.CardStatus.PENDING_BLOCK);
        cardRepository.save(card);

        return convertToDTO(card, true);
    }

    @Override
    public Page<CardDTO> getAllCards(Pageable pageable, String adminUsername) {
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!admin.getRoles().contains("ADMIN")) {
            throw new RuntimeException("Only admin can see all cards.");
        }

        return cardRepository.findAll(pageable).map(card -> convertToDTO(card, false));
    }

    // Вспомогательные методы
    private String encryptCardNumber(String cardNumber) {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            SecretKeySpec key = new SecretKeySpec(AES_KEY.getBytes(), "AES");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encrypted = cipher.doFinal(cardNumber.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Error encrypting card number", e);
        }
    }

    private String maskCardNumber(String encryptedCardNumber) {

        try {
            Cipher cipher = Cipher.getInstance("AES");
            SecretKeySpec key = new SecretKeySpec(AES_KEY.getBytes(), "AES");
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedCardNumber));
            String cardNumber = new String(decrypted);
            return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
        } catch (Exception e) {
            return "**** **** **** ****";
        }
    }

    private CardDTO convertToDTO(Card card, boolean includeEncrypted) {
        CardDTO dto = new CardDTO();
        dto.setId(card.getId());
        dto.setMaskedCardNumber(maskCardNumber(card.getCardNumber()));
        dto.setOwnerName(card.getOwnerName());
        dto.setExpiryDate(card.getExpiryDate());
        dto.setStatus(card.getStatus());
        dto.setBalance(card.getBalance());
        dto.setUserId(card.getUser().getId());

        if (includeEncrypted) {
            dto.setEncryptedCardNumber(card.getCardNumber());
        }

        return dto;
    }

    private void checkAccess(Card card, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Админ имеет доступ ко всем картам
        if (user.getRoles().contains("ADMIN")) {
            return;
        }

        // Пользователь имеет доступ только к своим картам
        if (!card.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }
    }

    @Scheduled(cron = "0 0 0 * * ?")  // Каждый день в полночь
    @Transactional
    public void checkExpiredCards() {
        List<Card> activeCards = cardRepository.findByStatus(Card.CardStatus.ACTIVE);
        LocalDate today = LocalDate.now();

        for (Card card : activeCards) {
            if (card.getExpiryDate().isBefore(today)) {
                card.setStatus(Card.CardStatus.EXPIRED);
                cardRepository.save(card);
            }
        }
    }
}