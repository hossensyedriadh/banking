package io.github.hossensyedriadh.internet_banking.card.model;

import io.github.hossensyedriadh.internet_banking.card.enumerator.CardBlockReason;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CardBlockRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = -3644527133365990335L;

    @Size(max = 255)
    @NotBlank
    private CardBlockReason reason;
}
