package io.github.hossensyedriadh.internet_banking.account.service;

import io.github.hossensyedriadh.internet_banking.account.model.AccountBalanceModel;
import io.github.hossensyedriadh.internet_banking.account.model.AccountOverviewModel;
import io.github.hossensyedriadh.internet_banking.account.model.AccountProductModel;
import io.github.hossensyedriadh.internet_banking.common.AccountModel;
import io.github.hossensyedriadh.internet_banking.common.BranchModel;
import io.github.hossensyedriadh.internet_banking.common.CurrencyModel;
import io.github.hossensyedriadh.internet_banking.exception.ResourceException;
import io.github.hossensyedriadh.internet_banking.http.cbs.CoreBankingSolutionService;
import io.github.hossensyedriadh.internet_banking.http.cbs.model.*;
import jakarta.annotation.Nonnull;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executor;

@Log4j2
@Service
class AccountServiceImpl implements AccountService {
    private final CoreBankingSolutionService coreBankingSolutionService;
    private final Executor taskExecutor;

    @Autowired
    public AccountServiceImpl(CoreBankingSolutionService coreBankingSolutionService, @Qualifier("iBankingTaskExecutor") Executor taskExecutor) {
        this.coreBankingSolutionService = coreBankingSolutionService;
        this.taskExecutor = taskExecutor;
    }

    @Override
    public List<AccountOverviewModel> overview() {
        List<CbsAccountResponse> bankAccounts = this.coreBankingSolutionService.fetchBankAccounts();

        if (bankAccounts == null) {
            return Collections.emptyList();
        }

        ConcurrentMap<Long, CompletableFuture<CbsCurrencyResponse>> currencies = new ConcurrentHashMap<>();
        ConcurrentMap<Long, CompletableFuture<CbsAccountProductResponse>> products = new ConcurrentHashMap<>();
        ConcurrentMap<Long, CompletableFuture<CbsBranchResponse>> branches = new ConcurrentHashMap<>();

        List<CompletableFuture<AccountOverviewModel>> futures = bankAccounts.stream().map(account -> CompletableFuture.supplyAsync(
                () -> this.prepareAccountOverview(account, currencies, products, branches),
                this.taskExecutor
        )).toList();

        return futures.stream().map(CompletableFuture::join).toList();
    }

    @Override
    public AccountOverviewModel viewAccount(Long id) {
        Optional<CbsAccountResponse> account = this.coreBankingSolutionService.fetchAccountInfo(id);

        if (account.isEmpty()) {
            log.warn("Account not found with ID: {}", id);
            throw new ResourceException("Account not found", HttpStatus.NOT_FOUND);
        }

        return this.prepareAccountOverview(account.get(), new ConcurrentHashMap<>(), new ConcurrentHashMap<>(), new ConcurrentHashMap<>());
    }

    @Nonnull
    private AccountOverviewModel prepareAccountOverview(CbsAccountResponse account, ConcurrentMap<Long, CompletableFuture<CbsCurrencyResponse>> currencies,
                                                        ConcurrentMap<Long, CompletableFuture<CbsAccountProductResponse>> products, ConcurrentMap<Long, CompletableFuture<CbsBranchResponse>> branches) {
        CompletableFuture<CbsAccountBalanceResponse> balanceFuture = CompletableFuture.supplyAsync(
                () -> this.coreBankingSolutionService.fetchAccountBalance(account.getId()).orElseThrow(() -> {
                    log.warn("Failed to fetch account balance for account ID: {}", account.getId());
                    return new ResourceException("Failed to fetch account balance", HttpStatus.INTERNAL_SERVER_ERROR);
                }), this.taskExecutor);

        CompletableFuture<CbsCurrencyResponse> currencyFuture = currencies.computeIfAbsent(account.getCurrencyId(), id -> CompletableFuture.supplyAsync(
                () -> this.coreBankingSolutionService.fetchCurrencyInfo(id).orElseThrow(() -> {
                    log.warn("Currency not found with ID: {}", id);
                    return new ResourceException("Currency not found", HttpStatus.NOT_FOUND);
                }), this.taskExecutor));

        CompletableFuture<CbsAccountProductResponse> productFuture = products.computeIfAbsent(account.getProductId(), id -> CompletableFuture.supplyAsync(
                () -> this.coreBankingSolutionService.fetchAccountProductInfo(id).orElseThrow(() -> {
                    log.warn("Account product not found with ID: {}", id);
                    return new ResourceException("Account product not found", HttpStatus.NOT_FOUND);
                }), this.taskExecutor));

        CompletableFuture<CbsBranchResponse> branchFuture = branches.computeIfAbsent(account.getBranchId(), id -> CompletableFuture.supplyAsync(
                () -> this.coreBankingSolutionService.fetchBranchInfo(id).orElseThrow(() -> {
                    log.warn("Branch not found with ID: {}", id);
                    return new ResourceException("Branch not found", HttpStatus.NOT_FOUND);
                }), this.taskExecutor));

        CompletableFuture.allOf(balanceFuture, currencyFuture, productFuture, branchFuture).join();

        CbsAccountBalanceResponse balanceResponse = balanceFuture.join();
        CbsCurrencyResponse currencyResponse = currencyFuture.join();
        CbsAccountProductResponse accountProductResponse = productFuture.join();
        CbsBranchResponse branchResponse = branchFuture.join();

        AccountBalanceModel balanceModel = new AccountBalanceModel();
        balanceModel.setAvailableBalance(balanceResponse.getAvailableBalance());
        balanceModel.setLedgerBalance(balanceResponse.getLedgerBalance());

        CurrencyModel currencyModel = new CurrencyModel();
        currencyModel.setId(currencyResponse.getId());
        currencyModel.setCode(currencyResponse.getCode());
        currencyModel.setName(currencyResponse.getName());
        currencyModel.setSymbol(currencyResponse.getSymbol());
        currencyModel.setDecimalPlaces(currencyResponse.getDecimalPlaces());

        AccountProductModel productModel = new AccountProductModel();
        productModel.setId(accountProductResponse.getId());
        productModel.setProductCode(accountProductResponse.getProductCode());
        productModel.setName(accountProductResponse.getName());
        productModel.setDescription(accountProductResponse.getDescription());
        productModel.setType(accountProductResponse.getProductType());
        productModel.setStatus(accountProductResponse.getStatus());

        BranchModel branchModel = new BranchModel();
        branchModel.setId(branchResponse.getId());
        branchModel.setName(branchResponse.getName());
        branchModel.setBranchCode(branchResponse.getBranchCode());
        branchModel.setPhone(branchResponse.getPhone());
        branchModel.setAddress(branchResponse.getAddress());

        AccountModel accountModel = new AccountModel();
        accountModel.setAccountId(account.getId());
        accountModel.setAccountNumber(account.getAccountNumber());
        accountModel.setStatus(account.getStatus());
        accountModel.setOpenedAt(account.getOpenedAt());

        AccountOverviewModel accountOverview = new AccountOverviewModel();
        accountOverview.setAccount(accountModel);
        accountOverview.setBalance(balanceModel);
        accountOverview.setCurrency(currencyModel);
        accountOverview.setAccountProduct(productModel);
        accountOverview.setBranch(branchModel);

        return accountOverview;
    }
}
