package com.example.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

	@Query(value = "SELECT * FROM Categories " +
              "WHERE name COLLATE Latin1_General_CI_AI LIKE %?1%",
       nativeQuery = true)
	Page<Category> findAllByNameLike(String keyword, Pageable pageable);

}