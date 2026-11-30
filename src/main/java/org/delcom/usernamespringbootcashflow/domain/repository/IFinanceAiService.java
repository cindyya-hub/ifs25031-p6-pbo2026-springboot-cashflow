package org.delcom.usernamespringbootcashflow.domain.repository;

import org.delcom.usernamespringbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.usernamespringbootcashflow.domain.exception.DomainException;
import java.util.List;

/** Port AI: mengubah teks bebas menjadi daftar transaksi. */
public interface IFinanceAiService {

    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
