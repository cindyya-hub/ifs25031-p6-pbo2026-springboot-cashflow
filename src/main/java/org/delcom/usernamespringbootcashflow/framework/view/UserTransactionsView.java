package org.delcom.usernamespringbootcashflow.framework.view;

import org.delcom.usernamespringbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.usernamespringbootcashflow.domain.entity.Balance;
import org.delcom.usernamespringbootcashflow.domain.entity.Transaction;
import org.delcom.usernamespringbootcashflow.domain.entity.User;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;
import org.delcom.usernamespringbootcashflow.framework.auth.AuthSession;
import org.delcom.usernamespringbootcashflow.usecase.FinanceUseCase;
import org.delcom.usernamespringbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Optional;

/** (ADMIN) transaksi milik pengguna lain, read-only. Opsional: ?userId=ID. */
@Route(value = "user-transactions", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna | Cashflow")
public class UserTransactionsView extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final FinanceUseCase finance;
    private final FinancePresenter presenter;

    private final ComboBox<User> userSelect = new ComboBox<>("Pengguna");
    private final Span balanceInfo = new Span();
    private final Grid<Transaction> grid = new Grid<>();

    public UserTransactionsView(IUserRepository users, UserUseCase userUseCase, FinanceUseCase finance,
                                FinancePresenter presenter) {
        this.users = users;
        this.userUseCase = userUseCase;
        this.finance = finance;
        this.presenter = presenter;
        setSizeFull();
        getElement().setAttribute("role", "main"); // landmark <main> (Axe: landmark-one-main, region)

        userSelect.setItemLabelGenerator(u -> u.fullName() + " (" + u.username() + ")");
        userSelect.setWidth("320px");
        userSelect.addValueChangeListener(e -> load(e.getValue()));

        balanceInfo.addClassName("summary-value");
        GridStyles.apply(grid);
        GridStyles.addTransactionColumns(grid, presenter);
        add(userSelect, balanceInfo, grid);
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Optional<User> current = AuthSession.currentUser(users);
        if (current.isEmpty()) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!current.get().isAdmin()) {
            event.forwardTo(FinanceView.class);
            return;
        }
        userSelect.setItems(userUseCase.listUsers());
        event.getLocation().getQueryParameters().getSingleParameter("userId").ifPresent(id -> {
            try {
                userSelect.setValue(userUseCase.getUser(Integer.parseInt(id)));
            } catch (Exception ignored) {
                // userId tidak valid: biarkan pilihan kosong
            }
        });
    }

    private void load(User user) {
        if (user == null) {
            grid.setItems(java.util.List.of());
            balanceInfo.setText("");
            return;
        }
        grid.setItems(finance.listTransactions(user.id()));
        Balance b = finance.getBalance(user.id());
        balanceInfo.setText(presenter.formatBalance(b) + "  (Pemasukan " + presenter.formatMoney(b.totalIncome())
                + ", Pengeluaran " + presenter.formatMoney(b.totalExpense()) + ")");
    }
}