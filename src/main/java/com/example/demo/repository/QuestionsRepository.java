package com.example.demo.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Question;

@Repository
public interface QuestionsRepository extends JpaRepository<Question, Integer>{
	
	List<Question> findByCategory(String category);

	@Query(value = "SELECT * FROM question q WHERE q.category = :category and q.difficultylevel = :difficultylevel ORDER BY RAND()", nativeQuery = true)
	List<Question> findRandomQuestionsByCategory(@Param("category") String category, @Param("difficultylevel") String difficultylevel,Pageable pageable);


}
