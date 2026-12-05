package io.github.hossensyedriadh.internet_banking.http.cbs.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.hossensyedriadh.internet_banking.card.validator.ValidCardPin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.CreditCardNumber;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class CbsCardPinChangeRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = -4479587938448152618L;

    @NotNull
    @JsonProperty("card_id")
    private Long cardId;

    @NotBlank
    @CreditCardNumber
    private String pan;

    @NotBlank
    @Pattern(regexp = "^[0-9]+$", message = "Only digits (0-9) allowed")
    @Size(min = 4, max = 4, message = "Must be 4 digits long")
    @JsonProperty("current_pin")
    private String currentPin;

    @NotBlank
    @ValidCardPin
    @JsonProperty("new_pin")
    private String newPin;
}
