package io.github.hossensyedriadh.internet_banking.card.service;

import io.github.hossensyedriadh.internet_banking.card.model.CardActivationRequest;
import io.github.hossensyedriadh.internet_banking.card.model.CardBlockRequest;
import io.github.hossensyedriadh.internet_banking.card.model.CardInfoModel;
import io.github.hossensyedriadh.internet_banking.card.model.CardPinChangeRequest;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.CardStatus;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Optional;

public interface CardService {
    List<CardInfoModel> fetchCards(@Nullable Long accountId, @Nullable CardStatus status);

    Optional<CardInfoModel> fetchCard(@NotNull Long cardId);

    CardInfoModel activate(@NotNull Long cardId, @NotNull @Valid CardActivationRequest activationRequest);

    void changePin(@NotNull Long cardId, @NotNull @Valid CardPinChangeRequest pinChangeRequest);

    CardInfoModel block(@NotNull Long cardId, @NotNull @Valid CardBlockRequest blockRequest);

    CardInfoModel unblock(@NotNull Long cardId);
}
