package io.github.hossensyedriadh.internet_banking.http.cbs.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.hossensyedriadh.internet_banking.card.validator.ValidCardPin;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.CreditCardNumber;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Getter
@Setter
public class CbsCardActivationRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = -4780064157710709891L;

    @NotNull
    @JsonProperty("card_id")
    private Long cardId;

    @NotBlank
    @CreditCardNumber
    @Pattern(regexp = "^[0-9]+$", message = "Only digits (0-9) allowed")
    @Size(min = 15, max = 16)
    @JsonProperty("card_number")
    private String cardNumber;

    @NotNull
    @FutureOrPresent
    @JsonProperty("expiry_date")
    private LocalDate expiryDate;

    @ValidCardPin
    @NotBlank
    @JsonProperty("card_pin")
    private String cardPin;
}
