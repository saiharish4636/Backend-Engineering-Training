package com.training;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Debit extends Transaction {
    public Debit(int id, int customerId, BigDecimal amount, LocalDate date) {
        super(id, customerId, amount, date);
    }

    @Override
    public BigDecimal signedAmount() {
        return getAmount().negate();
    }
}
