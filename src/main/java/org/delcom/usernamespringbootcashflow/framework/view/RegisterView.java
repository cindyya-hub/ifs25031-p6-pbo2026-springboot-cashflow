package org.delcom.usernamespringbootcashflow.framework.view;

import org.delcom.usernamespringbootcashflow.domain.exception.DomainException;
import org.delcom.usernamespringbootcashflow.domain.exception.ValidationException;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;
import org.delcom.usernamespringbootcashflow.framework.auth.AuthSession;
import org.delcom.usernamespringbootcashflow.usecase.AuthUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("register")
@PageTitle("Daftar | Cashflow")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository users;

    public RegisterView(IUserRepository users, AuthUseCase auth) {
        this.users = users;
        setSizeFull();
        getElement().setAttribute("role", "main"); // landmark <main> (Axe: landmark-one-main, region)
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField fullName = new TextField("Nama lengkap");
        TextField username = new TextField("Username");
        PasswordField password = new PasswordField("Password");
        PasswordField confirm = new PasswordField("Konfirmasi password");
        fullName.setWidthFull();
        username.setWidthFull();
        password.setWidthFull();
        confirm.setWidthFull();

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Button submit = new Button("Daftar");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickListener(e -> {
            progress.setVisible(true);
            submit.setEnabled(false);
            try {
                if (!password.getValue().equals(confirm.getValue())) {
                    throw new ValidationException("Konfirmasi password tidak sama");
                }
                AuthSession.login(auth.register(username.getValue(), password.getValue(), fullName.getValue()));
                Notification.show("Registrasi berhasil", 3000, Notification.Position.TOP_END);
                UI.getCurrent().navigate(FinanceView.class);
            } catch (DomainException ex) {
                Notification n = Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_END);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            } finally {
                progress.setVisible(false);
                submit.setEnabled(true);
            }
        });

        PageCard card = new PageCard(new H1("Daftar Akun"), fullName, username, password, confirm, progress, submit,
                new Span("Sudah punya akun? "), new RouterLink("Masuk", LoginView.class));
        card.setWidth("380px");
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users).isPresent()) {
            event.forwardTo(FinanceView.class);
        }
    }
}