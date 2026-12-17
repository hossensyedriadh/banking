package io.github.hossensyedriadh.banking_iam_server.util;

import java.util.Set;

public final class CbsOAuth2Scopes {
    private CbsOAuth2Scopes() {
    }

    public static final String BALANCE_READ = "cbs.balance.read";
    public static final String ACCOUNT_LIST = "cbs.account.list";
    public static final String ACCOUNT_READ = "cbs.account.read";
    public static final String BRANCH_READ = "cbs.branch.read";
    public static final String CARD_LIST = "cbs.card.list";
    public static final String CARD_READ = "cbs.card.read";
    public static final String CARD_ACTIVATION = "cbs.card.activation";
    public static final String CARD_TEMP_BLOCK = "cbs.card.temp-block";
    public static final String CARD_TEMP_UNBLOCK = "cbs.card.temp-unblock";
    public static final String CARD_PIN_VERIFY = "cbs.card-pin.verify";
    public static final String CARD_PIN_CHANGE = "cbs.card-pin.change";
    public static final String CURRENCY_READ = "cbs.currency.read";
    public static final String ACCOUNT_PRODUCT_READ = "cbs.account-product.read";
    public static final String CARD_PRODUCT_READ = "cbs.card-product.read";
    public static final String WITHDRAW_CREATE = "cbs.withdraw.create";
    public static final String REVERSAL_CREATE = "cbs.reversal.create";
    public static final String TRANSFER_CREATE = "cbs.transfer.create";
    public static final String TRANSACTIONS_SEARCH_READ = "cbs.transactions-search.read";
    public static final String TRANSACTION_READ = "cbs.transaction.read";
    public static final String CHEQUE_BOOK_LIST = "cbs.cheque-book.list";
    public static final String CHEQUE_BOOK_READ = "cbs.cheque-book.read";
    public static final String CHEQUE_LIST = "cbs.cheque.list";
    public static final String CHEQUE_READ = "cbs.cheque.read";
    public static final String CHEQUE_STOP = "cbs.cheque.stop";
    public static final String CHEQUE_CANCEL = "cbs.cheque.cancel";
    public static final String CHEQUE_PRODUCT_READ = "cbs.cheque-product.read";

    public static Set<String> all() {
        return Set.of(BALANCE_READ, ACCOUNT_LIST, ACCOUNT_READ, BRANCH_READ, CARD_LIST, CARD_READ, CARD_ACTIVATION,
                CARD_TEMP_BLOCK, CARD_TEMP_UNBLOCK, CARD_PIN_VERIFY, CARD_PIN_CHANGE, CURRENCY_READ, ACCOUNT_PRODUCT_READ,
                CARD_PRODUCT_READ, WITHDRAW_CREATE, REVERSAL_CREATE, TRANSFER_CREATE, TRANSACTIONS_SEARCH_READ, TRANSACTION_READ,
                CHEQUE_BOOK_LIST, CHEQUE_BOOK_READ, CHEQUE_LIST, CHEQUE_READ, CHEQUE_STOP, CHEQUE_CANCEL, CHEQUE_PRODUCT_READ);
    }
}
