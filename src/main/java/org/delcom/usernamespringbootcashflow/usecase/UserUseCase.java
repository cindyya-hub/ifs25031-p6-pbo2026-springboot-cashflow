package org.delcom.usernamespringbootcashflow.usecase;

import org.delcom.usernamespringbootcashflow.domain.PasswordHasher;
import org.delcom.usernamespringbootcashflow.domain.entity.User;
import org.delcom.usernamespringbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.usernamespringbootcashflow.domain.exception.ValidationException;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;
import java.util.List;

public class UserUseCase {

    private final IUserRepository users;

    public UserUseCase(IUserRepository users) {
        this.users = users;
    }

    public List<User> listUsers() {
        return users.findAll();
    }

    public User getUser(int id) throws EntityNotFoundException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    /** newPassword boleh kosong = password tidak diubah. */
    public User updateProfile(int id, String fullName, String newPassword)
            throws EntityNotFoundException, ValidationException {
        User user = getUser(id);
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Nama lengkap wajib diisi");
        }
        String hash = user.passwordHash();
        if (newPassword != null && !newPassword.isBlank()) {
            if (newPassword.length() < 4) {
                throw new ValidationException("Password minimal 4 karakter");
            }
            hash = PasswordHasher.hash(newPassword);
        }
        return users.save(user.withProfile(fullName.trim(), hash));
    }

    public User updatePhoto(int id, String photoPath) throws EntityNotFoundException {
        return users.save(getUser(id).withPhotoPath(photoPath));
    }
}
