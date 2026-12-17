package io.github.hossensyedriadh.internet_banking.http.cbs.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.hossensyedriadh.internet_banking.http.cbs.enumerator.ChequeProductStatus;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class CbsChequeProductResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 2017137912440283759L;

    private Long id;

    @JsonProperty("product_code")
    private String productCode;

    @JsonProperty("product_name")
    private String productName;

    @JsonProperty("leaf_count")
    private Integer leafCount;

    @JsonProperty("validity_days")
    private Integer validityDays;

    @JsonProperty("issuance_fee")
    private BigDecimal issuanceFee;

    private ChequeProductStatus status;
}
