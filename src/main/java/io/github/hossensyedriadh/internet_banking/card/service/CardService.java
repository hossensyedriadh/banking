package io.github.hossensyedriadh.internet_banking.card.service;

import io.github.hossensyedriadh.internet_banking.card.model.CardInfoModel;

import java.util.List;
import java.util.Optional;

public interface CardService {
    List<CardInfoModel> fetchCards(Long accountId);

    Optional<CardInfoModel> fetchCard(Long cardId);
}
