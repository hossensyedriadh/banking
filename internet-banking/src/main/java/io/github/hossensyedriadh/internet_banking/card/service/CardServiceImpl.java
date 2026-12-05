
package io.github.hossensyedriadh.internet_banking.card.service;

import io.github.hossensyedriadh.internet_banking.card.model.CardInfoModel;
import io.github.hossensyedriadh.internet_banking.exception.ResourceException;
import io.github.hossensyedriadh.internet_banking.http.cbs.CoreBankingSolutionService;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.CbsCardInfoResponse;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.CbsCardProductResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executor;

@Log4j2
@Service
class CardServiceImpl implements CardService {
    private final CoreBankingSolutionService coreBankingSolution;
    private final Executor taskExecutor;

    @Autowired
    public CardServiceImpl(CoreBankingSolutionService coreBankingSolution, @Qualifier("iBankingTaskExecutor") Executor taskExecutor) {
        this.coreBankingSolution = coreBankingSolution;
        this.taskExecutor = taskExecutor;
    }

    @Override
    public List<CardInfoModel> fetchCards(Long accountId) {
        List<CbsCardInfoResponse> cards = this.coreBankingSolution.fetchCardList(accountId);

        ConcurrentMap<Long, CompletableFuture<Optional<CbsCardProductResponse>>> products = new ConcurrentHashMap<>();

        List<CompletableFuture<CardInfoModel>> futures = cards.stream().map(card -> CompletableFuture.supplyAsync(
                () -> this.prepareCardInfo(card, products),
                this.taskExecutor)).toList();

        return futures.stream().map(CompletableFuture::join).toList();
    }

    @Override
    public Optional<CardInfoModel> fetchCard(Long cardId) {
        Optional<CbsCardInfoResponse> card = this.coreBankingSolution.fetchCard(cardId);

        if (card.isEmpty()) {
            log.warn("Card not found with ID: {}", cardId);
            throw new ResourceException("Card not found", HttpStatus.NOT_FOUND);
        }

        return Optional.of(this.prepareCardInfo(card.get(), new ConcurrentHashMap<>()));
    }

    private CardInfoModel prepareCardInfo(CbsCardInfoResponse cardInfoResponse, ConcurrentMap<Long, CompletableFuture<Optional<CbsCardProductResponse>>> products) {
        CompletableFuture<Optional<CbsCardProductResponse>> productFuture = products.computeIfAbsent(cardInfoResponse.getCardProductId(),
                productId -> CompletableFuture.supplyAsync(
                        () -> this.coreBankingSolution.fetchCardProductInfo(productId),
                        this.taskExecutor)
        );

        CbsCardProductResponse productResponse = productFuture.join().orElseThrow(() -> {
            log.warn("Card product not found with ID: {}", cardInfoResponse.getCardProductId());
            return new ResourceException("Card product not found", HttpStatus.NOT_FOUND);
        });

        CardInfoModel model = new CardInfoModel();
        model.setId(cardInfoResponse.getId());
        model.setAccountId(cardInfoResponse.getAccountId());
        model.setProductName(productResponse.getProductName());
        model.setCardNetwork(productResponse.getCardNetwork());
        model.setCardType(productResponse.getCardType());
        model.setLastFour(cardInfoResponse.getLastFour());
        model.setExpiryDate(cardInfoResponse.getExpiryDate());
        model.setStatus(cardInfoResponse.getStatus());
        model.setIssuedAt(cardInfoResponse.getIssuedAt());

        return model;
    }
}
