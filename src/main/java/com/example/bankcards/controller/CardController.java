package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.service.CardService;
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

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    // === ADMIN ENDPOINTS ===

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardDTO> createCard(
            @Valid @RequestBody CreateCardRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.createCard(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<CardDTO>> getAllCards(
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        Page<CardDTO> cards = cardService.getAllCards(pageable, userDetails.getUsername());
        return ResponseEntity.ok(cards);
    }

    @PostMapping("/{cardId}/block")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardDTO> blockCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.blockCard(cardId, userDetails.getUsername());
        return ResponseEntity.ok(card);
    }

    @PostMapping("/{cardId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardDTO> activateCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.activateCard(cardId, userDetails.getUsername());
        return ResponseEntity.ok(card);
    }

    @DeleteMapping("/{cardId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        cardService.deleteCard(cardId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    // === USER ENDPOINTS ===

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Page<CardDTO>> getMyCards(
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        Page<CardDTO> cards = cardService.getUserCards(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/{cardId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<CardDTO> getCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.getCardById(cardId, userDetails.getUsername());
        return ResponseEntity.ok(card);
    }

    @PostMapping("/{cardId}/request-block")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CardDTO> requestBlockCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CardDTO card = cardService.requestBlockCard(cardId, userDetails.getUsername());
        return ResponseEntity.ok(card);
    }
}
