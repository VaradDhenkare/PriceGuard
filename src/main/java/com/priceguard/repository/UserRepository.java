package com.priceguard.repository;

import com.priceguard.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for User entities.
 *
 * JpaRepository<User, Long> gives you CRUD + pagination for free:
 *   - save(), findById(), findAll(), deleteById(), count(), etc.
 *
 * Custom methods use Spring Data's derived query mechanism —
 * method names are parsed into SQL automatically.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
