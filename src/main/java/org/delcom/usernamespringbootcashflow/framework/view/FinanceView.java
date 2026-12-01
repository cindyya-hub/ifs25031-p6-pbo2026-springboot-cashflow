package org.delcom.usernamespringbootcashflow.framework.view;

import org.delcom.usernamespringbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.usernamespringbootcashflow.adapter.storage.FileStorage;
import org.delcom.usernamespringbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.usernamespringbootcashflow.domain.entity.Balance;
import org.delcom.usernamespringbootcashflow.domain.entity.SortOption;
import org.delcom.usernamespringbootcashflow.domain.entity.Transaction;
import org.delcom.usernamespringbootcashflow.domain.entity.TransactionType;
import org.delcom.usernamespringbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.usernamespringbootcashflow.domain.entity.User;
import org.delcom.usernamespringbootcashflow.domain.exception.DomainException;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;
import org.delcom.usernamespringbootcashflow.framework.auth.AuthSession;
import org.delcom.usernamespringbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.usernamespringbootcashflow.usecase.FinanceUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Transaksi | Cashflow")
public class FinanceView extends VerticalLayout {

    private record UploadedFile(String name, byte[] data) {
    }

    private record AiResult(List<AiGeneratedTransaction> items, String error) {
    }

    private final FinanceUseCase finance;
    private final FinanceAiUseCase financeAi;
    private final FinancePresenter presenter;
    private final IUserRepository users;
    private final FileStorage storage;

    private final Div summary = new Div();
    private final TextField search = new TextField();
    private final Select<TransactionTypeFilter> typeFilter = new Select<>();
    private final Select<SortOption> sort = new Select<>();
    private final Grid<Transaction> grid = new Grid<>();
    private User current;

    public FinanceView(FinanceUseCase finance, FinanceAiUseCase financeAi, FinancePresenter presenter,
                       IUserRepository users, FileStorage storage) {
        this.finance = finance;
        this.financeAi = financeAi;
        this.presenter = presenter;
        this.users = users;
        this.storage = storage;
        setSizeFull();
        getElement().setAttribute("role", "main"); // landmark <main> (Axe: landmark-one-main, region)

        summary.addClassName("summary-cards");

        search.setPlaceholder("Cari keterangan...");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());

        typeFilter.setItems(TransactionTypeFilter.values());
        typeFilter.setItemLabelGenerator(TransactionTypeFilter::label);
        typeFilter.setValue(TransactionTypeFilter.ALL);
        typeFilter.addValueChangeListener(e -> refresh());

        sort.setItems(SortOption.values());
        sort.setItemLabelGenerator(SortOption::label);
        sort.setValue(SortOption.NEWEST_FIRST);
        sort.setWidth("220px");
        sort.addValueChangeListener(e -> refresh());

        Button reload = new Button("Muat ulang", e -> refresh());
        Button ai = new Button("Generate AI", e -> openAiDialog());
        Button income = new Button("Tambah Pemasukan", e -> openForm(TransactionType.INCOME));
        Button expense = new Button("Tambah Pengeluaran", e -> openForm(TransactionType.EXPENSE));
        income.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_PRIMARY);
        expense.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        ai.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        HorizontalLayout toolbar = new HorizontalLayout(search, typeFilter, sort, reload, ai, income, expense);
        toolbar.setWidthFull();
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");

        GridStyles.apply(grid);
        GridStyles.addTransactionColumns(grid, presenter);
        grid.addComponentColumn(t -> {
            Button delete = new Button("Hapus", e -> openDelete(t));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            return delete;
        }).setHeader("Tindakan").setAutoWidth(true).setFlexGrow(0);

        add(summary, toolbar, grid);
        expand(grid);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        current = AuthSession.currentUser(users).orElse(null);
        if (current != null) {
            refresh();
        }
    }

    private void refresh() {
        if (current == null) {
            return;
        }
        grid.setItems(finance.listTransactions(current.id(), search.getValue(), typeFilter.getValue(),
                sort.getValue()));
        Balance b = finance.getBalance(current.id());
        summary.removeAll();
        summary.add(
                card("Total Transaksi", String.valueOf(b.count()), "neutral"),
                card("Pemasukan", presenter.formatMoney(b.totalIncome()), "income"),
                card("Pengeluaran", presenter.formatMoney(b.totalExpense()), "expense"),
                card("Saldo", presenter.formatMoney(b.balance()), b.balance() >= 0 ? "income" : "expense"));
    }

    private Div card(String label, String value, String kind) {
        Span l = new Span(label);
        l.addClassName("summary-label");
        Span v = new Span(value);
        v.addClassName("summary-value");
        Div card = new Div(l, v);
        card.addClassNames("summary-card", "summary-" + kind);
        return card;
    }

    private void toast(String message, boolean error) {
        Notification n = Notification.show(message, 3500, Notification.Position.TOP_END);
        if (error) {
            n.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    // ---------- Form tambah transaksi ----------
    private void openForm(TransactionType type) {
        AppDialog dialog = new AppDialog("Tambah " + type.label());
        dialog.setWidth("460px");
        TextField description = new TextField("Keterangan");
        TextField amount = new TextField("Jumlah (Rp)");
        description.setWidthFull();
        amount.setWidthFull();

        AtomicReference<UploadedFile> uploaded = new AtomicReference<>();
        Upload upload = new Upload(UploadHandler.inMemory(
                (metadata, data) -> uploaded.set(new UploadedFile(metadata.fileName(), data))));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setDropLabel(new Span("Bukti transaksi (opsional)"));

        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.setVisible(false);

        Button cancel = new Button("Batal", e -> dialog.close());
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            bar.setVisible(true);
            save.setEnabled(false);
            try {
                String proof = null;
                UploadedFile file = uploaded.get();
                if (file != null) {
                    proof = storage.store(file.name(), new ByteArrayInputStream(file.data()));
                }
                Transaction saved = finance.addTransaction(current.id(), description.getValue(),
                        amount.getValue(), type, proof);
                toast(presenter.addedMessage(saved), false);
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                toast(ex.getMessage(), true);
            } catch (IOException ex) {
                toast("Gagal menyimpan bukti: " + ex.getMessage(), true);
            } finally {
                bar.setVisible(false);
                save.setEnabled(true);
            }
        });

        dialog.add(new VerticalLayout(description, amount, upload, bar));
        dialog.addAction(cancel, save);
        dialog.open();
    }

    // ---------- Hapus ----------
    private void openDelete(Transaction t) {
        AppDialog dialog = new AppDialog("Konfirmasi Hapus");
        dialog.add(new Span("Hapus transaksi \"" + t.description() + "\" ("
                + presenter.formatMoney(t.amount()) + ")?"));
        Button cancel = new Button("Batal", e -> dialog.close());
        Button confirm = new Button("Hapus");
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirm.addClickListener(e -> {
            try {
                finance.deleteTransaction(current.id(), t.id());
                toast(presenter.deletedMessage(t), false);
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                toast(ex.getMessage(), true);
            }
        });
        dialog.addAction(cancel, confirm);
        dialog.open();
    }

    // ---------- Generate AI ----------
    private void openAiDialog() {
        AppDialog dialog = new AppDialog("Generate AI");
        dialog.setWidth("680px");

        TextArea prompt = new TextArea("Catatan keuangan");
        prompt.setPlaceholder("Contoh: gajian 5 juta, beli makan siang 25 ribu, bayar listrik 350 ribu");
        prompt.setWidthFull();
        prompt.setMinHeight("120px");

        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.setVisible(false);

        Grid<AiGeneratedTransaction> preview = new Grid<>();
        preview.addColumn(AiGeneratedTransaction::description).setHeader("Keterangan").setFlexGrow(2);
        preview.addColumn(t -> presenter.formatMoney(t.amount())).setHeader("Jumlah");
        preview.addColumn(t -> t.type().label()).setHeader("Tipe");
        preview.setHeight("220px");
        preview.setVisible(false);

        List<AiGeneratedTransaction> generated = new ArrayList<>();
        Button close = new Button("Tutup", e -> dialog.close());
        Button process = new Button("Proses AI");
        Button add = new Button("Tambahkan ke Catatan");
        add.setEnabled(false);
        process.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        process.addClickListener(e -> {
            String text = prompt.getValue();
            UI ui = UI.getCurrent();
            bar.setVisible(true);
            process.setEnabled(false);
            add.setEnabled(false);
            ui.setPollInterval(400); // ambil hasil tanpa @Push
            CompletableFuture.supplyAsync(() -> runAi(text)).thenAccept(result -> ui.access(() -> {
                ui.setPollInterval(-1);
                bar.setVisible(false);
                process.setEnabled(true);
                if (result.error() != null) {
                    toast(result.error(), true);
                    return;
                }
                generated.clear();
                generated.addAll(result.items());
                preview.setItems(generated);
                preview.setVisible(true);
                add.setEnabled(true);
            }));
        });

        add.addClickListener(e -> {
            try {
                financeAi.saveGeneratedTransactions(current.id(), generated);
                toast(generated.size() + " transaksi ditambahkan", false);
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                toast(ex.getMessage(), true);
            }
        });

        dialog.add(new VerticalLayout(prompt, bar, preview));
        dialog.addAction(close, process, add);
        dialog.open();
    }

    private AiResult runAi(String text) {
        try {
            return new AiResult(financeAi.generateTransactions(text), null);
        } catch (DomainException ex) {
            return new AiResult(List.of(), ex.getMessage());
        } catch (RuntimeException ex) {
            return new AiResult(List.of(), "Layanan AI bermasalah: " + ex.getMessage());
        }
    }
}