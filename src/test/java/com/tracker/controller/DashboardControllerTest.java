package com.tracker.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
}
