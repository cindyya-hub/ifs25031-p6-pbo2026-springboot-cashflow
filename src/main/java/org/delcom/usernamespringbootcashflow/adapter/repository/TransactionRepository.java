package org.delcom.usernamespringbootcashflow.adapter.repository;

import org.delcom.usernamespringbootcashflow.domain.entity.Transaction;
import org.delcom.usernamespringbootcashflow.domain.repository.ITransactionRepository;
import java.util.List;

public class TransactionRepository extends InMemoryRepository<Transaction> implements ITransactionRepository {

    @Override
    protected int idOf(Transaction entity) {
        return entity.id();
    }

    @Override
    protected Transaction withId(Transaction e, int id) {
        return new Transaction(id, e.userId(), e.description(), e.amount(), e.type(), e.proofPath(), e.createdAt());
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return findBy(t -> t.userId() == userId);
    }
}
