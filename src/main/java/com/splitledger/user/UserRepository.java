package com.splitledger.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data writes the implementation for us at startup.
 * JpaRepository already gives save, findById, findAll, delete ...
 * Methods below are "derived queries": Spring reads the method name and builds the SQL.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);      // SELECT * FROM users WHERE email = ?

    boolean existsByEmail(String email);
}
