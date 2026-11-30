package org.delcom.usernamespringbootcashflow.usecase;

import org.delcom.usernamespringbootcashflow.domain.entity.Balance;
import org.delcom.usernamespringbootcashflow.domain.entity.SortOption;
import org.delcom.usernamespringbootcashflow.domain.entity.Transaction;
import org.delcom.usernamespringbootcashflow.domain.entity.TransactionType;
import org.delcom.usernamespringbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.usernamespringbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.usernamespringbootcashflow.domain.exception.ValidationException;
import org.delcom.usernamespringbootcashflow.domain.repository.ITransactionRepository;
import java.time.LocalDateTime;
import java.util.List;

public class FinanceUseCase {

    private final ITransactionRepository transactions;

    public FinanceUseCase(ITransactionRepository transactions) {
        this.transactions = transactions;
    }

    /** Versi input teks (dari form UI): jumlah divalidasi numerik. */
    public Transaction addTransaction(int userId, String description, String amountText,
                                      TransactionType type, String proofPath) throws ValidationException {
        return addTransaction(userId, description, parseAmount(amountText), type, proofPath);
    }

    public Transaction addTransaction(int userId, String description, long amount,
                                      TransactionType type, String proofPath) throws ValidationException {
        if (description == null || description.isBlank()) {
            throw new ValidationException("Keterangan wajib diisi");
        }
        if (amount <= 0) {
            throw new ValidationException("Jumlah harus lebih dari 0");
        }
        if (type == null) {
            throw new ValidationException("Tipe transaksi wajib dipilih");
        }
        String proof = proofPath == null || proofPath.isBlank() ? null : proofPath;
        return transactions.save(new Transaction(0, userId, description.trim(), amount, type, proof,
                LocalDateTime.now()));
    }

    public Transaction getTransaction(int id) throws ValidationException, EntityNotFoundException {
        if (id <= 0) {
            throw new ValidationException("ID transaksi tidak valid");
        }
        return transactions.findById(id).orElseThrow(() -> new EntityNotFoundException("Transaksi", id));
    }

    public void deleteTransaction(int requesterId, int id) throws ValidationException, EntityNotFoundException {
        Transaction transaction = getOwned(requesterId, id);
        transactions.deleteById(transaction.id());
    }

    public Transaction updateProof(int requesterId, int id, String proofPath)
            throws ValidationException, EntityNotFoundException {
        return transactions.save(getOwned(requesterId, id).withProofPath(proofPath));
    }

    public List<Transaction> listTransactions(int userId) {
        return listTransactions(userId, null, null, null);
    }

    public List<Transaction> listTransactions(int userId, String keyword, TransactionTypeFilter filter,
                                              SortOption sort) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        TransactionTypeFilter typeFilter = filter == null ? TransactionTypeFilter.ALL : filter;
        SortOption order = sort == null ? SortOption.NEWEST_FIRST : sort;
        return transactions.findByUserId(userId).stream()
                .filter(t -> kw.isEmpty() || t.description().toLowerCase().contains(kw))
                .filter(typeFilter::matches)
                .sorted(order.comparator())
                .toList();
    }

    public Balance getBalance(int userId) {
        List<Transaction> all = transactions.findByUserId(userId);
        long income = all.stream().filter(t -> t.type() == TransactionType.INCOME)
                .mapToLong(Transaction::amount).sum();
        long expense = all.stream().filter(t -> t.type() == TransactionType.EXPENSE)
                .mapToLong(Transaction::amount).sum();
        return new Balance(all.size(), income, expense);
    }

    private Transaction getOwned(int requesterId, int id) throws ValidationException, EntityNotFoundException {
        Transaction transaction = getTransaction(id);
        if (transaction.userId() != requesterId) {
            throw new ValidationException("Transaksi bukan milik Anda");
        }
        return transaction;
    }

    static long parseAmount(String text) throws ValidationException {
        if (text == null || text.isBlank()) {
            throw new ValidationException("Jumlah wajib diisi");
        }
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Jumlah harus berupa angka bulat");
        }
    }
}
