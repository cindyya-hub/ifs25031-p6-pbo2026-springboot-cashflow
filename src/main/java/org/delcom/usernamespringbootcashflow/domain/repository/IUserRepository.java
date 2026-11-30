package org.delcom.usernamespringbootcashflow.domain.repository;

import org.delcom.usernamespringbootcashflow.domain.entity.User;
import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {

    Optional<User> findByUsername(String username);
}
