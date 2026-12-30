package com.splitledger.expense.split;

/** The three ways an expense can be divided between people. */
public enum SplitType {
    EQUAL,       // everyone pays the same
    PERCENTAGE,  // each person pays a percentage; percentages must add up to 100
    EXACT        // each person pays an exact amount; amounts must add up to the total
}
