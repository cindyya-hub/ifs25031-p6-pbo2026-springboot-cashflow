package org.delcom.usernamespringbootcashflow.domain.repository;

import org.delcom.usernamespringbootcashflow.domain.entity.Transaction;
import java.util.List;

public interface ITransactionRepository extends IRepository<Transaction, Integer> {

    List<Transaction> findByUserId(int userId);
}
