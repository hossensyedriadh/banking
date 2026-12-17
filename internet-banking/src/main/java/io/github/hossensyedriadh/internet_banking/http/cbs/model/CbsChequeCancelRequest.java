package io.github.hossensyedriadh.internet_banking.http.cbs.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class CbsChequeCancelRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = -1580919651893559945L;

    @NotNull
    private Long id;

    @NotBlank
    private String reason;
}
