package org.delcom.usernamespringbootcashflow.framework.view;

import org.delcom.usernamespringbootcashflow.adapter.storage.FileStorage;
import org.delcom.usernamespringbootcashflow.domain.entity.User;
import org.delcom.usernamespringbootcashflow.domain.exception.DomainException;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;
import org.delcom.usernamespringbootcashflow.framework.auth.AuthSession;
import org.delcom.usernamespringbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | Cashflow")
public class ProfileView extends VerticalLayout {

    private record UploadedFile(String name, byte[] data) {
    }

    private final UserUseCase userUseCase;
    private final IUserRepository users;
    private final FileStorage storage;

    private final Avatar avatar = new Avatar();
    private final TextField username = new TextField("Username");
    private final TextField fullName = new TextField("Nama lengkap");
    private final PasswordField password = new PasswordField("Password baru (kosongkan bila tidak diubah)");
    private final ProgressBar progress = new ProgressBar();
    private final AtomicReference<UploadedFile> photo = new AtomicReference<>();
    private User current;

    public ProfileView(UserUseCase userUseCase, IUserRepository users, FileStorage storage) {
        this.userUseCase = userUseCase;
        this.users = users;
        this.storage = storage;
        getElement().setAttribute("role", "main"); // landmark <main> (Axe: landmark-one-main, region)

        username.setReadOnly(true);
        username.setWidthFull();
        fullName.setWidthFull();
        password.setWidthFull();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Upload upload = new Upload(UploadHandler.inMemory(
                (metadata, data) -> photo.set(new UploadedFile(metadata.fileName(), data))));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setDropLabel(new Span("Foto profil (opsional)"));

        Button save = new Button("Simpan Profil");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> save(save));

        PageCard card = new PageCard(new H2("Profil Saya"), avatar, username, fullName, password, upload,
                progress, save);
        card.setWidth("460px");
        add(card);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        current = AuthSession.currentUser(users).orElse(null);
        if (current != null) {
            username.setValue(current.username());
            fullName.setValue(current.fullName());
            avatar.setName(current.fullName());
            if (current.photoPath() != null) {
                avatar.setImage("/uploads/" + current.photoPath());
            }
        }
    }

    private void save(Button save) {
        progress.setVisible(true);
        save.setEnabled(false);
        try {
            userUseCase.updateProfile(current.id(), fullName.getValue(), password.getValue());
            UploadedFile file = photo.get();
            if (file != null) {
                String path = storage.store(file.name(), new ByteArrayInputStream(file.data()));
                userUseCase.updatePhoto(current.id(), path);
                photo.set(null);
            }
            Notification.show("Profil berhasil disimpan", 3000, Notification.Position.TOP_END);
            UI.getCurrent().getPage().reload(); // segarkan avatar di sidebar
        } catch (DomainException ex) {
            Notification n = Notification.show(ex.getMessage(), 3500, Notification.Position.TOP_END);
            n.addThemeVariants(NotificationVariant.LUMO_ERROR);
        } catch (IOException ex) {
            Notification n = Notification.show("Gagal menyimpan foto: " + ex.getMessage(), 3500,
                    Notification.Position.TOP_END);
            n.addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            progress.setVisible(false);
            save.setEnabled(true);
        }
    }
}