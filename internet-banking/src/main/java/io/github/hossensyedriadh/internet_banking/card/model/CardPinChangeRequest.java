package io.github.hossensyedriadh.internet_banking.card.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.hossensyedriadh.internet_banking.card.validator.ValidCardPin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.CreditCardNumber;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CardPinChangeRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = -3458072623991499537L;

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
