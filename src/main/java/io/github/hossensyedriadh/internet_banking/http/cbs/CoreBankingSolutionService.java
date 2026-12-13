package io.github.hossensyedriadh.internet_banking.http.cbs;

import io.github.hossensyedriadh.internet_banking.customer.model.PrincipalIdentityModel;
import io.github.hossensyedriadh.internet_banking.customer.service.CustomerIdentityService;
import io.github.hossensyedriadh.internet_banking.exception.CoreBankingCommunicationException;
import io.github.hossensyedriadh.internet_banking.exception.CoreBankingException;
import io.github.hossensyedriadh.internet_banking.exception.CoreBankingTransactionNotFoundException;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.*;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Log4j2
@Service
public class CoreBankingSolutionService {
    private final RestClient restClient;
    private final CustomerIdentityService customerIdentityService;

    @Autowired
    public CoreBankingSolutionService(@Qualifier("gatewayRestClient") RestClient restClient, CustomerIdentityService customerIdentityService) {
        this.restClient = restClient;
        this.customerIdentityService = customerIdentityService;
    }

    public List<CbsAccountResponse> fetchBankAccounts() {
        PrincipalIdentityModel principalIdentity = this.customerIdentityService.getPrincipal();
        Long cbsCustomerId = principalIdentity.getCustomerIdentity().getCbsCustomerId();

        try {
            return this.restClient.get().uri(uriBuilder -> uriBuilder.path("/accounts/customer/{customerId}/list")
                            .build(cbsCustomerId))
                    .retrieve().body(new ParameterizedTypeReference<>() {
                    });
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch bank account mappings of CBS Customer [ID: {}]", e.getStatusCode().value(), cbsCustomerId, e);
            throw new CoreBankingException("Failed to fetch bank accounts", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for bank account mappings of CBS Customer [ID: {}]", cbsCustomerId, e);
            throw new CoreBankingCommunicationException("Failed to fetch bank accounts", e);
        }
    }

    public Optional<CbsAccountResponse> fetchAccountInfo(@NonNull Long accountId) {
        try {
            CbsAccountResponse response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/accounts/{id}")
                            .build(accountId))
                    .retrieve().body(CbsAccountResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Account [ID: {}] information", e.getStatusCode().value(), accountId, e);
            throw new CoreBankingException("Failed to fetch account information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Account [ID: {}] information fetch", accountId, e);
            throw new CoreBankingCommunicationException("Failed to fetch account information", e);
        }
    }

    public Optional<CbsAccountResponse> fetchAccountInfo(@NonNull String accountNumber) {
        try {
            CbsAccountResponse response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/accounts/account-number/{number}")
                            .build(accountNumber))
                    .retrieve().body(CbsAccountResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Account [Account Number: {}] information", e.getStatusCode().value(), accountNumber, e);
            throw new CoreBankingException("Failed to fetch account information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Account [Account Number: {}] information fetch", accountNumber, e);
            throw new CoreBankingCommunicationException("Failed to fetch account information", e);
        }
    }

    public Optional<CbsAccountBalanceResponse> fetchAccountBalance(@NonNull Long accountId) {
        try {
            CbsAccountBalanceResponse balanceResponse = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/accounts/{accountId}/balance")
                            .build(accountId))
                    .retrieve().body(CbsAccountBalanceResponse.class);

            return Optional.ofNullable(balanceResponse);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Account Balance [Account ID: {}] information", e.getStatusCode().value(), accountId, e);
            throw new CoreBankingException("Failed to fetch account balance", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Account Balance [Account ID: {}] fetch", accountId, e);
            throw new CoreBankingCommunicationException("Failed to fetch account balance", e);
        }
    }

    public Optional<CbsAccountProductResponse> fetchAccountProductInfo(@NonNull Long productId) {
        try {
            CbsAccountProductResponse productResponse = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/account-products/{id}")
                            .build(productId))
                    .retrieve().body(CbsAccountProductResponse.class);

            return Optional.ofNullable(productResponse);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Account Product [ID: {}] information", e.getStatusCode().value(), productId, e);
            throw new CoreBankingException("Failed to fetch account product information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Account Product [ID: {}] information fetch", productId, e);
            throw new CoreBankingCommunicationException("Failed to fetch account product information", e);
        }
    }

    public Optional<CbsCurrencyResponse> fetchCurrencyInfo(@NonNull Long currencyId) {
        try {
            CbsCurrencyResponse currencyResponse = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/currencies/{id}")
                            .build(currencyId))
                    .retrieve().body(CbsCurrencyResponse.class);

            return Optional.ofNullable(currencyResponse);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Currency [ID: {}] information", e.getStatusCode().value(), currencyId, e);
            throw new CoreBankingException("Failed to fetch currency information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Currency [ID: {}] information fetch", currencyId, e);
            throw new CoreBankingCommunicationException("Failed to fetch currency information", e);
        }
    }

    public Optional<CbsBranchResponse> fetchBranchInfo(@NonNull Long branchId) {
        try {
            CbsBranchResponse branchResponse = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/branches/{id}")
                            .build(branchId))
                    .retrieve().body(CbsBranchResponse.class);

            return Optional.ofNullable(branchResponse);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Branch [ID: {}] information", e.getStatusCode().value(), branchId, e);
            throw new CoreBankingException("Failed to fetch branch information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Branch [ID: {}] information fetch", branchId, e);
            throw new CoreBankingCommunicationException("Failed to fetch branch information", e);
        }
    }

    public Optional<CbsTransactionPage> fetchTransactions(CbsTransactionsSearch search) {
        try {
            CbsTransactionPage response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/transactions")
                            .queryParam("from", search.from().toString()).queryParam("to", search.to().toString())
                            .queryParam("page", search.page()).queryParam("size", search.size())
                            .queryParam("accountId", search.accountId())
                            .queryParamIfPresent("type", Optional.ofNullable(search.type()))
                            .queryParamIfPresent("status", Optional.ofNullable(search.status()))
                            .build())
                    .retrieve().body(CbsTransactionPage.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch transactions", e.getStatusCode().value(), e);
            throw new CoreBankingException("Failed to fetch transactions", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for transactions fetch", e);
            throw new CoreBankingCommunicationException("Failed to fetch transactions", e);
        }
    }

    public CbsTransactionResponse fetchTransaction(Long id) {
        try {
            return this.restClient.get().uri(uriBuilder -> uriBuilder.path("/transactions/{id}")
                            .build(id))
                    .retrieve().body(CbsTransactionResponse.class);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                log.warn("CBS transaction not found [ID: {}]", id);
                throw new CoreBankingTransactionNotFoundException("CBS transaction not found", e);
            }

            log.error("CBS/Gateway returned HTTP {} while trying to fetch transaction [ID: {}]", e.getStatusCode().value(), id, e);
            throw new CoreBankingException("Failed to fetch transaction", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for transaction [ID: {}] fetch", id, e);
            throw new CoreBankingCommunicationException("Failed to fetch transaction", e);
        }
    }

    public CbsTransactionResponse fetchTransaction(UUID idempotencyKey, Long accountId) {
        try {
            return this.restClient.get().uri(uriBuilder -> uriBuilder
                            .path("/transactions/idempotency/{idempotencyKey}").queryParam("accountId", accountId)
                            .build(idempotencyKey))
                    .retrieve().body(CbsTransactionResponse.class);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                log.warn("CBS transaction not found [Idempotency Key: {}, Account ID: {}]", idempotencyKey, accountId);
                throw new CoreBankingTransactionNotFoundException("CBS transaction not found", e);
            }

            log.error("CBS/Gateway returned HTTP {} while trying to fetch transaction [Idempotency Key: {}, Account ID: {}]", e.getStatusCode().value(), idempotencyKey, accountId, e);
            throw new CoreBankingException("Failed to fetch transaction", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for transaction [Idempotency Key: {}, Account ID: {}] fetch",
                    idempotencyKey.toString(), accountId, e);
            throw new CoreBankingCommunicationException("Failed to fetch transaction", e);
        }
    }

    public CbsTransactionResponse fundTransfer(CbsFundTransferRequest fundTransferRequest) {
        try {
            return this.restClient.post().uri("/transactions/transfers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(fundTransferRequest).retrieve().body(CbsTransactionResponse.class);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to create fund transfer request", e.getStatusCode().value(), e);
            throw new CoreBankingException("Failed to transfer funds", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for fund transfer", e);
            throw new CoreBankingCommunicationException("Failed to transfer funds", e);
        }
    }

    public Optional<CbsCardProductResponse> fetchCardProductInfo(@NonNull Long productId) {
        try {
            CbsCardProductResponse response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/card-products/{id}")
                            .build(productId))
                    .retrieve().body(CbsCardProductResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Card Product [ID: {}] information", e.getStatusCode().value(), productId, e);
            throw new CoreBankingException("Failed to fetch card product information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Card Product [ID: {}] information fetch", productId, e);
            throw new CoreBankingCommunicationException("Failed to fetch card product information", e);
        }
    }

    public List<CbsCardInfoResponse> fetchCardList(@Nullable Long accountId) {
        Long cbsCustomerId = this.customerIdentityService.getCbsCustomerId();

        try {
            return this.restClient.get().uri(uriBuilder -> uriBuilder.path("/cards/for-customer/{customerId}")
                            .queryParamIfPresent("accountId", Optional.ofNullable(accountId))
                            .build(cbsCustomerId))
                    .retrieve().body(new ParameterizedTypeReference<>() {
                    });
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Card information list by Customer [CBS Customer ID: {}]", e.getStatusCode().value(), cbsCustomerId, e);
            throw new CoreBankingException("Failed to fetch card information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Card information list for Customer [CBS Customer ID: {}]", cbsCustomerId, e);
            throw new CoreBankingCommunicationException("Failed to fetch card information", e);
        }
    }

    public Optional<CbsCardInfoResponse> fetchCard(@NonNull String pan) {
        String lastFour = pan.substring(Math.max(0, pan.length() - 4));

        try {
            CbsCardInfoResponse response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/cards/pan/{pan}")
                    .build(pan)).retrieve().body(CbsCardInfoResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Card information [PAN ending with: {}]", e.getStatusCode().value(), lastFour, e);
            throw new CoreBankingException("Failed to fetch card information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Card information [PAN ending with: {}] fetch", lastFour, e);
            throw new CoreBankingCommunicationException("Failed to fetch card information", e);
        }
    }

    public Optional<CbsCardInfoResponse> fetchCard(@NonNull Long id) {
        try {
            CbsCardInfoResponse response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/cards/{id}")
                    .build(id)).retrieve().body(CbsCardInfoResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Card information [ID: {}]", e.getStatusCode().value(), id, e);
            throw new CoreBankingException("Failed to fetch card information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Card information [ID: {}] fetch", id, e);
            throw new CoreBankingCommunicationException("Failed to fetch card information", e);
        }
    }

    public CbsCardInfoResponse activateCard(@NonNull @Valid CbsCardActivationRequest activationRequest) {
        try {
            CbsCardInfoResponse response = this.restClient.post().uri(uriBuilder -> uriBuilder.path("/cards/activataion").build())
                    .body(activationRequest).contentType(MediaType.APPLICATION_JSON)
                    .retrieve().body(CbsCardInfoResponse.class);

            if (response == null) {
                log.error("CBS/Gateway returned empty response for Card [ID: {}] activation", activationRequest.getCardId());
                throw new CoreBankingException("Failed to activate card");
            }

            return response;
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to activate Card [ID: {}]", e.getStatusCode().value(), activationRequest.getCardId(), e);
            throw new CoreBankingException("Failed to activate card", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Card [ID: {}] activation", activationRequest.getCardId(), e);
            throw new CoreBankingCommunicationException("Failed to activate card", e);
        }
    }

    public CbsCardInfoResponse blockCard(@NonNull @Valid CbsCardBlockRequest blockRequest) {
        try {
            CbsCardInfoResponse response = this.restClient.post().uri(uriBuilder -> uriBuilder.path("/cards/block").build())
                    .body(blockRequest).contentType(MediaType.APPLICATION_JSON)
                    .retrieve().body(CbsCardInfoResponse.class);

            if (response == null) {
                log.error("CBS/Gateway returned empty response for Card [ID: {}] block", blockRequest.getCardId());
                throw new CoreBankingException("Failed to block card");
            }

            return response;
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to block Card [ID: {}]", e.getStatusCode().value(), blockRequest.getCardId(), e);
            throw new CoreBankingException("Failed to block card", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Card [ID: {}] block", blockRequest.getCardId(), e);
            throw new CoreBankingCommunicationException("Failed to block card", e);
        }
    }

    public CbsCardInfoResponse unblockCard(@NonNull @Valid CbsCardUnblockRequest unblockRequest) {
        try {
            CbsCardInfoResponse response = this.restClient.post().uri(uriBuilder -> uriBuilder.path("/cards/unblock").build())
                    .body(unblockRequest).contentType(MediaType.APPLICATION_JSON)
                    .retrieve().body(CbsCardInfoResponse.class);

            if (response == null) {
                log.error("CBS/Gateway returned empty response for Card [ID: {}] unblock", unblockRequest.getCardId());
                throw new CoreBankingException("Failed to unblock card");
            }

            return response;
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to unblock Card [ID: {}]", e.getStatusCode().value(), unblockRequest.getCardId(), e);
            throw new CoreBankingException("Failed to unblock card", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Card [ID: {}] unblock", unblockRequest.getCardId(), e);
            throw new CoreBankingCommunicationException("Failed to unblock card", e);
        }
    }

    public void changeCardPin(@NonNull @Valid CbsCardPinChangeRequest changeRequest) {
        try {
            this.restClient.post().uri(uriBuilder -> uriBuilder.path("/card-pins/change").build())
                    .body(changeRequest).contentType(MediaType.APPLICATION_JSON)
                    .retrieve().body(Void.class);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to change Card [ID: {}] pin", e.getStatusCode().value(), changeRequest.getCardId(), e);
            throw new CoreBankingException("Failed to change card pin", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Card [ID: {}] pin change", changeRequest.getCardId(), e);
            throw new CoreBankingCommunicationException("Failed to change card pin", e);
        }
    }

    public Optional<CbsChequeProductResponse> fetchChequeProductInfo(@NonNull Long productId) {
        try {
            CbsChequeProductResponse response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/cheque-products/{id}")
                            .build(productId))
                    .retrieve().body(CbsChequeProductResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch Cheque Product [ID: {}] information", e.getStatusCode().value(), productId, e);
            throw new CoreBankingException("Failed to fetch cheque product information", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Cheque Product [ID: {}] information fetch", productId, e);
            throw new CoreBankingCommunicationException("Failed to fetch cheque product information", e);
        }
    }

    public List<CbsChequeBookResponse> fetchChequeBooks(@NonNull Long customerId, @Nullable Long accountId) {
        PrincipalIdentityModel principalIdentity = this.customerIdentityService.getPrincipal();
        Long cbsCustomerId = principalIdentity.getCustomerIdentity().getCbsCustomerId();

        try {
            return this.restClient.get().uri(uriBuilder -> uriBuilder.path("/cheque-books/for-customer/{customerId}")
                            .queryParamIfPresent("accountId", Optional.ofNullable(accountId))
                            .build(cbsCustomerId))
                    .retrieve().body(new ParameterizedTypeReference<>() {
                    });
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch cheque books for CBS Customer [ID: {}], Account [ID: {}]", e.getStatusCode().value(), customerId, accountId, e);
            throw new CoreBankingException("Failed to fetch cheque books", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for cheque books for CBS Customer [ID: {}], Account [ID: {}]", customerId, accountId, e);
            throw new CoreBankingCommunicationException("Failed to fetch cheque books", e);
        }
    }

    public Optional<CbsChequeBookResponse> fetchChequeBook(@NonNull Long id) {
        try {
            CbsChequeBookResponse response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/cheque-books/{id}")
                    .build(id)).retrieve().body(CbsChequeBookResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch cheque book [ID: {}]", e.getStatusCode().value(), id, e);
            throw new CoreBankingException("Failed to fetch cheque book", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for cheque book [ID: {}]", id, e);
            throw new CoreBankingCommunicationException("Failed to fetch cheque book", e);
        }
    }

    public List<CbsChequeResponse> fetchCheques(@NonNull Long chequeBookId) {
        try {
            return this.restClient.get().uri(uriBuilder -> uriBuilder.path("/cheques/book/{bookId}")
                            .build(chequeBookId))
                    .retrieve().body(new ParameterizedTypeReference<>() {
                    });
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch cheques for Cheque book [ID: {}]", e.getStatusCode().value(), chequeBookId, e);
            throw new CoreBankingException("Failed to fetch cheque books", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for cheques for Cheque book [ID: {}]", chequeBookId, e);
            throw new CoreBankingCommunicationException("Failed to fetch cheque books", e);
        }
    }

    public Optional<CbsChequeResponse> fetchCheque(@NonNull Long id) {
        try {
            CbsChequeResponse response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/cheques/{id}")
                    .build(id)).retrieve().body(CbsChequeResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch cheque [ID: {}]", e.getStatusCode().value(), id, e);
            throw new CoreBankingException("Failed to fetch cheque", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for cheque [ID: {}]", id, e);
            throw new CoreBankingCommunicationException("Failed to fetch cheque", e);
        }
    }

    public Optional<CbsChequeResponse> fetchCheque(@NonNull String number) {
        try {
            CbsChequeResponse response = this.restClient.get().uri(uriBuilder -> uriBuilder.path("/cheques/number/{chequeNo}")
                    .build(number)).retrieve().body(CbsChequeResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to fetch cheque [Number: {}]", e.getStatusCode().value(), number, e);
            throw new CoreBankingException("Failed to fetch cheque", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for cheque [Number: {}]", number, e);
            throw new CoreBankingCommunicationException("Failed to fetch cheque", e);
        }
    }

    public void stopCheque(@NonNull @Valid CbsChequeStopRequest request) {
        try {
            this.restClient.post().uri(uriBuilder -> uriBuilder.path("/cheques/stop").build())
                    .body(request).contentType(MediaType.APPLICATION_JSON)
                    .retrieve().body(Void.class);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to stop Cheque [ID: {}]", e.getStatusCode().value(), request.getId(), e);
            throw new CoreBankingException("Failed to stop cheque", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Cheque [ID: {}] stop", request.getId(), e);
            throw new CoreBankingCommunicationException("Failed to stop cheque", e);
        }
    }

    public void cancelCheque(@NonNull @Valid CbsChequeCancelRequest request) {
        try {
            this.restClient.post().uri(uriBuilder -> uriBuilder.path("/cheques/cancellation").build())
                    .body(request).contentType(MediaType.APPLICATION_JSON)
                    .retrieve().body(Void.class);
        } catch (RestClientResponseException e) {
            log.error("CBS/Gateway returned HTTP {} while trying to cancel Cheque [ID: {}]", e.getStatusCode().value(), request.getId(), e);
            throw new CoreBankingException("Failed to change cancel cheque", HttpStatus.resolve(e.getStatusCode().value()), e);
        } catch (RestClientException e) {
            log.error("CBS/Gateway returned invalid response for Cheque [ID: {}] cancellation", request.getId(), e);
            throw new CoreBankingCommunicationException("Failed to cancel cheque", e);
        }
    }
}
