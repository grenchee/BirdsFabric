package com.Grenche.BirdsFactory.Repository;

import com.Grenche.BirdsFactory.Module.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserEmail(String UserEmail);

}
