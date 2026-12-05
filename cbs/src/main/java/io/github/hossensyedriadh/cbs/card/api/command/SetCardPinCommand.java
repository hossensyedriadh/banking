package io.github.hossensyedriadh.cbs.card.api.command;

import io.github.hossensyedriadh.cbs.card.api.validation.ValidCardPin;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.CreditCardNumber;

import java.io.Serial;
import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SetCardPinCommand implements Serializable {
    @Serial
    private static final long serialVersionUID = -744940414374640667L;

    @NotBlank
    @CreditCardNumber
    private String pan;

    @NotBlank
    @ValidCardPin
    private String pin;
}
