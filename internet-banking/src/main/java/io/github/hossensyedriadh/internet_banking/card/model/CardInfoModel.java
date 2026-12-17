package io.github.hossensyedriadh.internet_banking.card.model;

import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.CardNetwork;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.CardStatus;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.CardType;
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
public class CardInfoModel implements Serializable {
    @Serial
    private static final long serialVersionUID = -6614848320685072640L;

    private Long id;

    private Long accountId;

    private Long customerId;

    private String productName;

    private CardType cardType;

    private CardNetwork cardNetwork;

    private String cardHolderName;

    private String lastFour;

    private String expiry;

    private CardStatus status;

    private OffsetDateTime issuedAt;
}
