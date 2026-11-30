package org.delcom.usernamespringbootcashflow.adapter.repository;

import org.delcom.usernamespringbootcashflow.domain.entity.Transaction;
import org.delcom.usernamespringbootcashflow.domain.entity.TransactionType;
import org.delcom.usernamespringbootcashflow.domain.repository.ITransactionRepository;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

public class JdbcTransactionRepository implements ITransactionRepository {

    private static final RowMapper<Transaction> MAPPER = (rs, i) -> new Transaction(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("description"),
            rs.getLong("amount"),
            TransactionType.valueOf(rs.getString("type")),
            rs.getString("proof_path"),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public JdbcTransactionRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public Transaction save(Transaction t) {
        if (t.id() == 0) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO transactions (user_id, description, amount, type, proof_path, created_at)"
                                + " VALUES (?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, t.userId());
                ps.setString(2, t.description());
                ps.setLong(3, t.amount());
                ps.setString(4, t.type().name());
                ps.setString(5, t.proofPath());
                ps.setTimestamp(6, Timestamp.valueOf(t.createdAt()));
                return ps;
            }, keys);
            int id = ((Number) keys.getKeys().get("id")).intValue();
            return new Transaction(id, t.userId(), t.description(), t.amount(), t.type(), t.proofPath(),
                    t.createdAt());
        }
        jdbc.update("UPDATE transactions SET description=?, amount=?, type=?, proof_path=? WHERE id=?",
                t.description(), t.amount(), t.type().name(), t.proofPath(), t.id());
        return t;
    }

    @Override
    public Optional<Transaction> findById(Integer id) {
        return jdbc.query("SELECT * FROM transactions WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Transaction> findAll() {
        return jdbc.query("SELECT * FROM transactions ORDER BY created_at DESC, id DESC", MAPPER);
    }

    @Override
    public List<Transaction> findBy(Predicate<Transaction> predicate) {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM transactions WHERE id = ?", id) > 0;
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return jdbc.query("SELECT * FROM transactions WHERE user_id = ? ORDER BY created_at DESC, id DESC",
                MAPPER, userId);
    }
}
