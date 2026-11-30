package org.delcom.usernamespringbootcashflow.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.usernamespringbootcashflow.domain.entity.*;
import org.delcom.usernamespringbootcashflow.domain.exception.*;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class DomainTest {

    private static Transaction tx(int id, String d, long amount, TransactionType type, int minute) {
        return new Transaction(id, 1, d, amount, type, null, LocalDateTime.of(2026, 1, 1, 10, minute));
    }

    @Test
    void passwordHasher() {
        String hash = PasswordHasher.hash("admin");
        assertEquals(64, hash.length());
        assertTrue(PasswordHasher.verify("admin", hash));
        assertFalse(PasswordHasher.verify("salah", hash));
        assertFalse(PasswordHasher.verify(null, hash));
        assertThrows(IllegalStateException.class, () -> PasswordHasher.digest("x", "TIDAK-ADA"));
    }

    @Test
    void transactionAndBalance() {
        Transaction t = tx(1, "Gaji", 100, TransactionType.INCOME, 0);
        assertEquals(100, t.signedAmount());
        assertEquals(-50, tx(2, "Makan", 50, TransactionType.EXPENSE, 0).signedAmount());
        assertEquals("bukti.png", t.withProofPath("bukti.png").proofPath());
        assertEquals(70, new Balance(2, 100, 30).balance());
        assertEquals("Pemasukan", TransactionType.INCOME.label());
        assertEquals("Pengeluaran", TransactionType.EXPENSE.label());
    }

    @Test
    void userCopies() {
        User u = new User(1, "a", "h", "A", Role.ADMIN, null);
        assertTrue(u.isAdmin());
        assertFalse(new User(2, "b", "h", "B", Role.USER, null).isAdmin());
        assertEquals("Baru", u.withProfile("Baru", "h2").fullName());
        assertEquals("f.png", u.withPhotoPath("f.png").photoPath());
    }

    @Test
    void sortOptions() {
        List<Transaction> data = List.of(
                tx(1, "b", 30, TransactionType.EXPENSE, 1),
                tx(2, "A", 10, TransactionType.INCOME, 2),
                tx(3, "c", 20, TransactionType.EXPENSE, 3));
        assertEquals(List.of(3, 2, 1), ids(data, SortOption.NEWEST_FIRST));
        assertEquals(List.of(1, 2, 3), ids(data, SortOption.OLDEST_FIRST));
        assertEquals(List.of(1, 3, 2), ids(data, SortOption.AMOUNT_HIGHEST));
        assertEquals(List.of(2, 3, 1), ids(data, SortOption.AMOUNT_LOWEST));
        assertEquals(List.of(2, 1, 3), ids(data, SortOption.DESCRIPTION_AZ));
        assertEquals(2, ids(data, SortOption.TYPE_ORDER).get(0));
        for (SortOption o : SortOption.values()) {
            assertFalse(o.label().isBlank());
        }
    }

    private static List<Integer> ids(List<Transaction> data, SortOption option) {
        return data.stream().sorted(option.comparator()).map(Transaction::id).toList();
    }

    @Test
    void typeFilter() {
        Transaction in = tx(1, "x", 1, TransactionType.INCOME, 0);
        Transaction out = tx(2, "y", 1, TransactionType.EXPENSE, 0);
        assertTrue(TransactionTypeFilter.ALL.matches(in) && TransactionTypeFilter.ALL.matches(out));
        assertTrue(TransactionTypeFilter.INCOME.matches(in));
        assertFalse(TransactionTypeFilter.INCOME.matches(out));
        assertTrue(TransactionTypeFilter.EXPENSE.matches(out));
        assertFalse(TransactionTypeFilter.EXPENSE.matches(in));
        assertEquals("Pemasukan", TransactionTypeFilter.INCOME.label());
    }

    @Test
    void exceptions() {
        assertEquals("x", new DomainException("x").getMessage());
        assertEquals("v", new ValidationException("v").getMessage());
        assertTrue(new EntityNotFoundException("Transaksi", 7).getMessage().contains("7"));
        assertInstanceOf(DomainException.class, new ValidationException("v"));
        assertEquals("d", new AiGeneratedTransaction("d", 1, TransactionType.INCOME).description());
    }
}
