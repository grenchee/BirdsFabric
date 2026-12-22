package com.Grenche.BirdsFactory.Repository;

import com.Grenche.BirdsFactory.Entity.Company;
import com.Grenche.BirdsFactory.Entity.Enum.Role;
import com.Grenche.BirdsFactory.Entity.Order;
import com.Grenche.BirdsFactory.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserEmail(String UserEmail);

    Optional<User> findByCompany(Company company);

    @Query(value = """
        SELECT DISTINCT o.* FROM users o
        INNER JOIN user_user_role os ON o.userid = os.user_userid
        WHERE os.userrole = :role
        """, nativeQuery = true)
    Optional<User> findByRole(@Param("role") String role);

}
