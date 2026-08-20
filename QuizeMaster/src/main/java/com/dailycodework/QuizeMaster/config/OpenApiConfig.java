package com.dailycodework.QuizeMaster.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("QuizMaster REST API")
                        .description("Comprehensive REST API documentation for the QuizMaster Online Assessment & Exam Platform. " +
                                "Supports administrative authoring, secure server-authoritative quiz attempts, automated evaluation, " +
                                "detailed answer reviews, student performance analytics, and dynamic competitive leaderboards.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("QuizMaster Engineering Team")
                                .email("support@quizmaster.com")
                                .url("https://quizmaster.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT token obtained from `/api/auth/login` or `/api/auth/register`.")))
                .tags(List.of(
                        new Tag().name("Authentication").description("Registration and login endpoints for students and admins"),
                        new Tag().name("Admin - Categories").description("Category CRUD and authoring (ADMIN role required)"),
                        new Tag().name("Admin - Quizzes").description("Quiz creation, editing, publishing lifecycle (ADMIN role required)"),
                        new Tag().name("Admin - Questions").description("MCQ question authoring, option manipulation, and scoring weights (ADMIN role required)"),
                        new Tag().name("Admin - User Management").description("Student listing, activation/deactivation, attempt histories, and performance inspection (ADMIN role required)"),
                        new Tag().name("Admin - Analytics").description("System-wide KPIs, pass rates, popularity rankings, and trends (ADMIN role required)"),
                        new Tag().name("Student - Discovery").description("Published quiz browsing, category filtering, search, and sanitized inspection (STUDENT role required)"),
                        new Tag().name("Student - Attempts").description("Start attempt, real-time timer handling, and secure server-side scoring submission (STUDENT role required)"),
                        new Tag().name("Student - Results").description("Post-completion results and question-by-question review (STUDENT role required)"),
                        new Tag().name("Student - Dashboard").description("Student KPI overview and chart data (STUDENT role required)"),
                        new Tag().name("Student - Performance").description("In-depth category mastery and score timeline analytics (STUDENT role required)"),
                        new Tag().name("Leaderboard").description("Ranked competitive leaderboards (Overall, Weekly, Monthly, Category) with tie-breakers")
                ));
    }
}
