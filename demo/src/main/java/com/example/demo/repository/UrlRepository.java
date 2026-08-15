package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Url;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long>{

    Optional<Url> findByShortCode(String shortCode);

    @Modifying
    @Query("UPDATE Url u set u.clickCount = u.clickCount + 1 where u.id = :id")
    void incrementClickCount(@Param("id") Long id);
    
}