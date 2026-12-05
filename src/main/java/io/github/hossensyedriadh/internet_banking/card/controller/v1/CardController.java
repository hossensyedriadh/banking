package io.github.hossensyedriadh.internet_banking.card.controller.v1;

import io.github.hossensyedriadh.internet_banking.card.model.CardInfoModel;
import io.github.hossensyedriadh.internet_banking.card.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<CardInfoModel>> cards(@PathVariable("accountId") Long accountId) {
        List<CardInfoModel> cards = this.cardService.fetchCards(accountId);

        return ResponseEntity.ok(cards);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CardInfoModel> card(@PathVariable("id") Long cardId) {
        Optional<CardInfoModel> card = this.cardService.fetchCard(cardId);

        return card.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }
}
