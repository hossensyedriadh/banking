package io.github.hossensyedriadh.internet_banking.cheque.service;

import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeBookModel;
import io.github.hossensyedriadh.internet_banking.exception.ResourceException;
import io.github.hossensyedriadh.internet_banking.http.cbs.CoreBankingSolutionService;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.ChequeBookStatus;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.CbsChequeBookResponse;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.CbsChequeProductResponse;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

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
class ChequeBookServiceImpl implements ChequeBookService {
    private final CoreBankingSolutionService coreBankingSolution;
    private final Executor taskExecutor;

    @Autowired
    public ChequeBookServiceImpl(CoreBankingSolutionService coreBankingSolutionService, @Qualifier("iBankingTaskExecutor") Executor taskExecutor) {
        this.coreBankingSolution = coreBankingSolutionService;
        this.taskExecutor = taskExecutor;
    }

    @Override
    public List<ChequeBookModel> getChequeBooks(@Nullable Long accountId, @Nullable ChequeBookStatus status) {
        List<CbsChequeBookResponse> books = this.coreBankingSolution.fetchChequeBooks(accountId);

        if (books == null) {
            return Collections.emptyList();
        }

        if (status != null) {
            books = books.stream().filter(book -> book.getStatus() == status).toList();
        }

        Map<Long, CompletableFuture<Optional<CbsChequeProductResponse>>> products = books.stream().map(CbsChequeBookResponse::getChequeProductId).distinct()
                .collect(Collectors.toMap(Function.identity(), productId -> CompletableFuture.supplyAsync(() -> this.coreBankingSolution.fetchChequeProductInfo(productId), this.taskExecutor)
                        .handle((product, exception) -> {
                            if (exception != null) {
                                log.error("Failed to retrieve cheque product with ID: {}", productId, exception);
                                return Optional.empty();
                            }

                            return product;
                        })));

        CompletableFuture.allOf(products.values().toArray(CompletableFuture[]::new)).join();

        return books.stream().flatMap(book -> products.get(book.getChequeProductId()).join()
                        .map(product -> this.prepareChequeBook(book, product)).stream())
                .toList();
    }

    @Override
    public Optional<ChequeBookModel> getChequeBook(@Nonnull Long id) {
        Optional<CbsChequeBookResponse> book = this.coreBankingSolution.fetchChequeBook(id);

        if (book.isEmpty()) {
            log.warn("Cheque book not found with ID: {}", id);
            throw new ResourceException("Cheque book not found", HttpStatus.NOT_FOUND);
        }

        return Optional.of(this.prepareChequeBook(book.get()));
    }

    private ChequeBookModel prepareChequeBook(CbsChequeBookResponse chequeBook) {
        CbsChequeProductResponse productResponse = this.coreBankingSolution.fetchChequeProductInfo(chequeBook.getChequeProductId()).orElseThrow(() -> {
            log.warn("Cheque product not found with ID: {}", chequeBook.getChequeProductId());
            return new ResourceException("Cheque product not found", HttpStatus.NOT_FOUND);
        });

        return this.prepareChequeBook(chequeBook, productResponse);
    }

    private ChequeBookModel prepareChequeBook(CbsChequeBookResponse chequeBook, CbsChequeProductResponse product) {
        ChequeBookModel model = new ChequeBookModel();
        model.setId(chequeBook.getId());
        model.setAccountId(chequeBook.getAccountId());
        model.setBookNumber(chequeBook.getBookNumber());
        model.setFirstChequeNumber(chequeBook.getFirstChequeNumber());
        model.setLastChequeNumber(chequeBook.getLastChequeNumber());
        model.setStatus(chequeBook.getStatus());
        model.setIssuedAt(chequeBook.getIssuedAt());
        model.setProductCode(product.getProductCode());
        model.setProductName(product.getProductName());
        model.setLeafCount(product.getLeafCount());
        model.setValidityDays(product.getValidityDays());

        return model;
    }
}
