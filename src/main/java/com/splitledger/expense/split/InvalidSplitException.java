package com.splitledger.expense.split;

/** Thrown when split input breaks a rule (percentages not 100, amounts not matching the total, ...). */
public class InvalidSplitException extends RuntimeException {

    public InvalidSplitException(String message) {
        super(message);
    }
}
