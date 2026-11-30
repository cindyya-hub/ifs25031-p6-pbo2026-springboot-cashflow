package org.delcom.usernamespringbootcashflow.domain.entity;

/** Ringkasan saldo seorang pengguna. */
public record Balance(int count, long totalIncome, long totalExpense) {

    public long balance() {
        return totalIncome - totalExpense;
    }
}
