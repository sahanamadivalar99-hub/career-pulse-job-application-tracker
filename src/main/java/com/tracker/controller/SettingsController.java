package com.tracker.controller;

import com.tracker.model.User;
import com.tracker.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/settings")
public class SettingsController {

    @Autowired
    private UserService userService;

    @GetMapping
    public String viewSettings(Model model) {
        User user = userService.getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        model.addAttribute("hasGeminiKey", user.getGeminiApiKey() != null && !user.getGeminiApiKey().isBlank());
        model.addAttribute("activePage", "settings");
        return "settings/index";
    }

    @PostMapping("/save")
    public String saveSettings(@RequestParam("fullName") String fullName,
                               @RequestParam("email") String email,
                               @RequestParam("targetRole") String targetRole,
                               @RequestParam(value = "location", required = false) String location,
                               @RequestParam(value = "education", required = false) String education,
                               @RequestParam(value = "experience", required = false) String experience,
                               @RequestParam(value = "preferredLocation", required = false) String preferredLocation,
                               @RequestParam(value = "preferredEmployment", required = false) String preferredEmployment,
                               @RequestParam(value = "geminiApiKey", required = false) String geminiApiKey,
                               @RequestParam(value = "clearGeminiKey", defaultValue = "false") boolean clearGeminiKey,
                               HttpServletRequest request,
                               HttpServletResponse response,
                               RedirectAttributes redirectAttributes) {
        try {
            userService.updateSettings(fullName, email, targetRole, location, education, experience, preferredLocation, preferredEmployment, geminiApiKey, clearGeminiKey);
            new HttpSessionSecurityContextRepository().saveContext(SecurityContextHolder.getContext(), request, response);
            redirectAttributes.addFlashAttribute("successMessage", "Settings and profile updated successfully!");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not update settings. Please check your input and try again.");
        }
        return "redirect:/settings";
    }
}
