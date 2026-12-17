
package io.github.hossensyedriadh.internet_banking.card.service;

import io.github.hossensyedriadh.internet_banking.card.model.CardActivationRequest;
import io.github.hossensyedriadh.internet_banking.card.model.CardBlockRequest;
import io.github.hossensyedriadh.internet_banking.card.model.CardInfoModel;
import io.github.hossensyedriadh.internet_banking.card.model.CardPinChangeRequest;
import io.github.hossensyedriadh.internet_banking.customer.model.PrincipalIdentityModel;
import io.github.hossensyedriadh.internet_banking.customer.service.CustomerIdentityService;
import io.github.hossensyedriadh.internet_banking.exception.CoreBankingException;
import io.github.hossensyedriadh.internet_banking.exception.ResourceException;
import io.github.hossensyedriadh.internet_banking.http.cbs.CoreBankingSolutionService;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.CardStatus;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;

@Log4j2
@Service
class CardServiceImpl implements CardService {
    private final CoreBankingSolutionService coreBankingSolution;
    private final CustomerIdentityService customerIdentityService;
    private final Executor taskExecutor;

    @Autowired
    public CardServiceImpl(CoreBankingSolutionService coreBankingSolution, CustomerIdentityService customerIdentityService,
                           @Qualifier("iBankingTaskExecutor") Executor taskExecutor) {
        this.coreBankingSolution = coreBankingSolution;
        this.customerIdentityService = customerIdentityService;
        this.taskExecutor = taskExecutor;
    }

    @Override
    public List<CardInfoModel> fetchCards(Long accountId, CardStatus status) {
        List<CbsCardInfoResponse> cards = this.coreBankingSolution.fetchCardList(accountId);

        if (cards == null) {
            return Collections.emptyList();
        }

        if (status != null) {
            cards = cards.stream().filter(card -> card.getStatus() == status).toList();
        }

        Map<Long, CompletableFuture<Optional<CbsCardProductResponse>>> products = cards.stream().map(CbsCardInfoResponse::getCardProductId).distinct()
                .collect(Collectors.toMap(Function.identity(), productId -> CompletableFuture.supplyAsync(() -> this.coreBankingSolution.fetchCardProductInfo(productId), this.taskExecutor)
                        .handle((product, exception) -> {
                            if (exception != null) {
                                log.error("Failed to fetch card product with ID: {}", productId, exception);
                                return Optional.empty();
                            }

                            return product;
                        })));

        CompletableFuture.allOf(products.values().toArray(CompletableFuture<?>[]::new)).join();

        return cards.stream().flatMap(card -> products.get(card.getCardProductId()).join()
                        .map(product -> this.prepareCardInfo(card, product)).stream())
                .toList();
    }

    @Override
    public Optional<CardInfoModel> fetchCard(Long cardId) {
        Optional<CbsCardInfoResponse> card = this.coreBankingSolution.fetchCard(cardId);

        if (card.isEmpty()) {
            log.warn("Card not found with ID: {}", cardId);
            throw new ResourceException("Card not found", HttpStatus.NOT_FOUND);
        }

        return Optional.of(this.prepareCardInfo(card.get()));
    }

    @Override
    public CardInfoModel activate(@NotNull Long cardId, @NotNull @Valid CardActivationRequest activationRequest) {
        CbsCardActivationRequest cbsRequest = new CbsCardActivationRequest();
        cbsRequest.setCardId(cardId);
        cbsRequest.setCardNumber(activationRequest.getCardNumber());
        cbsRequest.setExpiryDate(activationRequest.getExpiry());
        cbsRequest.setCardPin(activationRequest.getPin());

        try {
            CbsCardInfoResponse response = this.coreBankingSolution.activateCard(cbsRequest);

            CardInfoModel model = this.prepareCardInfo(response);

            log.info("Card [ID: {}] activation successful", cardId);

            return model;
        } catch (CoreBankingException e) {
            log.warn("Card [ID: {}] activation failed", cardId, e);
            throw new ResourceException("Card activation failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public void changePin(@NotNull Long cardId, @NotNull @Valid CardPinChangeRequest pinChangeRequest) {
        CbsCardPinChangeRequest cbsRequest = new CbsCardPinChangeRequest();
        cbsRequest.setCardId(cardId);
        cbsRequest.setPan(pinChangeRequest.getPan());
        cbsRequest.setCurrentPin(pinChangeRequest.getCurrentPin());
        cbsRequest.setNewPin(pinChangeRequest.getNewPin());

        try {
            this.coreBankingSolution.changeCardPin(cbsRequest);

            log.info("Card [ID: {}] pin change successful", cardId);
        } catch (CoreBankingException e) {
            log.warn("Card [ID: {}] pin change failed", cardId, e);
            throw new ResourceException("Card pin change failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CardInfoModel block(@NotNull Long cardId, @NotNull @Valid CardBlockRequest blockRequest) {
        CbsCardBlockRequest cbsRequest = new CbsCardBlockRequest();
        cbsRequest.setCardId(cardId);
        cbsRequest.setReason(blockRequest.getReason().getText());

        try {
            CbsCardInfoResponse response = this.coreBankingSolution.blockCard(cbsRequest);

            CardInfoModel model = this.prepareCardInfo(response);

            log.info("Card [ID: {}] blocked successfully", cardId);

            return model;
        } catch (CoreBankingException e) {
            log.warn("Card [ID: {}] block failed", cardId, e);
            throw new ResourceException("Failed to block card", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CardInfoModel unblock(@NotNull Long cardId) {
        CbsCardUnblockRequest cbsRequest = new CbsCardUnblockRequest();
        cbsRequest.setCardId(cardId);
        cbsRequest.setReason("Customer initiated from Internet Banking channel");

        try {
            CbsCardInfoResponse response = this.coreBankingSolution.unblockCard(cbsRequest);

            CardInfoModel model = this.prepareCardInfo(response);

            log.info("Card [ID: {}] unblocked successfully", cardId);

            return model;
        } catch (CoreBankingException e) {
            log.warn("Card [ID: {}] unblock failed", cardId, e);
            throw new ResourceException("Failed to unblock card", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private CardInfoModel prepareCardInfo(CbsCardInfoResponse card) {
        CbsCardProductResponse product = this.coreBankingSolution.fetchCardProductInfo(card.getCardProductId()).orElseThrow(() -> {
            log.warn("Card product not found with ID: {}", card.getCardProductId());
            return new ResourceException("Card product not found", HttpStatus.NOT_FOUND);
        });

        return this.prepareCardInfo(card, product);
    }

    private CardInfoModel prepareCardInfo(CbsCardInfoResponse card, CbsCardProductResponse product) {
        PrincipalIdentityModel identityModel = this.customerIdentityService.getPrincipal();

        CardInfoModel model = new CardInfoModel();
        model.setId(card.getId());
        model.setAccountId(card.getAccountId());
        model.setCustomerId(card.getCustomerId());
        model.setProductName(product.getProductName());
        model.setCardNetwork(product.getCardNetwork());
        model.setCardType(product.getCardType());
        model.setCardHolderName(identityModel.getName());
        model.setLastFour(card.getLastFour());
        model.setExpiry(card.getExpiryDate().format(DateTimeFormatter.ofPattern("MM/yy")));
        model.setStatus(card.getStatus());
        model.setIssuedAt(card.getIssuedAt());

        return model;
    }
}
