package com.rahulvennu.minibanking.model;

/**
 * The 4 transaction types the system enforces ACID compliance on.
 * BALANCE_INQUIRY is included because it's still logged as an auditable
 * event (a read against account state), even though it doesn't mutate a
 * balance the way the other three do.
 */
public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER,
    BALANCE_INQUIRY
}
