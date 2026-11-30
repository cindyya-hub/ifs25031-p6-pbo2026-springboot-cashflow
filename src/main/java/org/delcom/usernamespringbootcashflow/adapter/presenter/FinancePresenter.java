package org.delcom.usernamespringbootcashflow.adapter.presenter;

import org.delcom.usernamespringbootcashflow.domain.entity.Balance;
import org.delcom.usernamespringbootcashflow.domain.entity.Transaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format uang/teks untuk tampilan (bukan tanggung jawab entity). */
public class FinancePresenter {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.US);

    public String formatMoney(long amount) {
        return String.format(Locale.US, "Rp %,.2f", BigDecimal.valueOf(amount));
    }

    public String formatTransaction(Transaction t) {
        return "[" + t.id() + "] " + t.description() + " | " + formatMoney(t.amount())
                + " | [" + t.type().label() + "]";
    }

    public String formatBalance(Balance balance) {
        return "Saldo: " + formatMoney(balance.balance());
    }

    public String formatDate(LocalDateTime time) {
        return DATE.format(time);
    }

    public String addedMessage(Transaction t) {
        return t.type().label() + " berhasil ditambahkan: " + formatMoney(t.amount());
    }

    public String deletedMessage(Transaction t) {
        return "Transaksi [" + t.id() + "] " + t.description() + " dihapus";
    }
}
