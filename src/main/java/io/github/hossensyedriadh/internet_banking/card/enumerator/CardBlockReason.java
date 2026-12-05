package io.github.hossensyedriadh.internet_banking.card.enumerator;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum CardBlockReason {
    COMPROMISED("Card details compromised"),
    LOST("Card lost or misplaced"),
    STOLEN("Card stolen"),
    UNEXPECTED_USAGE("Unexpected card usage"),
    SUSPICIOUS_ACTIVITY("Suspicious transaction activity"),
    PERSONAL_SECURITY("Personal security reasons"),
    NOT_IN_USE("Card temporarily not in use");

    private final String text;
}
