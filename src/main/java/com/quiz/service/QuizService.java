package com.quiz.service;

import com.quiz.dto.AnswerSubmissionDto;
import com.quiz.dto.QuizAnswerReviewDto;
import com.quiz.dto.QuizResultDto;
import com.quiz.dto.QuizSubmissionDto;
import com.quiz.entity.*;
import com.quiz.exception.BadRequestException;
import com.quiz.exception.ResourceNotFoundException;
import com.quiz.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class QuizService {

    private static final Set<String> VALID_OPTIONS = Set.of("A", "B", "C", "D");

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public QuizService(UserRepository userRepository,
                       CategoryRepository categoryRepository,
                       QuestionRepository questionRepository,
                       QuizAttemptRepository quizAttemptRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    @Transactional
    public QuizResultDto submitQuiz(String userEmail, QuizSubmissionDto submission) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Category category = categoryRepository.findById(submission.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + submission.getCategoryId()));

        List<Question> questions = questionRepository.findByCategoryIdOrderByIdAsc(category.getId());
        if (questions.isEmpty()) {
            throw new BadRequestException("Cannot submit quiz for a category with no questions.");
        }

        Map<Long, String> submittedAnswers = new HashMap<>();
        if (submission.getAnswers() != null) {
            for (AnswerSubmissionDto ans : submission.getAnswers()) {
                if (ans.getQuestionId() != null) {
                    submittedAnswers.put(ans.getQuestionId(), normalizeAnswer(ans.getSelectedAnswer()));
                }
            }
        }

        QuizAttempt attempt = new QuizAttempt();
        attempt.setUser(user);
        attempt.setCategory(category);
        attempt.setAttemptedAt(LocalDateTime.now());

        int correctCount = 0;
        List<QuizAnswer> answerEntities = new ArrayList<>();

        for (Question question : questions) {
            String selected = submittedAnswers.get(question.getId());
            boolean isCorrect = selected != null && selected.equalsIgnoreCase(question.getCorrectAnswer());
            if (isCorrect) {
                correctCount++;
            }

            QuizAnswer quizAnswer = new QuizAnswer();
            quizAnswer.setAttempt(attempt);
            quizAnswer.setQuestion(question);
            quizAnswer.setSelectedAnswer(selected);
            quizAnswer.setCorrect(isCorrect);
            answerEntities.add(quizAnswer);
        }

        int totalQuestions = questions.size();
        int wrongCount = totalQuestions - correctCount;
        double percentage = Math.round(((correctCount * 100.0) / totalQuestions) * 100.0) / 100.0;

        attempt.setTotalQuestions(totalQuestions);
        attempt.setCorrectAnswers(correctCount);
        attempt.setWrongAnswers(wrongCount);
        attempt.setScore(correctCount);
        attempt.setPercentage(percentage);
        attempt.setAnswers(answerEntities);

        QuizAttempt saved = quizAttemptRepository.save(attempt);
        return toResultDto(saved, true);
    }

    @Transactional(readOnly = true)
    public QuizResultDto getAttemptResult(Long attemptId, String requesterEmail, boolean isAdmin) {
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found with id: " + attemptId));

        if (!isAdmin && !attempt.getUser().getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new AccessDeniedException("You can only view your own quiz results.");
        }

        return toResultDto(attempt, true);
    }

    @Transactional(readOnly = true)
    public List<QuizResultDto> getUserAttempts(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return quizAttemptRepository.findByUserIdOrderByAttemptedAtDesc(user.getId())
                .stream()
                .map(attempt -> toResultDto(attempt, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuizResultDto> getAllAttempts() {
        return quizAttemptRepository.findAllByOrderByAttemptedAtDesc()
                .stream()
                .map(attempt -> toResultDto(attempt, false))
                .toList();
    }

    private String normalizeAnswer(String answer) {
        if (answer == null || answer.isBlank()) {
            return null;
        }
        String upper = answer.trim().toUpperCase();
        return VALID_OPTIONS.contains(upper) ? upper : null;
    }

    private QuizResultDto toResultDto(QuizAttempt attempt, boolean includeAnswers) {
        QuizResultDto dto = new QuizResultDto();
        dto.setAttemptId(attempt.getId());
        dto.setUserId(attempt.getUser().getId());
        dto.setUserName(attempt.getUser().getName());
        dto.setUserEmail(attempt.getUser().getEmail());
        dto.setCategoryId(attempt.getCategory().getId());
        dto.setCategoryName(attempt.getCategory().getCategoryName());
        dto.setTotalQuestions(attempt.getTotalQuestions());
        dto.setCorrectAnswers(attempt.getCorrectAnswers());
        dto.setWrongAnswers(attempt.getWrongAnswers());
        dto.setScore(attempt.getScore());
        dto.setPercentage(attempt.getPercentage());
        dto.setPerformanceMessage(buildPerformanceMessage(attempt.getPercentage()));
        dto.setAttemptedAt(attempt.getAttemptedAt());

        if (includeAnswers) {
            List<QuizAnswerReviewDto> reviews = attempt.getAnswers().stream().map(ans -> {
                Question q = ans.getQuestion();
                QuizAnswerReviewDto review = new QuizAnswerReviewDto();
                review.setQuestionId(q.getId());
                review.setQuestionText(q.getQuestionText());
                review.setOptionA(q.getOptionA());
                review.setOptionB(q.getOptionB());
                review.setOptionC(q.getOptionC());
                review.setOptionD(q.getOptionD());
                review.setSelectedAnswer(ans.getSelectedAnswer());
                review.setCorrectAnswer(q.getCorrectAnswer());
                review.setCorrect(ans.isCorrect());
                return review;
            }).toList();
            dto.setAnswers(reviews);
        }

        return dto;
    }

    private String buildPerformanceMessage(double percentage) {
        if (percentage >= 85) {
            return "Outstanding! Excellent mastery of the subject.";
        } else if (percentage >= 70) {
            return "Great job! You have a solid understanding.";
        } else if (percentage >= 50) {
            return "Good effort! Keep practicing to improve your score.";
        } else {
            return "Needs improvement. Review the topics and try again!";
        }
    }
}
