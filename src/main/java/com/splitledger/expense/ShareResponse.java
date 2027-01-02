package com.splitledger.expense;

import java.math.BigDecimal;

public record ShareResponse(Long userId, String name, BigDecimal amount) {
}
