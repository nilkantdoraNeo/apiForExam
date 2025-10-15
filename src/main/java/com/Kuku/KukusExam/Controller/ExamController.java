package com.Kuku.KukusExam.Controller;

import com.Kuku.KukusExam.Model.Exam;
import com.Kuku.KukusExam.Model.Question;
import com.Kuku.KukusExam.Repository.ExamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class ExamController {

    @Autowired
    private ExamRepository examRepository;

    // GET /api/exams -> List of exams with available years
    @GetMapping("/exams")
    public List<Map<String, Object>> getExams() {
        List<Exam> allExams = examRepository.findAll();

        // Group exams by name and collect unique years
        Map<String, Map<String, Object>> examMap = new LinkedHashMap<>();

        for (Exam exam : allExams) {
            if (!examMap.containsKey(exam.getName())) {
                Map<String, Object> examInfo = new HashMap<>();
                examInfo.put("id", exam.getId());
                examInfo.put("name", exam.getName());
                examInfo.put("years", new TreeSet<Integer>());
                examMap.put(exam.getName(), examInfo);
            }

            // Add year to the set
            Set<Integer> years = (Set<Integer>) examMap.get(exam.getName()).get("years");
            years.add(exam.getYear());
        }

        return new ArrayList<>(examMap.values());
    }

    // GET /api/exams/{id}?year=YYYY -> Exam with questions
    @GetMapping("/exams/{id}")
    public Map<String, Object> getExam(@PathVariable("id") Long id, @RequestParam("year") Integer year) {
        Exam exam = examRepository.findByIdAndYear(id, year)
                .orElseThrow(() -> new RuntimeException("Exam not found with id: " + id + " and year: " + year));

        // Create response with exam details and questions
        Map<String, Object> response = new HashMap<>();
        response.put("id", exam.getId());
        response.put("name", exam.getName());
        response.put("year", exam.getYear());
        response.put("durationSeconds", exam.getDurationSeconds());

        // Add questions with images
        if (exam.getQuestions() != null) {
            List<Map<String, Object>> questions = exam.getQuestions().stream()
                    .map(this::convertQuestionToMap)
                    .collect(Collectors.toList());
            response.put("questions", questions);

            // Log questions for debugging
            System.out.println("=== EXAM QUESTIONS DEBUG ===");
            questions.forEach(q -> {
                System.out.println("Question ID: " + q.get("id"));
                System.out.println("Text: " + q.get("text"));
                System.out.println("Image URL: " + q.get("imageUrl"));
                System.out.println("Options: " + q.get("options"));
                System.out.println("---");
            });
        } else {
            response.put("questions", new ArrayList<>());
            System.out.println("No questions found for exam: " + id);
        }

        return response;
    }

    private Map<String, Object> convertQuestionToMap(Question question) {
        Map<String, Object> questionMap = new HashMap<>();
        questionMap.put("id", question.getId());
        questionMap.put("text", question.getText());
        questionMap.put("imageUrl", question.getImageUrl()); // Include image URL
        questionMap.put("options", question.getOptions());

        return questionMap;
    }

    // POST /api/exams/{id}/grade -> grading
    @PostMapping("/exams/{id}/grade")
    public Map<String, Object> gradeExam(@PathVariable("id") Long id, @RequestBody List<Map<String, Object>> answers) {
        System.out.println("Grading exam: " + id);
        System.out.println("Answers received: " + answers);

        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found with id: " + id));

        Map<Long, Question> questionMap = new HashMap<>();
        for (Question q : exam.getQuestions()) {
            questionMap.put(q.getId(), q);
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        int correctCount = 0;

        for (Map<String, Object> answer : answers) {
            Long questionId = ((Number) answer.get("questionId")).longValue();
            int selectedIndex = ((Number) answer.get("selectedIndex")).intValue();

            Question question = questionMap.get(questionId);
            if (question == null) {
                continue;
            }

            boolean isCorrect = question.getCorrectIndex() == selectedIndex;
            if (isCorrect) {
                correctCount++;
            }

            Map<String, Object> result = new HashMap<>();
            result.put("questionId", questionId);
            result.put("selectedIndex", selectedIndex);
            result.put("correctIndex", question.getCorrectIndex());
            result.put("isCorrect", isCorrect);
            resultList.add(result);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("results", resultList);
        response.put("correctCount", correctCount);
        response.put("total", exam.getQuestions().size());

        return response;
    }
}