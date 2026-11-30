package org.delcom.usernamespringbootcashflow.usecase;

import org.delcom.usernamespringbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.usernamespringbootcashflow.domain.entity.Transaction;
import org.delcom.usernamespringbootcashflow.domain.exception.DomainException;
import org.delcom.usernamespringbootcashflow.domain.exception.ValidationException;
import org.delcom.usernamespringbootcashflow.domain.repository.IFinanceAiService;
import java.util.ArrayList;
import java.util.List;

public class FinanceAiUseCase {

    private final IFinanceAiService ai;
    private final FinanceUseCase finance;

    public FinanceAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        this.ai = ai;
        this.finance = finance;
    }

    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Prompt wajib diisi");
        }
        return ai.generateTransactions(prompt.trim());
    }

    public List<Transaction> saveGeneratedTransactions(int userId, List<AiGeneratedTransaction> items)
            throws ValidationException {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Tidak ada transaksi untuk disimpan");
        }
        List<Transaction> saved = new ArrayList<>();
        for (AiGeneratedTransaction item : items) {
            saved.add(finance.addTransaction(userId, item.description(), item.amount(), item.type(), null));
        }
        return saved;
    }
}
