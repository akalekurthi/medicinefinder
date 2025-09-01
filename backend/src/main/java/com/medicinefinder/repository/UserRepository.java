package com.medicinefinder.repository;

import com.medicinefinder.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByEmailAndIsActiveTrue(String email);
    
    List<User> findByRole(User.UserRole role);
    
    List<User> findByRoleAndIsActiveTrue(User.UserRole role);
    
    @Query("SELECT u FROM User u WHERE u.role = 'PHARMACY' AND u.isActive = true")
    List<User> findAllActivePharmacies();
    
    @Query("SELECT u FROM User u WHERE u.role = 'PHARMACY' AND u.isActive = true " +
           "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(u.latitude)) * " +
           "cos(radians(u.longitude) - radians(:longitude)) + sin(radians(:latitude)) * " +
           "sin(radians(u.latitude)))) <= :maxDistance")
    List<User> findNearbyPharmacies(@Param("latitude") Double latitude, 
                                   @Param("longitude") Double longitude, 
                                   @Param("maxDistance") Double maxDistance);
    
    @Query("SELECT u FROM User u WHERE u.role = 'PHARMACY' AND u.isActive = true " +
           "AND u.name LIKE %:name%")
    List<User> findPharmaciesByNameContaining(@Param("name") String name);
    
    boolean existsByEmail(String email);
    
    boolean existsByEmailAndIsActiveTrue(String email);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") User.UserRole role);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.isActive = true")
    long countByRoleAndIsActiveTrue(@Param("role") User.UserRole role);
} 