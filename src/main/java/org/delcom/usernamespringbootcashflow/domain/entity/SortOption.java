package org.delcom.usernamespringbootcashflow.domain.entity;

import java.util.Comparator;

public enum SortOption {
    NEWEST_FIRST("Terbaru di atas",
            Comparator.comparing(Transaction::createdAt).thenComparingInt(Transaction::id).reversed()),
    OLDEST_FIRST("Terlama di atas",
            Comparator.comparing(Transaction::createdAt).thenComparingInt(Transaction::id)),
    AMOUNT_HIGHEST("Jumlah terbesar",
            Comparator.comparingLong(Transaction::amount).reversed()),
    AMOUNT_LOWEST("Jumlah terkecil",
            Comparator.comparingLong(Transaction::amount)),
    DESCRIPTION_AZ("Keterangan A-Z",
            Comparator.comparing((Transaction t) -> t.description().toLowerCase())),
    TYPE_ORDER("Tipe (Pemasukan dulu)",
            Comparator.comparing(Transaction::type));

    private final String label;
    private final Comparator<Transaction> comparator;

    SortOption(String label, Comparator<Transaction> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<Transaction> comparator() {
        return comparator;
    }
}
