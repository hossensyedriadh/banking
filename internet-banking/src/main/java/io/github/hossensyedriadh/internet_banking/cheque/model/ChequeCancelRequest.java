package io.github.hossensyedriadh.internet_banking.cheque.model;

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
public class ChequeCancelRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1238124621832520949L;

    @NotBlank
    @Size(max = 255)
    private String reason;
}
