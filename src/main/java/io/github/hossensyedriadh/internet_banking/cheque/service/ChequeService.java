package io.github.hossensyedriadh.internet_banking.cheque.service;

import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeCancelRequest;
import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeModel;
import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeStopRequest;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.ChequeStatus;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

public interface ChequeService {
    List<ChequeModel> getCheques(@Nonnull Long chequeBookId, @Nullable ChequeStatus status);

    Optional<ChequeModel> getCheque(@Nonnull Long id);

    Optional<ChequeModel> getChequeByNumber(@Nonnull Long chequeNumber);

    void stopCheque(@Nonnull Long id, @Nonnull @Valid ChequeStopRequest request);

    void cancelCheque(@Nonnull Long id, @Nonnull @Valid ChequeCancelRequest request);
}
