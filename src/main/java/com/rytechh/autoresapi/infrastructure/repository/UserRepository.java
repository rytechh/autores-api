package com.rytechh.autoresapi.infrastructure.repository;

import com.rytechh.autoresapi.infrastructure.entity.UserAccount;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmail(String email);
}
