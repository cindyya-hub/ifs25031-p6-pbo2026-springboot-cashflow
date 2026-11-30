package org.delcom.usernamespringbootcashflow.domain.entity;

import java.time.LocalDateTime;

/** Catatan keuangan milik satu pengguna. id == 0 berarti belum disimpan. */
public record Transaction(
        int id,
        int userId,
        String description,
        long amount,
        TransactionType type,
        String proofPath,
        LocalDateTime createdAt) {

    public Transaction withProofPath(String newProofPath) {
        return new Transaction(id, userId, description, amount, type, newProofPath, createdAt);
    }

    /** Nilai bertanda: pemasukan positif, pengeluaran negatif. */
    public long signedAmount() {
        return type == TransactionType.INCOME ? amount : -amount;
    }
}
