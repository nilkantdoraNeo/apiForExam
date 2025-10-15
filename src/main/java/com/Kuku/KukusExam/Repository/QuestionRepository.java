package com.Kuku.KukusExam.Repository;


import com.Kuku.KukusExam.Model.Question;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> { }
