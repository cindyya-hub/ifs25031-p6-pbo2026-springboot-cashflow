package org.delcom.usernamespringbootcashflow.framework.view;

import org.delcom.usernamespringbootcashflow.domain.exception.DomainException;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;
import org.delcom.usernamespringbootcashflow.framework.auth.AuthSession;
import org.delcom.usernamespringbootcashflow.usecase.AuthUseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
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

@Route("login")
@PageTitle("Masuk | Cashflow")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository users;

    public LoginView(IUserRepository users, AuthUseCase auth) {
        this.users = users;
        setSizeFull();
        getElement().setAttribute("role", "main"); // landmark <main> (Axe: landmark-one-main, region)
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        PasswordField password = new PasswordField("Password");
        username.setWidthFull();
        password.setWidthFull();
        setNativeInputId(username, "login-username");
        setNativeInputId(password, "login-password");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Button submit = new Button("Masuk");
        submit.setId("login-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(e -> {
            progress.setVisible(true);
            submit.setEnabled(false);
            try {
                AuthSession.login(auth.login(username.getValue(), password.getValue()));
                UI.getCurrent().navigate(FinanceView.class);
            } catch (DomainException ex) {
                Notification n = Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_END);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            } finally {
                progress.setVisible(false);
                submit.setEnabled(true);
            }
        });

        PageCard card = new PageCard(new H1("Masuk ke Cashflow"), username, password, progress, submit,
                new Span("Belum punya akun? "), new RouterLink("Daftar", RegisterView.class));
        card.setWidth("380px");
        add(card);
    }

    /** setId bawaan Vaadin menempel di wrapper; ID harus berada di <input> native agar bisa diotomasi. */
    private static void setNativeInputId(Component field, String id) {
        field.addAttachListener(e -> field.getElement().executeJs(
                "const el = this; const set = () => { if (el.inputElement) { el.inputElement.id = $0; } };"
                        + " set(); setTimeout(set, 200);", id));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users).isPresent()) {
            event.forwardTo(FinanceView.class);
        }
    }
}