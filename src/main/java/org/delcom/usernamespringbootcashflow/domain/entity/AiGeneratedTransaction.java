package org.delcom.usernamespringbootcashflow.domain.entity;

/** Hasil generasi AI sebelum disimpan ke database. */
public record AiGeneratedTransaction(String description, long amount, TransactionType type) {
}
