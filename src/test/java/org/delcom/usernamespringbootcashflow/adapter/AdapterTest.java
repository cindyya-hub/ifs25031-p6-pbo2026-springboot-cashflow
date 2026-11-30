package org.delcom.usernamespringbootcashflow.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.usernamespringbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.usernamespringbootcashflow.adapter.repository.*;
import org.delcom.usernamespringbootcashflow.adapter.storage.FileStorage;
import org.delcom.usernamespringbootcashflow.domain.entity.*;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

class AdapterTest {

    private static Transaction newTx(int userId, String d, long amount) {
        return new Transaction(0, userId, d, amount, TransactionType.INCOME, null, LocalDateTime.now());
    }

    private static User newUser(String name) {
        return new User(0, name, "hash", "Nama " + name, Role.USER, null);
    }

    @Test
    void inMemoryRepositories() {
        TransactionRepository repo = new TransactionRepository();
        Transaction a = repo.save(newTx(1, "a", 1));
        Transaction b = repo.save(newTx(2, "b", 2));
        assertEquals(1, a.id());
        assertEquals(2, b.id());
        assertEquals("a", repo.findById(1).orElseThrow().description());
        assertTrue(repo.findById(9).isEmpty());
        assertEquals(1, repo.findByUserId(1).size());
        repo.save(a.withProofPath("x.png"));
        assertEquals(2, repo.findAll().size());
        assertEquals("x.png", repo.findById(1).orElseThrow().proofPath());
        assertTrue(repo.deleteById(1));
        assertFalse(repo.deleteById(1));

        UserRepository users = new UserRepository();
        users.save(newUser("budi"));
        assertTrue(users.findByUsername("budi").isPresent());
        assertTrue(users.findByUsername("zzz").isEmpty());
    }

    @Test
    void jdbcRepositoriesOnH2() {
        DriverManagerDataSource ds = new DriverManagerDataSource(
                "jdbc:h2:mem:adaptertest;DB_CLOSE_DELAY=-1", "sa", "");
        SchemaInitializer.initialize(ds);
        SchemaInitializer.initialize(ds);

        JdbcUserRepository users = new JdbcUserRepository(ds);
        User saved = users.save(newUser("budi"));
        assertTrue(saved.id() > 0);
        assertEquals("budi", users.findByUsername("budi").orElseThrow().username());
        assertTrue(users.findByUsername("none").isEmpty());
        users.save(saved.withProfile("Baru", "h2").withPhotoPath("p.png"));
        User reloaded = users.findById(saved.id()).orElseThrow();
        assertEquals("Baru", reloaded.fullName());
        assertEquals("p.png", reloaded.photoPath());
        assertEquals(1, users.findAll().size());
        assertEquals(1, users.findBy(u -> u.username().equals("budi")).size());
        assertFalse(users.deleteById(9999));

        JdbcTransactionRepository repo = new JdbcTransactionRepository(ds);
        Transaction t1 = repo.save(new Transaction(0, saved.id(), "Lama", 100, TransactionType.INCOME, null,
                LocalDateTime.of(2026, 1, 1, 8, 0)));
        Transaction t2 = repo.save(new Transaction(0, saved.id(), "Baru", 50, TransactionType.EXPENSE, "b.png",
                LocalDateTime.of(2026, 1, 2, 8, 0)));
        assertEquals(t2.id(), repo.findByUserId(saved.id()).get(0).id());
        assertEquals(t2.id(), repo.findAll().get(0).id());
        assertEquals("b.png", repo.findById(t2.id()).orElseThrow().proofPath());
        assertTrue(repo.findById(9999).isEmpty());
        repo.save(t1.withProofPath("z.png"));
        assertEquals("z.png", repo.findById(t1.id()).orElseThrow().proofPath());
        assertEquals(1, repo.findBy(t -> t.amount() == 50).size());
        assertTrue(repo.deleteById(t1.id()));
        assertFalse(repo.deleteById(t1.id()));
        assertTrue(repo.deleteById(t2.id()));
        assertTrue(users.deleteById(saved.id()));
    }

    @Test
    void presenterFormats() {
        FinancePresenter p = new FinancePresenter();
        assertEquals("Rp 1,000,000.00", p.formatMoney(1_000_000));
        Transaction t = new Transaction(3, 1, "Gaji", 1_000_000, TransactionType.INCOME, null,
                LocalDateTime.of(2026, 3, 5, 9, 7));
        assertEquals("[3] Gaji | Rp 1,000,000.00 | [Pemasukan]", p.formatTransaction(t));
        assertEquals("Saldo: Rp 4,975,000.00", p.formatBalance(new Balance(2, 5_000_000, 25_000)));
        assertEquals("05 Mar 2026 09:07", p.formatDate(t.createdAt()));
        assertTrue(p.addedMessage(t).contains("Rp 1,000,000.00"));
        assertTrue(p.deletedMessage(t).contains("Gaji"));
    }

    @Test
    void fileStorage(@TempDir Path dir) throws Exception {
        FileStorage storage = new FileStorage(dir.resolve("up").toString());
        assertTrue(Files.isDirectory(storage.root()));
        String name = storage.store("Foto.PNG", new ByteArrayInputStream(new byte[] {1, 2, 3}));
        assertTrue(name.endsWith(".png"));
        assertEquals(3, Files.size(storage.root().resolve(name)));
        assertFalse(storage.store(null, new ByteArrayInputStream(new byte[0])).contains("."));
        assertFalse(storage.store("tanpa-ekstensi", new ByteArrayInputStream(new byte[0])).contains("."));
        assertFalse(storage.store("aneh.p/../x", new ByteArrayInputStream(new byte[0])).contains("/"));
    }
}
