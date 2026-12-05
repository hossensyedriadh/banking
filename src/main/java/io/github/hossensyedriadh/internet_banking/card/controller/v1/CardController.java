package io.github.hossensyedriadh.internet_banking.card.controller.v1;

import io.github.hossensyedriadh.internet_banking.card.model.CardActivationRequest;
import io.github.hossensyedriadh.internet_banking.card.model.CardBlockRequest;
import io.github.hossensyedriadh.internet_banking.card.model.CardInfoModel;
import io.github.hossensyedriadh.internet_banking.card.model.CardPinChangeRequest;
import io.github.hossensyedriadh.internet_banking.card.service.CardService;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.CardStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/api/v1/cards", produces = {MediaType.APPLICATION_JSON_VALUE})
public class CardController {
    private final CardService cardService;

    @Autowired
    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public ResponseEntity<List<CardInfoModel>> cards(@RequestParam(value = "accountId", required = false) Long accountId, @RequestParam(value = "status", required = false) CardStatus status) {
        List<CardInfoModel> cards = this.cardService.fetchCards(accountId, status);

        return ResponseEntity.ok(cards);
    }

    @GetMapping("/{cardId}")
    public ResponseEntity<CardInfoModel> card(@PathVariable("cardId") Long cardId) {
        Optional<CardInfoModel> card = this.cardService.fetchCard(cardId);

        return card.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping(value = "/{cardId}/activation", consumes = {MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<CardInfoModel> activate(@PathVariable("cardId") Long cardId, @RequestBody CardActivationRequest activationRequest) {
        CardInfoModel card = this.cardService.activate(cardId, activationRequest);

        return ResponseEntity.ok(card);
    }

    @PostMapping(value = "/{cardId}/pin", consumes = {MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<Void> pinChange(@PathVariable("cardId") Long cardId, @RequestBody CardPinChangeRequest pinChangeRequest) {
        this.cardService.changePin(cardId, pinChangeRequest);

        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{cardId}/block", consumes = {MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<CardInfoModel> block(@PathVariable("cardId") Long cardId, @RequestBody CardBlockRequest blockRequest) {
        CardInfoModel card = this.cardService.block(cardId, blockRequest);

        return ResponseEntity.ok(card);
    }

    @PostMapping(value = "/{cardId}/unblock")
    public ResponseEntity<CardInfoModel> unblock(@PathVariable("cardId") Long cardId) {
        CardInfoModel card = this.cardService.unblock(cardId);

        return ResponseEntity.ok(card);
    }
}
