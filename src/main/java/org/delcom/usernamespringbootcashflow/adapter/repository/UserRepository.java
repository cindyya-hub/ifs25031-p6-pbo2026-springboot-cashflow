package org.delcom.usernamespringbootcashflow.adapter.repository;

import org.delcom.usernamespringbootcashflow.domain.entity.User;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;
import java.util.Optional;

public class UserRepository extends InMemoryRepository<User> implements IUserRepository {

    @Override
    protected int idOf(User entity) {
        return entity.id();
    }

    @Override
    protected User withId(User e, int id) {
        return new User(id, e.username(), e.passwordHash(), e.fullName(), e.role(), e.photoPath());
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findBy(u -> u.username().equals(username)).stream().findFirst();
    }
}
