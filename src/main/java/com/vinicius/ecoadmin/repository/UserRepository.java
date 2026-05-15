package com.vinicius.ecoadmin.repository;

import com.vinicius.ecoadmin.dto.UserRevenueDTO;
import com.vinicius.ecoadmin.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
//import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    @Query("SELECT new com.vinicius.ecoadmin.dto.UserRevenueDTO(u.id, u.name, SUM(o.totalAmount)) " +
            "FROM Order o JOIN o.user u " +
            "GROUP BY u.id, u.name " +
            "ORDER BY SUM(o.totalAmount) DESC")
    List<UserRevenueDTO> findRevenuePerUser();
}
