package org.delcom.usernamespringbootcashflow.adapter.ai;

import org.delcom.usernamespringbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.usernamespringbootcashflow.domain.entity.TransactionType;
import org.delcom.usernamespringbootcashflow.domain.repository.IFinanceAiService;
import java.util.List;

/** Stub deterministik untuk unit test (tanpa jaringan). */
public class InMemoryFinanceAiService implements IFinanceAiService {

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) {
        return List.of(
                new AiGeneratedTransaction(prompt, 10000, TransactionType.EXPENSE),
                new AiGeneratedTransaction("Pemasukan dari " + prompt, 25000, TransactionType.INCOME));
    }
}
