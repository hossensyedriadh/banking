package io.github.hossensyedriadh.banking_api_gateway.endpoint.v1;

public final class InternetBankingEndpoints {
    private InternetBankingEndpoints() {
    }

    public static final String BASE = "/api/v1/internet-banking";

    public static final String ACCOUNT_BALANCE = BASE + "/accounts/{id}/balance";
    public static final String ACCOUNT_BALANCE_REWRITE = BASE + "/accounts/(?<id>[^/]+)/balance";

    public static final String ACCOUNT_INFO = BASE + "/accounts/{id}";
    public static final String ACCOUNT_INFO_REWRITE = BASE + "/accounts/(?<id>[^/]+)";

    public static final String ACCOUNT_INFO_BY_ACCOUNT_NUMBER = BASE + "/accounts/account-number/{number}";
    public static final String ACCOUNT_INFO_BY_ACCOUNT_NUMBER_REWRITE = BASE + "/accounts/account-number/(?<number>[^/]+)";

    public static final String ACCOUNT_LIST = BASE + "/accounts/customer/{customerId}/list";
    public static final String ACCOUNT_LIST_REWRITE = BASE + "/accounts/customer/(?<customerId>[^/]+)/list";

    public static final String ACCOUNT_PRODUCT_INFO = BASE + "/account-products/{id}";
    public static final String ACCOUNT_PRODUCT_INFO_REWRITE = BASE + "/account-products/(?<id>[^/]+)";

    public static final String CURRENCY_INFO = BASE + "/currencies/{id}";
    public static final String CURRENCY_INFO_REWRITE = BASE + "/currencies/(?<id>[^/]+)";

    public static final String BRANCH_INFO = BASE + "/branches/{id}";
    public static final String BRANCH_INFO_REWRITE = BASE + "/branches/(?<id>[^/]+)";

    public static final String CARD_PRODUCT_INFO = BASE + "/card-products/{id}";
    public static final String CARD_PRODUCT_INFO_REWRITE = BASE + "/card-products/(?<id>[^/]+)";

    public static final String CARD_INFO_BY_PAN = BASE + "/cards/pan/{pan}";
    public static final String CARD_INFO_BY_PAN_REWRITE = BASE + "/cards/pan/(?<pan>[^/]+)";

    public static final String CARD_INFO_LIST_BY_CUSTOMER = BASE + "/cards/for-customer/{customerId}";
    public static final String CARD_INFO_LIST_BY_CUSTOMER_REWRITE = BASE + "/cards/for-customer/(?<customerId>[^/]+)";

    public static final String CARD_INFO_BY_ID = BASE + "/cards/{id}";
    public static final String CARD_INFO_BY_ID_REWRITE = BASE + "/cards/(?<id>[^/]+)";

    public static final String CARD_ACTIVATION = BASE + "/cards/activation";
    public static final String CARD_ACTIVATION_REWRITE = BASE + "/cards/activation";

    public static final String CARD_BLOCK = BASE + "/cards/block";
    public static final String CARD_BLOCK_REWRITE = BASE + "/cards/block";

    public static final String CARD_UNBLOCK = BASE + "/cards/unblock";
    public static final String CARD_UNBLOCK_REWRITE = BASE + "/cards/unblock";

    public static final String CARD_PIN_CHANGE = BASE + "/card-pins/change";
    public static final String CARD_PIN_CHANGE_REWRITE = BASE + "/card-pins/change";

    public static final String TRANSACTIONS_SEARCH = BASE + "/transactions";
    public static final String TRANSACTIONS_SEARCH_REWRITE = BASE + "/transactions";

    public static final String TRANSACTION_BY_ID = BASE + "/transactions/{id}";
    public static final String TRANSACTION_BY_ID_REWRITE = BASE + "/transactions/(?<id>[^/]+)";

    public static final String TRANSACTION_BY_IDEMPOTENCY = BASE + "/transactions/idempotency/{key}";
    public static final String TRANSACTION_BY_IDEMPOTENCY_REWRITE = BASE + "/transactions/idempotency/(?<key>[^/]+)";

    public static final String TRANSACTION_TRANSFER = BASE + "/transactions/transfers";
    public static final String TRANSACTION_TRANSFER_REWRITE = BASE + "/transactions/transfers";

    public static final String CHEQUE_PRODUCT_INFO = BASE + "/cheque-products/{id}";
    public static final String CHEQUE_PRODUCT_INFO_REWRITE = BASE + "/cheque-products/(?<id>[^/]+)";

    public static final String CHEQUE_BOOK_INFO_LIST_BY_CUSTOMER = BASE + "/cheque-books/for-customer/{customerId}";
    public static final String CHEQUE_BOOK_INFO_LIST_BY_CUSTOMER_REWRITE = BASE + "/cheque-books/for-customer/(?<customerId>[^/]+)";

    public static final String CHEQUE_BOOK_INFO_BY_ID = BASE + "/cheque-books/{id}";
    public static final String CHEQUE_BOOK_INFO_BY_ID_REWRITE = BASE + "/cheque-books/(?<id>[^/]+)";

    public static final String CHEQUE_LIST_BY_CHEQUE_BOOK = BASE + "/cheques/book/{bookId}";
    public static final String CHEQUE_LIST_BY_CHEQUE_BOOK_REWRITE = BASE + "/cheques/book/(?<bookId>[^/]+)";

    public static final String CHEQUE_INFO_BY_ID = BASE + "/cheques/{id}";
    public static final String CHEQUE_INFO_BY_ID_REWRITE = BASE + "/cheques/(?<id>[^/]+)";

    public static final String CHEQUE_INFO_BY_NUMBER = BASE + "/cheques/number/{chequeNo}";
    public static final String CHEQUE_INFO_BY_NUMBER_REWRITE = BASE + "/cheques/number/(?<chequeNo>[^/]+)";

    public static final String CHEQUE_STOP = BASE + "/cheques/stop";
    public static final String CHEQUE_STOP_REWRITE = BASE + "/cheques/stop";

    public static final String CHEQUE_CANCEL = BASE + "/cheques/cancellation";
    public static final String CHEQUE_CANCEL_REWRITE = BASE + "/cheques/cancellation";
}
