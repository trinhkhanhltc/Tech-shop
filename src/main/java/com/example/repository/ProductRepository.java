package com.example.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

	@Query(value = "SELECT * FROM Products " +
              "WHERE name COLLATE Latin1_General_CI_AI LIKE %?1%",
       nativeQuery = true)
	Page<Product> findAllByNameLike(String keyword, Pageable pageable);

	@Query(value = "SELECT * FROM Products " +
              "WHERE name COLLATE Latin1_General_CI_AI LIKE %?1% AND color LIKE %?2%",
       nativeQuery = true)
	Page<Product> findAllByNameLikeAndColorLike(String keyword, String color, Pageable pageable);

	@Query(value = "SELECT * FROM Products " +
              "WHERE name COLLATE Latin1_General_CI_AI LIKE %?1% AND category_id = ?2",
       nativeQuery = true)
	Page<Product> findAllByNameLikeAndCategoryId(String keyword, Long id, Pageable pageable);

	@Query(value = "SELECT * FROM Products " +
              "WHERE name COLLATE Latin1_General_CI_AI LIKE %?1% AND brand_id = ?2",
       nativeQuery = true)
	Page<Product> findAllByNameLikeAndBrandId(String keyword, Long id, Pageable pageable);
	
	List<Product> findAllByCategoryId(Long id);
	
	@Query(value = "SELECT "
			+ "c.name AS name, "
			+ "SUM(p.views) AS views "
			+ "FROM products p "
			+ "JOIN categories c ON p.category_id = c.id "
			+ "GROUP BY c.name", nativeQuery = true)
	List<Object[]> statisticsViewCategory();

}
