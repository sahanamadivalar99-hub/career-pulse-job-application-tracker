package com.tracker.controller;

import com.tracker.model.User;
import com.tracker.service.DemoDataService;
import com.tracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/demo")
public class DemoController {

    @Autowired
    private DemoDataService demoDataService;

    @Autowired
    private UserService userService;

    @PostMapping({"/restore", "/reload", "/load"})
    public String restoreDemoData(RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "You must be signed in to manage demo data.");
            return "redirect:/login";
        }

        try {
            demoDataService.restoreDemoData(currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Demo dataset restored successfully! Loaded 18 historical job applications, 7 interview milestones, and 4 progression resume evaluations.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error restoring demo data: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/clear")
    public String clearDemoData(RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "You must be signed in to manage demo data.");
            return "redirect:/login";
        }

        try {
            demoDataService.clearDemoData(currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Demo sample records cleared successfully. Your account settings and real user records remain unaffected.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error clearing demo data: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }
}
