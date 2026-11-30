package org.delcom.usernamespringbootcashflow.framework.view;

import org.delcom.usernamespringbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.usernamespringbootcashflow.domain.entity.Transaction;
import org.delcom.usernamespringbootcashflow.domain.entity.TransactionType;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import java.util.Comparator;

/** Gaya grid konsisten + kolom transaksi yang dipakai bersama. */
public final class GridStyles {

    private GridStyles() {
    }

    public static void apply(Grid<?> grid) {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.setSizeFull();
        grid.setMinHeight("260px");
    }

    public static void addTransactionColumns(Grid<Transaction> grid, FinancePresenter presenter) {
        grid.addColumn(Transaction::id).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(Transaction::description).setHeader("Keterangan").setSortable(true).setFlexGrow(2);
        grid.addComponentColumn(t -> {
            Span span = new Span(presenter.formatMoney(t.amount()));
            span.addClassName(t.type() == TransactionType.INCOME ? "amount-income" : "amount-expense");
            return span;
        }).setHeader("Jumlah").setComparator(Comparator.comparingLong(Transaction::amount)).setAutoWidth(true);
        grid.addColumn(t -> t.type().label()).setHeader("Tipe").setSortable(true).setAutoWidth(true);
        grid.addComponentColumn(t -> {
            if (t.proofPath() == null) {
                return new Span("-");
            }
            String src = "/uploads/" + t.proofPath();
            Image thumb = new Image(src, "Bukti");
            thumb.setHeight("40px");
            thumb.addClassName("clickable");
            thumb.addClickListener(e -> new ImagePreviewDialog(src, "Bukti Transaksi").open());
            return thumb;
        }).setHeader("Bukti").setAutoWidth(true);
        grid.addColumn(t -> presenter.formatDate(t.createdAt())).setHeader("Waktu")
                .setComparator(Comparator.comparing(Transaction::createdAt)).setAutoWidth(true);
    }
}
