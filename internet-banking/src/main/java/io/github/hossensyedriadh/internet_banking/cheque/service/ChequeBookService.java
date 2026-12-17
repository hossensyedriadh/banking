package io.github.hossensyedriadh.internet_banking.cheque.service;

import io.github.hossensyedriadh.internet_banking.cheque.model.ChequeBookModel;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.ChequeBookStatus;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.List;
import java.util.Optional;

public interface ChequeBookService {
    List<ChequeBookModel> getChequeBooks(@Nullable Long accountId, @Nullable ChequeBookStatus status);

    Optional<ChequeBookModel> getChequeBook(@Nonnull Long id);
}
