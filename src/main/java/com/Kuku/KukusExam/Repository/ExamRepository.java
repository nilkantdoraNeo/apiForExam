package com.Kuku.KukusExam.Repository;

import com.Kuku.KukusExam.Model.Exam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;


public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByName(String name); // all exams with same name
    Optional<Exam> findByIdAndYear(Long id, Integer year); // exam by id & year

}
