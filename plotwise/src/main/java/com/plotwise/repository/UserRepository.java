package com.plotwise.repository;

import com.plotwise.model.AccountStatus;
import com.plotwise.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleOrderByCreatedAtDesc(String role);

    List<User> findByAccountStatusOrderByCreatedAtDesc(AccountStatus accountStatus);

    long countByRole(String role);
}
