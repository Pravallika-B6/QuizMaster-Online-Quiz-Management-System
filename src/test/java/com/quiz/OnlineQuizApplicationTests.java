package com.quiz;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quiz.dto.AnswerSubmissionDto;
import com.quiz.dto.CategoryDto;
import com.quiz.dto.QuestionDto;
import com.quiz.dto.QuizSubmissionDto;
import com.quiz.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OnlineQuizApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoadsAndSeededCategoriesAvailable() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void adminCanLoginAndManageCategoriesAndQuestions() throws Exception {
        // 1. Admin Login -> redirects to /admin/dashboard
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .param("email", "admin@quizapp.com")
                        .param("password", "Admin@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"))
                .andReturn();

        MockHttpSession adminSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(adminSession).isNotNull();

        // 2. Create Category
        CategoryDto categoryDto = new CategoryDto();
        categoryDto.setCategoryName("Algorithms");
        categoryDto.setDescription("Sorting and searching algorithms");

        MvcResult catResult = mockMvc.perform(post("/api/admin/categories")
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryName").value("Algorithms"))
                .andReturn();

        Long categoryId = objectMapper.readTree(catResult.getResponse().getContentAsString()).get("id").asLong();

        // 3. Add Question
        QuestionDto questionDto = new QuestionDto();
        questionDto.setCategoryId(categoryId);
        questionDto.setQuestionText("What is the average time complexity of Binary Search?");
        questionDto.setOptionA("O(n)");
        questionDto.setOptionB("O(log n)");
        questionDto.setOptionC("O(n^2)");
        questionDto.setOptionD("O(1)");
        questionDto.setCorrectAnswer("B");

        MvcResult qResult = mockMvc.perform(post("/api/admin/questions")
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(questionDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correctAnswer").value("B"))
                .andReturn();

        Long questionId = objectMapper.readTree(qResult.getResponse().getContentAsString()).get("id").asLong();

        // 4. Edit Question
        questionDto.setQuestionText("What is the worst-case time complexity of Binary Search?");
        questionDto.setCorrectAnswer("B");

        mockMvc.perform(put("/api/admin/questions/" + questionId)
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(questionDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionText").value("What is the worst-case time complexity of Binary Search?"));

        // 5. Delete Question & Category
        mockMvc.perform(delete("/api/admin/questions/" + questionId).session(adminSession))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/admin/categories/" + categoryId).session(adminSession))
                .andExpect(status().isOk());
    }

    @Test
    void userCanRegisterLoginTakeQuizAndViewStoredResult() throws Exception {
        // 1. Register new user
        RegisterRequest reg = new RegisterRequest("Test Student", "newstudent@example.com", "Pass@123");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("newstudent@example.com"))
                .andExpect(jsonPath("$.role").value("ROLE_USER"));

        // 2. Login as new user -> redirects to /user/dashboard
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .param("email", "newstudent@example.com")
                        .param("password", "Pass@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/dashboard"))
                .andReturn();

        MockHttpSession userSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(userSession).isNotNull();

        // 3. Verify RBAC blocks student from admin APIs
        mockMvc.perform(get("/api/admin/stats").session(userSession))
                .andExpect(status().isForbidden());

        // 4. Fetch Java Basics category and its public quiz questions (correctAnswer hidden)
        MvcResult catsRes = mockMvc.perform(get("/api/categories").session(userSession))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode cats = objectMapper.readTree(catsRes.getResponse().getContentAsString());
        Long javaCategoryId = cats.get(0).get("id").asLong();

        MvcResult quizQuestionsRes = mockMvc.perform(get("/api/quiz/" + javaCategoryId + "/questions")
                        .session(userSession))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode questions = objectMapper.readTree(quizQuestionsRes.getResponse().getContentAsString());
        assertThat(questions.size()).isEqualTo(5);
        assertThat(questions.get(0).has("correctAnswer")).isFalse();

        // 5. Submit quiz (first 3 answered B, B, C which are correct for Java Basics Q1-Q3; Q4-Q5 wrong/skipped)
        QuizSubmissionDto submission = new QuizSubmissionDto();
        submission.setCategoryId(javaCategoryId);
        submission.setAnswers(List.of(
                new AnswerSubmissionDto(questions.get(0).get("id").asLong(), "B"),
                new AnswerSubmissionDto(questions.get(1).get("id").asLong(), "B"),
                new AnswerSubmissionDto(questions.get(2).get("id").asLong(), "C"),
                new AnswerSubmissionDto(questions.get(3).get("id").asLong(), "A"),
                new AnswerSubmissionDto(questions.get(4).get("id").asLong(), null)
        ));

        MvcResult submitRes = mockMvc.perform(post("/api/quiz/submit")
                        .session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submission)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalQuestions").value(5))
                .andExpect(jsonPath("$.correctAnswers").value(3))
                .andExpect(jsonPath("$.wrongAnswers").value(2))
                .andExpect(jsonPath("$.score").value(3))
                .andExpect(jsonPath("$.percentage").value(60.0))
                .andReturn();

        Long attemptId = objectMapper.readTree(submitRes.getResponse().getContentAsString()).get("attemptId").asLong();

        // 6. Verify stored attempt & answer history can be retrieved
        mockMvc.perform(get("/api/quiz/attempts").session(userSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/quiz/attempts/" + attemptId).session(userSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answers.length()").value(5))
                .andExpect(jsonPath("$.score").value(3));
    }
}
