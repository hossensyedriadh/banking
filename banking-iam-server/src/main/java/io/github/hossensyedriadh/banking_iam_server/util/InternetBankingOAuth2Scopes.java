package io.github.hossensyedriadh.banking_iam_server.util;

import java.util.Set;

public final class InternetBankingOAuth2Scopes {
    private InternetBankingOAuth2Scopes() {
    }

    public static final String BALANCE_READ = "ibanking.balance.read";
    public static final String ACCOUNT_INFO_LIST = "ibanking.account-info.list";
    public static final String ACCOUNT_INFO_READ = "ibanking.account-info.read";
    public static final String BRANCH_INFO_READ = "ibanking.branch-info.read";
    public static final String CARD_INFO_LIST = "ibanking.card-info.list";
    public static final String CARD_INFO_READ = "ibanking.card-info.read";
    public static final String CARD_ACTIVATION = "ibanking.card-mgt.activation";
    public static final String CARD_BLOCK = "ibanking.card-mgt.block";
    public static final String CARD_UNBLOCK = "ibanking.card-mgt.unblock";
    public static final String CARD_PIN_CHANGE = "ibanking.card-pin.change";
    public static final String CURRENCY_INFO_READ = "ibanking.currency-info.read";
    public static final String ACCOUNT_PRODUCT_INFO_READ = "ibanking.account-product-info.read";
    public static final String CARD_PRODUCT_INFO_READ = "ibanking.card-product-info.read";
    public static final String TRANSFER_CREATE = "ibanking.transfer.create";
    public static final String TRANSACTIONS_SEARCH_READ = "ibanking.transactions-search.read";
    public static final String TRANSACTION_READ = "ibanking.transaction.read";
    public static final String CHEQUE_BOOK_LIST = "ibanking.cheque-book-info.list";
    public static final String CHEQUE_BOOK_READ = "ibanking.cheque-book-info.read";
    public static final String CHEQUE_LIST = "ibanking.cheque-info.list";
    public static final String CHEQUE_READ = "ibanking.cheque-info.read";
    public static final String CHEQUE_STOP = "ibanking.cheque-mgt.stop";
    public static final String CHEQUE_CANCEL = "ibanking.cheque-mgt.cancel";
    public static final String CHEQUE_PRODUCT_READ = "ibanking.cheque-product-info.read";

    public static Set<String> forUserClient() {
        return Set.of(BALANCE_READ, ACCOUNT_INFO_LIST, ACCOUNT_INFO_READ, BRANCH_INFO_READ, CARD_INFO_LIST,
                CARD_INFO_READ, CARD_ACTIVATION, CARD_BLOCK, CARD_UNBLOCK, CARD_PIN_CHANGE,
                CURRENCY_INFO_READ, ACCOUNT_PRODUCT_INFO_READ, CARD_PRODUCT_INFO_READ, TRANSFER_CREATE,
                TRANSACTIONS_SEARCH_READ, TRANSACTION_READ, CHEQUE_BOOK_LIST, CHEQUE_BOOK_READ, CHEQUE_LIST,
                CHEQUE_READ, CHEQUE_STOP, CHEQUE_CANCEL);
    }

    public static Set<String> forMachineClient() {
        return Set.of(ACCOUNT_INFO_READ, TRANSFER_CREATE, TRANSACTION_READ);
    }
}
