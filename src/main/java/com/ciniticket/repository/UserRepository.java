package com.ciniticket.repository;

import com.ciniticket.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE LOWER(u.email) = LOWER(:email)")
    boolean existsByEmail(@Param("email") String email);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = com.ciniticket.enums.RoleName.ROLE_USER ORDER BY u.createdAt DESC")
    List<User> findAllCustomers();

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = com.ciniticket.enums.RoleName.ROLE_USER AND LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<User> searchCustomers(@Param("keyword") String keyword);
}
