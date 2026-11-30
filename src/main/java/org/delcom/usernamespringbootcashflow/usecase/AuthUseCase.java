package org.delcom.usernamespringbootcashflow.usecase;

import org.delcom.usernamespringbootcashflow.domain.PasswordHasher;
import org.delcom.usernamespringbootcashflow.domain.entity.Role;
import org.delcom.usernamespringbootcashflow.domain.entity.User;
import org.delcom.usernamespringbootcashflow.domain.exception.ValidationException;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;

public class AuthUseCase {

    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) {
        this.users = users;
    }

    public User register(String username, String password, String fullName) throws ValidationException {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username wajib diisi");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Nama lengkap wajib diisi");
        }
        if (password == null || password.length() < 4) {
            throw new ValidationException("Password minimal 4 karakter");
        }
        String name = username.trim();
        if (users.findByUsername(name).isPresent()) {
            throw new ValidationException("Username sudah digunakan");
        }
        return users.save(new User(0, name, PasswordHasher.hash(password), fullName.trim(), Role.USER, null));
    }

    public User login(String username, String password) throws ValidationException {
        String name = username == null ? "" : username.trim();
        User user = users.findByUsername(name)
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
        if (!PasswordHasher.verify(password, user.passwordHash())) {
            throw new ValidationException("Username atau password salah");
        }
        return user;
    }

    /** Seed admin dari ROOT_USERNAME / ROOT_PASSWORD bila belum ada. */
    public void ensureRootAdmin(String username, String password) {
        if (users.findByUsername(username).isEmpty()) {
            users.save(new User(0, username, PasswordHasher.hash(password), "Administrator", Role.ADMIN, null));
        }
    }
}
