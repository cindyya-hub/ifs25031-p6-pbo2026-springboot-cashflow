package org.delcom.usernamespringbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.usernamespringbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.usernamespringbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.usernamespringbootcashflow.adapter.repository.UserRepository;
import org.delcom.usernamespringbootcashflow.domain.entity.*;
import org.delcom.usernamespringbootcashflow.domain.exception.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseCaseTest {

    UserRepository userRepo;
    TransactionRepository txRepo;
    AuthUseCase auth;
    UserUseCase userUseCase;
    FinanceUseCase finance;
    FinanceAiUseCase financeAi;

    @BeforeEach
    void setUp() {
        userRepo = new UserRepository();
        txRepo = new TransactionRepository();
        auth = new AuthUseCase(userRepo);
        userUseCase = new UserUseCase(userRepo);
        finance = new FinanceUseCase(txRepo);
        financeAi = new FinanceAiUseCase(new InMemoryFinanceAiService(), finance);
    }

    @Test
    void registerAndLogin() throws Exception {
        User u = auth.register(" budi ", "rahasia", " Budi S ");
        assertEquals("budi", u.username());
        assertEquals("Budi S", u.fullName());
        assertEquals(Role.USER, u.role());
        assertEquals(u.id(), auth.login("budi", "rahasia").id());
    }

    @Test
    void registerValidation() throws Exception {
        assertThrows(ValidationException.class, () -> auth.register(null, "abcd", "N"));
        assertThrows(ValidationException.class, () -> auth.register(" ", "abcd", "N"));
        assertThrows(ValidationException.class, () -> auth.register("u", "abcd", null));
        assertThrows(ValidationException.class, () -> auth.register("u", "abcd", " "));
        assertThrows(ValidationException.class, () -> auth.register("u", null, "N"));
        assertThrows(ValidationException.class, () -> auth.register("u", "abc", "N"));
        auth.register("u", "abcd", "N");
        assertThrows(ValidationException.class, () -> auth.register("u", "abcd", "N"));
    }

    @Test
    void loginFailures() throws Exception {
        auth.register("u", "abcd", "N");
        assertThrows(ValidationException.class, () -> auth.login(null, "abcd"));
        assertThrows(ValidationException.class, () -> auth.login("tidak-ada", "abcd"));
        assertThrows(ValidationException.class, () -> auth.login("u", "salah"));
        assertThrows(ValidationException.class, () -> auth.login("u", null));
    }

    @Test
    void ensureRootAdminIsIdempotent() {
        auth.ensureRootAdmin("admin", "admin");
        auth.ensureRootAdmin("admin", "admin");
        assertEquals(1, userRepo.findAll().size());
        assertEquals(Role.ADMIN, userRepo.findByUsername("admin").orElseThrow().role());
    }

    @Test
    void userUseCase() throws Exception {
        User u = auth.register("u", "abcd", "Lama");
        assertEquals(1, userUseCase.listUsers().size());
        assertEquals("u", userUseCase.getUser(u.id()).username());
        assertThrows(EntityNotFoundException.class, () -> userUseCase.getUser(99));

        User same = userUseCase.updateProfile(u.id(), " Baru ", null);
        assertEquals("Baru", same.fullName());
        assertEquals(u.passwordHash(), same.passwordHash());
        assertEquals(u.passwordHash(), userUseCase.updateProfile(u.id(), "Baru", "  ").passwordHash());
        assertNotEquals(u.passwordHash(), userUseCase.updateProfile(u.id(), "Baru", "passbaru").passwordHash());
        assertThrows(ValidationException.class, () -> userUseCase.updateProfile(u.id(), " ", null));
        assertThrows(ValidationException.class, () -> userUseCase.updateProfile(u.id(), null, null));
        assertThrows(ValidationException.class, () -> userUseCase.updateProfile(u.id(), "N", "abc"));
        assertThrows(EntityNotFoundException.class, () -> userUseCase.updateProfile(99, "N", null));
        assertEquals("f.png", userUseCase.updatePhoto(u.id(), "f.png").photoPath());
        assertThrows(EntityNotFoundException.class, () -> userUseCase.updatePhoto(99, "f.png"));
    }

    @Test
    void addValidation() {
        TransactionType in = TransactionType.INCOME;
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, null, 10L, in, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, " ", 10L, in, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", 0L, in, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", -5L, in, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", 10L, null, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", (String) null, in, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", " ", in, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", "abc", in, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", "12.5", in, null));
        assertEquals(0, txRepo.findAll().size());
    }

    @Test
    void addGetDeleteAndOwnership() throws Exception {
        Transaction t = finance.addTransaction(1, " Gaji ", " 5000 ", TransactionType.INCOME, " ");
        assertEquals("Gaji", t.description());
        assertEquals(5000, t.amount());
        assertNull(t.proofPath());
        assertEquals("b.png", finance.addTransaction(1, "x", 1L, TransactionType.EXPENSE, "b.png").proofPath());

        assertEquals(t.id(), finance.getTransaction(t.id()).id());
        assertThrows(ValidationException.class, () -> finance.getTransaction(0));
        assertThrows(EntityNotFoundException.class, () -> finance.getTransaction(999));

        assertThrows(ValidationException.class, () -> finance.deleteTransaction(2, t.id()));
        finance.deleteTransaction(1, t.id());
        assertThrows(EntityNotFoundException.class, () -> finance.deleteTransaction(1, t.id()));

        Transaction other = finance.addTransaction(1, "y", 2L, TransactionType.INCOME, null);
        assertEquals("p.png", finance.updateProof(1, other.id(), "p.png").proofPath());
        assertThrows(ValidationException.class, () -> finance.updateProof(2, other.id(), "q.png"));
    }

    @Test
    void listFilterSortAndBalance() throws Exception {
        finance.addTransaction(1, "Gaji bulanan", 5_000_000L, TransactionType.INCOME, null);
        finance.addTransaction(1, "Makan siang", 25_000L, TransactionType.EXPENSE, null);
        finance.addTransaction(2, "Punya orang lain", 1L, TransactionType.INCOME, null);

        assertEquals(2, finance.listTransactions(1).size());
        assertEquals(2, finance.listTransactions(1, "  ", null, null).size());
        assertEquals(1, finance.listTransactions(1, "MAKAN", TransactionTypeFilter.ALL, SortOption.OLDEST_FIRST).size());
        assertEquals(1, finance.listTransactions(1, null, TransactionTypeFilter.INCOME, null).size());
        assertEquals(0, finance.listTransactions(1, "makan", TransactionTypeFilter.INCOME, null).size());
        assertEquals("Gaji bulanan",
                finance.listTransactions(1, null, null, SortOption.AMOUNT_HIGHEST).get(0).description());

        Balance b = finance.getBalance(1);
        assertEquals(2, b.count());
        assertEquals(5_000_000L, b.totalIncome());
        assertEquals(25_000L, b.totalExpense());
        assertEquals(4_975_000L, b.balance());
        assertEquals(0L, finance.getBalance(99).balance());
    }

    @Test
    void aiUseCase() throws Exception {
        assertThrows(ValidationException.class, () -> financeAi.generateTransactions(null));
        assertThrows(ValidationException.class, () -> financeAi.generateTransactions("  "));
        List<AiGeneratedTransaction> items = financeAi.generateTransactions(" beli kopi ");
        assertEquals(2, items.size());
        assertEquals("beli kopi", items.get(0).description());

        assertEquals(2, financeAi.saveGeneratedTransactions(1, items).size());
        assertEquals(2, txRepo.findByUserId(1).size());
        assertThrows(ValidationException.class, () -> financeAi.saveGeneratedTransactions(1, null));
        assertThrows(ValidationException.class, () -> financeAi.saveGeneratedTransactions(1, List.of()));
    }
}
