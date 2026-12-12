package com.test.serverapp.repository;

import com.test.serverapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    @Query("select distinct u from User u left join fetch u.roles r left join fetch r.privileges where u.email = :email")
    Optional<User> findByEmailEager(@Param("email") String email);
}
