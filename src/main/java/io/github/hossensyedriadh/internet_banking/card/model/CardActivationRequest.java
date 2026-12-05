package io.github.hossensyedriadh.internet_banking.card.model;

import io.github.hossensyedriadh.internet_banking.card.validator.ValidCardPin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.CreditCardNumber;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CardActivationRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = -4938069205521398238L;
    
    @NotBlank
    @CreditCardNumber
    private String cardNumber;

    @NotNull
    @Future
    private LocalDate expiry;

    @ValidCardPin
    @NotBlank
    private String pin;
}
