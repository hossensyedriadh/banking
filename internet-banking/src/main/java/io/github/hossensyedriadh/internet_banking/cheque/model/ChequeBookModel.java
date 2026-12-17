package io.github.hossensyedriadh.internet_banking.cheque.model;

import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.ChequeBookStatus;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ChequeBookModel implements Serializable {
    @Serial
    private static final long serialVersionUID = 4922168464474115648L;

    private Long id;

    private Long accountId;

    private String bookNumber;

    private Long firstChequeNumber;

    private Long lastChequeNumber;

    private ChequeBookStatus status;

    private String productCode;

    private String productName;

    private Integer leafCount;

    private Integer validityDays;

    private OffsetDateTime issuedAt;
}
