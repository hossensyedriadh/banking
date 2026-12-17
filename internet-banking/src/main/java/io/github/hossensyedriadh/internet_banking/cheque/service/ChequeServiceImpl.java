package io.github.hossensyedriadh.internet_banking.cheque.service;

import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeBookModel;
import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeCancelRequest;
import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeModel;
import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeStopRequest;
import io.github.hossensyedriadh.internet_banking.exception.CoreBankingException;
import io.github.hossensyedriadh.internet_banking.exception.ResourceException;
import io.github.hossensyedriadh.internet_banking.http.cbs.CoreBankingSolutionService;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.ChequeStatus;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.CbsChequeCancelRequest;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.CbsChequeResponse;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.CbsChequeStopRequest;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;

@Log4j2
@Service
public class ChequeServiceImpl implements ChequeService {
    private final CoreBankingSolutionService coreBankingSolution;
    private final ChequeBookService chequeBookService;
    private final Executor taskExecutor;

    @Autowired
    public ChequeServiceImpl(CoreBankingSolutionService coreBankingSolution, ChequeBookService chequeBookService,
                             @Qualifier("iBankingTaskExecutor") Executor taskExecutor) {
        this.coreBankingSolution = coreBankingSolution;
        this.chequeBookService = chequeBookService;
        this.taskExecutor = taskExecutor;
    }

    @Override
    public List<ChequeModel> getCheques(@Nonnull Long chequeBookId, @Nullable ChequeStatus status) {
        List<CbsChequeResponse> cheques = this.coreBankingSolution.fetchCheques(chequeBookId);

        if (status != null) {
            cheques = cheques.stream().filter(cheque -> cheque.getStatus() == status).toList();
        }

        Map<Long, CompletableFuture<Optional<ChequeBookModel>>> chequeBooks = cheques.stream().map(CbsChequeResponse::getChequeBookId).distinct()
                .collect(Collectors.toMap(Function.identity(), bookId -> CompletableFuture.supplyAsync(() -> this.chequeBookService.getChequeBook(bookId), this.taskExecutor)
                        .handle((book, exception) -> {
                            if (exception != null) {
                                log.error("Failed to retrieve cheque book [ID: {}]", bookId, exception);
                                return Optional.empty();
                            }

                            return book;
                        })));

        CompletableFuture.allOf(chequeBooks.values().toArray(CompletableFuture[]::new)).join();

        return cheques.stream().flatMap(cheque -> chequeBooks.get(cheque.getChequeBookId()).join()
                        .map(book -> this.prepareCheque(cheque, book)).stream())
                .toList();
    }

    @Override
    public Optional<ChequeModel> getCheque(@Nonnull Long id) {
        Optional<CbsChequeResponse> cheque = this.coreBankingSolution.fetchCheque(id);

        if (cheque.isEmpty()) {
            log.warn("Cheque not found with ID: {}", id);
            throw new ResourceException("Cheque not found", HttpStatus.NOT_FOUND);
        }

        return Optional.of(this.prepareCheque(cheque.get()));
    }

    @Override
    public Optional<ChequeModel> getChequeByNumber(@Nonnull Long chequeNumber) {
        Optional<CbsChequeResponse> cheque = this.coreBankingSolution.fetchChequeByNumber(chequeNumber);

        if (cheque.isEmpty()) {
            log.warn("Cheque not found with Number: {}", chequeNumber);
            throw new ResourceException("Cheque not found", HttpStatus.NOT_FOUND);
        }

        return Optional.of(this.prepareCheque(cheque.get()));
    }

    @Override
    public void stopCheque(@Nonnull Long id, @Nonnull @Valid ChequeStopRequest request) {
        CbsChequeStopRequest cbsRequest = new CbsChequeStopRequest();
        cbsRequest.setId(id);
        cbsRequest.setReason(request.getReason());

        try {
            this.coreBankingSolution.stopCheque(cbsRequest);

            log.info("Cheque [ID: {}] stopped successfully", id);
        } catch (CoreBankingException e) {
            log.warn("Cheque [ID: {}] stop failed", id, e);
            throw new ResourceException("Failed to stop cheque", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public void cancelCheque(@Nonnull Long id, @Nonnull @Valid ChequeCancelRequest request) {
        CbsChequeCancelRequest cbsRequest = new CbsChequeCancelRequest();
        cbsRequest.setId(id);
        cbsRequest.setReason(request.getReason());

        try {
            this.coreBankingSolution.cancelCheque(cbsRequest);

            log.info("Cheque [ID: {}] cancelled successfully", id);
        } catch (CoreBankingException e) {
            log.warn("Cheque [ID: {}] cancellation failed", id, e);
            throw new ResourceException("Failed to cancel cheque", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private ChequeModel prepareCheque(CbsChequeResponse cheque) {
        ChequeBookModel chequeBookModel = this.chequeBookService.getChequeBook(cheque.getChequeBookId()).orElseThrow(() -> {
            log.warn("Cheque book not found with ID: {}", cheque.getChequeBookId());
            return new ResourceException("Cheque book not found", HttpStatus.NOT_FOUND);
        });

        return this.prepareCheque(cheque, chequeBookModel);
    }

    private ChequeModel prepareCheque(CbsChequeResponse cbsChequeResponse, ChequeBookModel chequeBookModel) {
        ChequeModel model = new ChequeModel();
        model.setId(cbsChequeResponse.getId());
        model.setChequeBook(chequeBookModel);
        model.setAccountId(cbsChequeResponse.getAccountId());
        model.setChequeNumber(cbsChequeResponse.getChequeNumber());
        model.setStatus(cbsChequeResponse.getStatus());
        model.setIssuedAt(cbsChequeResponse.getIssuedAt());
        model.setExpiryDate(cbsChequeResponse.getExpiryDate());
        model.setPresentedAt(cbsChequeResponse.getPresentedAt());
        model.setPaidAt(cbsChequeResponse.getPaidAt());
        model.setBouncedAt(cbsChequeResponse.getBouncedAt());
        model.setStoppedAt(cbsChequeResponse.getStoppedAt());
        model.setCancelledAt(cbsChequeResponse.getCancelledAt());

        return model;
    }
}
