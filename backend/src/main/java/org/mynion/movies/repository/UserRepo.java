package org.mynion.movies.repository;

import org.mynion.movies.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.mynion.movies.enums.UserRole;
import java.util.List;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
    List<User> findAllByOrderByCreatedAtDesc();

    List<User> findByUsernameContainingIgnoreCaseOrderByCreatedAtDesc(
            String username
    );

    List<User> findByRoleOrderByCreatedAtDesc(
            UserRole role
    );

    List<User> findByUsernameContainingIgnoreCaseAndRoleOrderByCreatedAtDesc(
            String username,
            UserRole role
    );
}
