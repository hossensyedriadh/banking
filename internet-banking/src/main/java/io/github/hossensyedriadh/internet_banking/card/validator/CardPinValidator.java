package io.github.hossensyedriadh.internet_banking.card.validator;

import io.github.hossensyedriadh.internet_banking.util.CardPinUtil;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

class CardPinValidator implements ConstraintValidator<ValidCardPin, String> {
    @Override
    public boolean isValid(String pin, ConstraintValidatorContext context) {
        return CardPinUtil.isValidCardPin(pin);
    }
}
