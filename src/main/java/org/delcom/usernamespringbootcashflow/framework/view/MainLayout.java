package org.delcom.usernamespringbootcashflow.framework.view;

import org.delcom.usernamespringbootcashflow.domain.entity.User;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;
import org.delcom.usernamespringbootcashflow.framework.auth.AuthSession;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import java.util.Optional;

/** Layout utama: sidebar + menu avatar + guard login global. */
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final IUserRepository users;
    private final SideNav nav = new SideNav();
    private final HorizontalLayout userSlot = new HorizontalLayout();

    public MainLayout(IUserRepository users) {
        this.users = users;
        setPrimarySection(Section.DRAWER);

        DrawerToggle toggle = new DrawerToggle();
        H1 title = new H1("Cashflow");
        title.addClassName("app-title");
        userSlot.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout header = new HorizontalLayout(toggle, title, userSlot);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.expand(title);
        header.addClassName("app-header");
        header.getElement().setAttribute("role", "banner");
        addToNavbar(header);

        nav.getElement().setAttribute("role", "navigation");
        nav.getElement().setAttribute("aria-label", "Menu utama");
        addToDrawer(nav);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Optional<User> current = AuthSession.currentUser(users);
        if (current.isEmpty()) {
            event.forwardTo(LoginView.class);
            return;
        }
        render(current.get());
    }

    private void render(User user) {
        nav.removeAll();
        nav.addItem(new SideNavItem("Transaksi", FinanceView.class, VaadinIcon.WALLET.create()));
        nav.addItem(new SideNavItem("Profil", ProfileView.class, VaadinIcon.USER.create()));
        if (user.isAdmin()) {
            nav.addItem(new SideNavItem("Pengguna", UsersView.class, VaadinIcon.USERS.create()));
            nav.addItem(new SideNavItem("Transaksi Pengguna", UserTransactionsView.class,
                    VaadinIcon.LIST.create()));
        }

        Avatar avatar = new Avatar(user.fullName());
        if (user.photoPath() != null) {
            avatar.setImage("/uploads/" + user.photoPath());
        }
        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);
        var root = menu.addItem(avatar);
        root.getSubMenu().addItem("Profil", e -> UI.getCurrent().navigate(ProfileView.class));
        root.getSubMenu().addItem("Keluar", e -> {
            AuthSession.logout();
            UI.getCurrent().getPage().setLocation("login");
        });

        userSlot.removeAll();
        userSlot.add(new Span(user.fullName()), menu);
    }
}