package com.quiz.service;

import com.quiz.dto.QuestionDto;
import com.quiz.dto.QuestionPublicDto;
import com.quiz.entity.Category;
import com.quiz.entity.Question;
import com.quiz.exception.BadRequestException;
import com.quiz.exception.ResourceNotFoundException;
import com.quiz.repository.CategoryRepository;
import com.quiz.repository.QuestionRepository;
import com.quiz.repository.QuizAnswerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final CategoryRepository categoryRepository;
    private final QuizAnswerRepository quizAnswerRepository;

    public QuestionService(QuestionRepository questionRepository,
                           CategoryRepository categoryRepository,
                           QuizAnswerRepository quizAnswerRepository) {
        this.questionRepository = questionRepository;
        this.categoryRepository = categoryRepository;
        this.quizAnswerRepository = quizAnswerRepository;
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> getAllQuestions(Long categoryId) {
        List<Question> questions = (categoryId != null)
                ? questionRepository.findByCategoryIdOrderByIdAsc(categoryId)
                : questionRepository.findAllByOrderByIdDesc();
        return questions.stream().map(this::toAdminDto).toList();
    }

    @Transactional(readOnly = true)
    public QuestionDto getQuestionById(Long id) {
        return toAdminDto(findQuestionOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<QuestionPublicDto> getQuizQuestionsByCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz category not found with id: " + categoryId));
        List<Question> questions = questionRepository.findByCategoryIdOrderByIdAsc(category.getId());
        if (questions.isEmpty()) {
            throw new BadRequestException("No questions are available in this category yet.");
        }
        return questions.stream().map(this::toPublicDto).toList();
    }

    @Transactional
    public QuestionDto createQuestion(QuestionDto dto) {
        Category category = findCategoryOrThrow(dto.getCategoryId());
        Question question = new Question();
        applyFields(question, dto, category);
        return toAdminDto(questionRepository.save(question));
    }

    @Transactional
    public QuestionDto updateQuestion(Long id, QuestionDto dto) {
        Question question = findQuestionOrThrow(id);
        Category category = findCategoryOrThrow(dto.getCategoryId());
        applyFields(question, dto, category);
        return toAdminDto(questionRepository.save(question));
    }

    @Transactional
    public void deleteQuestion(Long id) {
        Question question = findQuestionOrThrow(id);
        // Remove historical answer links before deleting question to satisfy FK constraints
        quizAnswerRepository.deleteByQuestionId(id);
        questionRepository.delete(question);
    }

    private void applyFields(Question question, QuestionDto dto, Category category) {
        question.setQuestionText(dto.getQuestionText().trim());
        question.setOptionA(dto.getOptionA().trim());
        question.setOptionB(dto.getOptionB().trim());
        question.setOptionC(dto.getOptionC().trim());
        question.setOptionD(dto.getOptionD().trim());
        question.setCorrectAnswer(dto.getCorrectAnswer().trim().toUpperCase());
        question.setCategory(category);
    }

    private Question findQuestionOrThrow(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + id));
    }

    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    private QuestionDto toAdminDto(Question q) {
        QuestionDto dto = new QuestionDto();
        dto.setId(q.getId());
        dto.setQuestionText(q.getQuestionText());
        dto.setOptionA(q.getOptionA());
        dto.setOptionB(q.getOptionB());
        dto.setOptionC(q.getOptionC());
        dto.setOptionD(q.getOptionD());
        dto.setCorrectAnswer(q.getCorrectAnswer());
        dto.setCategoryId(q.getCategory().getId());
        dto.setCategoryName(q.getCategory().getCategoryName());
        return dto;
    }

    private QuestionPublicDto toPublicDto(Question q) {
        return new QuestionPublicDto(
                q.getId(),
                q.getQuestionText(),
                q.getOptionA(),
                q.getOptionB(),
                q.getOptionC(),
                q.getOptionD(),
                q.getCategory().getId(),
                q.getCategory().getCategoryName()
        );
    }
}
