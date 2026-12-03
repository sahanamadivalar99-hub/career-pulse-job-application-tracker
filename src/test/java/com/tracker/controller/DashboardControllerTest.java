package com.tracker.controller;

import com.tracker.dto.UserRegistrationDto;
import com.tracker.model.*;
import com.tracker.repository.JobApplicationRepository;
import com.tracker.repository.JobMatchRepository;
import com.tracker.repository.ReminderRepository;
import com.tracker.repository.ResumeRepository;
import com.tracker.service.JobApplicationService;
import com.tracker.service.ReminderService;
import com.tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JobApplicationService applicationService;

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private JobMatchRepository jobMatchRepository;

    @Autowired
    private UserService userService;

    @Test
    public void testUnauthenticatedUserRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testDashboardLoadsSuccessfullyForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("stats"))
                .andExpect(model().attributeExists("recentApplications"))
                .andExpect(model().attributeExists("upcomingInterviews"));
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testApplicationsListLoadsSuccessfully() throws Exception {
        mockMvc.perform(get("/applications"))
                .andExpect(status().isOk())
                .andExpect(view().name("applications/list"))
                .andExpect(model().attributeExists("applications"));
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testResumeAnalyzerLoadsSuccessfully() throws Exception {
        mockMvc.perform(get("/resume-analyzer"))
                .andExpect(status().isOk())
                .andExpect(view().name("resume/analyzer"))
                .andExpect(model().attributeExists("resumeList"));
    }

    @Test
    public void testLoginPageLoads() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    public void testRegisterPageLoads() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    public void testHealthEndpointPermittedWithoutAuth() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    public void testDemoLoginWithMixedCaseEmailAndCredentials() throws Exception {
        mockMvc.perform(post("/login")
                .param("email", "sahana.Bengaluru@example.com")
                .param("password", "Sahana@123")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    public void testDemoLoginWithInvalidPasswordFails() throws Exception {
        mockMvc.perform(post("/login")
                .param("email", "sahana.Bengaluru@example.com")
                .param("password", "WrongPassword@999")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));
    }

    @Test
    public void testErrorEndpointAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/error")
                .accept(org.springframework.http.MediaType.TEXT_HTML)
                .requestAttr("jakarta.servlet.error.status_code", 404))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"));
    }

    @Test
    public void testStaticCssAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/css/custom.css"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testTargetCompaniesPageLoadsWithMultipleCompanies() throws Exception {
        mockMvc.perform(get("/companies"))
                .andExpect(status().isOk())
                .andExpect(view().name("companies/list"))
                .andExpect(model().attributeExists("companies"));
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testTargetCompaniesSearchWorks() throws Exception {
        mockMvc.perform(get("/companies").param("keyword", "Google"))
                .andExpect(status().isOk())
                .andExpect(view().name("companies/list"))
                .andExpect(model().attributeExists("companies"));
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testSaveCompanyPersistsRecord() throws Exception {
        mockMvc.perform(post("/companies/save")
                .param("name", "Test New Company")
                .param("industry", "AI & Robotics")
                .param("location", "Bangalore, India")
                .param("website", "https://testcompany.example.com")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/companies"));
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testAllCorePagesLoadWithoutServerError() throws Exception {
        mockMvc.perform(get("/profile")).andExpect(status().isOk()).andExpect(view().name("profile/index"));
        mockMvc.perform(get("/settings")).andExpect(status().isOk()).andExpect(view().name("settings/index"));
        mockMvc.perform(get("/career-assistant")).andExpect(status().isOk()).andExpect(view().name("assistant/chat"));
        mockMvc.perform(get("/reminders")).andExpect(status().isOk()).andExpect(view().name("reminders/list"));
        mockMvc.perform(get("/applications/new")).andExpect(status().isOk()).andExpect(view().name("applications/form"));
        mockMvc.perform(get("/applications/kanban")).andExpect(status().isOk()).andExpect(view().name("applications/kanban"));
        mockMvc.perform(get("/job-matcher")).andExpect(status().isOk()).andExpect(view().name("matcher/index"));
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testInvalidApplicationIdDoesNotReturnHttp500() throws Exception {
        mockMvc.perform(get("/applications/999999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        mockMvc.perform(get("/applications/edit/999999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testLogoutRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testDeleteApplicationWithLinkedReminderSucceedsWithoutHttp500() throws Exception {
        JobApplication app = new JobApplication("LinkedCo", "Backend Engineer", "Remote", ApplicationStatus.INTERVIEW, LocalDate.now());
        app = applicationService.saveApplication(app);

        Reminder rem = new Reminder("Follow up LinkedCo", ReminderType.INTERVIEW, LocalDate.now().plusDays(2), LocalTime.of(14, 0), "Linked test");
        rem.setApplication(app);
        rem = reminderService.saveReminder(rem);

        mockMvc.perform(get("/applications/delete/" + app.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/applications"));

        assertTrue(applicationRepository.findById(app.getId()).isEmpty());
        Reminder reloadedRem = reminderRepository.findById(rem.getId()).orElseThrow();
        assertNull(reloadedRem.getApplication());
        reminderRepository.deleteById(rem.getId());
    }

    @Test
    @WithMockUser(username = "sahana.bengaluru@example.com")
    public void testDeleteResumeWithLinkedJobMatchSucceedsWithoutHttp500() throws Exception {
        User sahana = userService.getCurrentUser();
        Resume resume = new Resume("test_fk.pdf", "Test_FK_Resume.pdf", "application/pdf", 1024L, "uploads/resumes/nonexistent_test.pdf", "Java Spring Boot SQL");
        resume.setUser(sahana);
        resume = resumeRepository.save(resume);

        JobMatch match = new JobMatch();
        match.setJobTitle("Backend Dev");
        match.setCompanyName("TestCorp");
        match.setJobDescription("Java Spring Boot");
        match.setMatchPercentage(80);
        match.setResume(resume);
        match.setUser(sahana);
        match = jobMatchRepository.save(match);

        mockMvc.perform(get("/resume-analyzer/delete/" + resume.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/resume-analyzer"));

        assertTrue(resumeRepository.findById(resume.getId()).isEmpty());
        JobMatch reloadedMatch = jobMatchRepository.findById(match.getId()).orElseThrow();
        assertNull(reloadedMatch.getResume());
        jobMatchRepository.deleteById(match.getId());
    }

    @Test
    public void testMultiUserCompaniesIsolationWithoutCrash() throws Exception {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setFullName("Ananya Rao");
        dto.setEmail("ananya.companies.test@example.com");
        dto.setPassword("Ananya@123");
        dto.setConfirmPassword("Ananya@123");
        userService.registerUser(dto);

        mockMvc.perform(get("/companies").with(user("ananya.companies.test@example.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("companies/list"))
                .andExpect(model().attributeExists("companies"));
    }
}
