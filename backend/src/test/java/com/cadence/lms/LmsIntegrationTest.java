package com.cadence.lms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class LmsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of("email", email, "password", password));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void publicCatalogIsAccessibleAndSeeded() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6))));
    }

    @Test
    void protectedEndpointRejectsUnauthenticatedRequests() throws Exception {
        mockMvc.perform(get("/api/learning/dashboard"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void rbacBlocksStudentFromAdminAndInstructorEndpoints() throws Exception {
        String studentToken = loginAndGetToken("student@cadence.lms", "Student123!");

        mockMvc.perform(get("/api/admin/overview")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/instructor/courses")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/learning/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolledCoursesCount").value(greaterThanOrEqualTo(3)));
    }

    @Test
    void instructorAndAdminHaveAppropriateAccess() throws Exception {
        String instructorToken = loginAndGetToken("instructor@cadence.lms", "Instructor123!");
        mockMvc.perform(get("/api/instructor/courses")
                        .header("Authorization", "Bearer " + instructorToken))
                .andExpect(status().isOk());

        String adminToken = loginAndGetToken("admin@cadence.lms", "Admin123!");
        mockMvc.perform(get("/api/admin/overview")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCourses").value(greaterThanOrEqualTo(6)));
    }

    @Test
    void quizEndpointDoesNotLeakCorrectAnswers() throws Exception {
        String studentToken = loginAndGetToken("student@cadence.lms", "Student123!");
        MvcResult quizzesRes = mockMvc.perform(get("/api/quizzes")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andReturn();
        long quizId = objectMapper.readTree(quizzesRes.getResponse().getContentAsString()).get(0).get("id").asLong();

        String quizJson = mockMvc.perform(get("/api/quizzes/" + quizId)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions", not(empty())))
                .andReturn().getResponse().getContentAsString();

        // Must never leak correct flags or explanations before submission
        org.junit.jupiter.api.Assertions.assertFalse(quizJson.contains("\"correct\""));
        org.junit.jupiter.api.Assertions.assertFalse(quizJson.contains("\"explanation\""));
    }

    @Test
    void registerCannotSelfAssignAdminRole() throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "fullName", "Attempted Escalation",
                "email", "escalation@cadence.lms",
                "password", "Password123!",
                "role", "ADMIN"
        ));
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("STUDENT"));
    }

    @Test
    void certificateVerificationWorksPublicly() throws Exception {
        mockMvc.perform(get("/api/certificates/verify/CAD-MYSQL26"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.learnerName").value("Aarav Mehta"));
    }
}
