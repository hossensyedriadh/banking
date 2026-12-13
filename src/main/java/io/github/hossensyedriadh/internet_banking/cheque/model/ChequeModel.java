package io.github.hossensyedriadh.internet_banking.cheque.model;

import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.ChequeStatus;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ChequeModel implements Serializable {
    @Serial
    private static final long serialVersionUID = -6394026710080602773L;

    private Long id;

    private ChequeBookModel chequeBook;

    private Long accountId;

    private Long chequeNumber;

    private ChequeStatus status;

    private OffsetDateTime issuedAt;

    private LocalDate expiryDate;

    private OffsetDateTime presentedAt;

    private OffsetDateTime paidAt;

    private OffsetDateTime bouncedAt;

    private OffsetDateTime stoppedAt;

    private OffsetDateTime cancelledAt;
}
