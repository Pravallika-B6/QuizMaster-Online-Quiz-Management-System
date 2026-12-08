package com.quiz.config;

import com.quiz.entity.Category;
import com.quiz.entity.Question;
import com.quiz.entity.User;
import com.quiz.repository.CategoryRepository;
import com.quiz.repository.QuestionRepository;
import com.quiz.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Seeds default Admin, sample Student, quiz categories, and sample questions
 * on first startup if the database is empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           QuestionRepository questionRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();
        seedCategoriesAndQuestions();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin@quizapp.com")) {
            userRepository.save(new User(
                    "System Admin",
                    "admin@quizapp.com",
                    passwordEncoder.encode("Admin@123"),
                    "ROLE_ADMIN"
            ));
        }

        if (!userRepository.existsByEmail("student@quizapp.com")) {
            userRepository.save(new User(
                    "Alex Student",
                    "student@quizapp.com",
                    passwordEncoder.encode("Student@123"),
                    "ROLE_USER"
            ));
        }
    }

    private void seedCategoriesAndQuestions() {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category javaCat = categoryRepository.save(new Category(
                "Java Basics",
                "Core Java syntax, OOP principles, collections, and exception handling."
        ));

        Category webCat = categoryRepository.save(new Category(
                "Web Development",
                "HTML5 semantics, CSS3 layouts, JavaScript ES6, and Bootstrap 5."
        ));

        Category sqlCat = categoryRepository.save(new Category(
                "Database & SQL",
                "Relational database design, MySQL queries, primary/foreign keys, and joins."
        ));

        Category springCat = categoryRepository.save(new Category(
                "Spring Boot",
                "Spring Boot annotations, Spring MVC REST APIs, and Spring Data JPA."
        ));

        questionRepository.saveAll(List.of(
                // Java Basics (5 questions)
                new Question(
                        "Which keyword is used to inherit a class in Java?",
                        "implements", "extends", "inherits", "super",
                        "B", javaCat
                ),
                new Question(
                        "What is the default value of a boolean variable in a Java class?",
                        "true", "false", "null", "0",
                        "B", javaCat
                ),
                new Question(
                        "Which collection class allows duplicate elements and maintains insertion order?",
                        "HashSet", "TreeSet", "ArrayList", "HashMap",
                        "C", javaCat
                ),
                new Question(
                        "Which exception is thrown when dividing an integer by zero in Java?",
                        "NullPointerException", "ArithmeticException", "NumberFormatException", "IOException",
                        "B", javaCat
                ),
                new Question(
                        "Which method is the entry point of any standalone Java application?",
                        "start()", "run()", "main(String[] args)", "init()",
                        "C", javaCat
                ),

                // Web Development (5 questions)
                new Question(
                        "Which HTML5 tag is used to define the primary navigation links of a page?",
                        "<section>", "<nav>", "<header>", "<aside>",
                        "B", webCat
                ),
                new Question(
                        "In CSS Flexbox, which property aligns flex items along the main axis?",
                        "align-items", "justify-content", "flex-wrap", "align-content",
                        "B", webCat
                ),
                new Question(
                        "Which JavaScript keyword declares a block-scoped variable whose value cannot be reassigned?",
                        "var", "let", "const", "static",
                        "C", webCat
                ),
                new Question(
                        "Which Bootstrap 5 class creates a responsive fixed-width container?",
                        ".container", ".wrapper", ".box-fluid", ".grid-container",
                        "A", webCat
                ),
                new Question(
                        "Which HTTP method is typically used to update an existing resource in a REST API?",
                        "GET", "POST", "PUT", "HEAD",
                        "C", webCat
                ),

                // Database & SQL (5 questions)
                new Question(
                        "Which SQL constraint uniquely identifies each record in a database table?",
                        "FOREIGN KEY", "PRIMARY KEY", "CHECK", "DEFAULT",
                        "B", sqlCat
                ),
                new Question(
                        "Which SQL statement is used to extract data from a MySQL database?",
                        "GET", "OPEN", "SELECT", "EXTRACT",
                        "C", sqlCat
                ),
                new Question(
                        "Which JOIN returns only the rows where there is a match in both tables?",
                        "LEFT JOIN", "RIGHT JOIN", "INNER JOIN", "CROSS JOIN",
                        "C", sqlCat
                ),
                new Question(
                        "What does a FOREIGN KEY constraint enforce between two tables?",
                        "Data encryption", "Referential integrity", "Automatic indexing of strings", "Row-level locking",
                        "B", sqlCat
                ),
                new Question(
                        "Which SQL clause is used to sort the result set in ascending or descending order?",
                        "GROUP BY", "HAVING", "ORDER BY", "SORT BY",
                        "C", sqlCat
                ),

                // Spring Boot (5 questions)
                new Question(
                        "Which annotation marks a class as a RESTful controller in Spring Boot?",
                        "@Service", "@Repository", "@RestController", "@ComponentScan",
                        "C", springCat
                ),
                new Question(
                        "Which interface in Spring Data JPA provides built-in CRUD and pagination methods?",
                        "CrudDriver", "JpaRepository", "HibernateTemplate", "JdbcClient",
                        "B", springCat
                ),
                new Question(
                        "Which password encoder is recommended by Spring Security for hashing user passwords?",
                        "PlainTextEncoder", "MD5PasswordEncoder", "BCryptPasswordEncoder", "Base64Encoder",
                        "C", springCat
                ),
                new Question(
                        "What is the default embedded servlet container in Spring Boot starter web?",
                        "Jetty", "Undertow", "Apache Tomcat", "GlassFish",
                        "C", springCat
                ),
                new Question(
                        "Which file in src/main/resources is used to configure the MySQL datasource URL in Spring Boot?",
                        "pom.xml", "application.properties", "schema.xml", "web.xml",
                        "B", springCat
                )
        ));
    }
}
