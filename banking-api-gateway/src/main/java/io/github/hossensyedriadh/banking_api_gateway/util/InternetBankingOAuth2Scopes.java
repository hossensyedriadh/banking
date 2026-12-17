package io.github.hossensyedriadh.banking_api_gateway.util;

public final class InternetBankingOAuth2Scopes {
    private InternetBankingOAuth2Scopes() {
    }

    public static final String BALANCE_READ = "SCOPE_ibanking.balance.read";
    public static final String ACCOUNT_INFO_LIST = "SCOPE_ibanking.account-info.list";
    public static final String ACCOUNT_INFO_READ = "SCOPE_ibanking.account-info.read";
    public static final String BRANCH_INFO_READ = "SCOPE_ibanking.branch-info.read";
    public static final String CARD_INFO_LIST = "SCOPE_ibanking.card-info.list";
    public static final String CARD_INFO_READ = "SCOPE_ibanking.card-info.read";
    public static final String CARD_ACTIVATION = "SCOPE_ibanking.card-mgt.activation";
    public static final String CARD_BLOCK = "SCOPE_ibanking.card-mgt.block";
    public static final String CARD_UNBLOCK = "SCOPE_ibanking.card-mgt.unblock";
    public static final String CARD_PIN_CHANGE = "SCOPE_ibanking.card-pin.change";
    public static final String CURRENCY_INFO_READ = "SCOPE_ibanking.currency-info.read";
    public static final String ACCOUNT_PRODUCT_INFO_READ = "SCOPE_ibanking.account-product-info.read";
    public static final String CARD_PRODUCT_INFO_READ = "SCOPE_ibanking.card-product-info.read";
    public static final String TRANSFER_CREATE = "SCOPE_ibanking.transfer.create";
    public static final String TRANSACTIONS_SEARCH_READ = "SCOPE_ibanking.transactions-search.read";
    public static final String TRANSACTION_READ = "SCOPE_ibanking.transaction.read";
    public static final String CHEQUE_BOOK_LIST = "SCOPE_ibanking.cheque-book-info.list";
    public static final String CHEQUE_BOOK_READ = "SCOPE_ibanking.cheque-book-info.read";
    public static final String CHEQUE_LIST = "SCOPE_ibanking.cheque-info.list";
    public static final String CHEQUE_READ = "SCOPE_ibanking.cheque-info.read";
    public static final String CHEQUE_STOP = "SCOPE_ibanking.cheque-mgt.stop";
    public static final String CHEQUE_CANCEL = "SCOPE_ibanking.cheque-mgt.cancel";
    public static final String CHEQUE_PRODUCT_INFO_READ = "SCOPE_ibanking.cheque-product-info.read";
}
