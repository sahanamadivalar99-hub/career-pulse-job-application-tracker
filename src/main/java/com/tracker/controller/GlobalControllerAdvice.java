package com.tracker.controller;

import com.tracker.model.User;
import com.tracker.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger log = LoggerFactory.getLogger(GlobalControllerAdvice.class);

    @Autowired
    private UserService userService;

    @ModelAttribute("currentUser")
    public User populateCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        try {
            return userService.getCurrentUser();
        } catch (Exception e) {
            return null;
        }
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSizeException(MaxUploadSizeExceededException exc, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", "Uploaded file exceeds the maximum allowed limit of 15MB. Please upload a smaller PDF resume.");
        return "redirect:/resume-analyzer";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDeniedException(AccessDeniedException exc, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("errorMessage", "You do not have permission to access that resource.");
        return "redirect:/dashboard";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgumentException(IllegalArgumentException exc, RedirectAttributes redirectAttributes) {
        log.warn("Invalid request or missing resource: {}", exc.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", exc.getMessage() != null ? exc.getMessage() : "Requested record was not found.");
        return "redirect:/dashboard";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityViolation(DataIntegrityViolationException exc, RedirectAttributes redirectAttributes) {
        log.warn("Database integrity constraint prevented operation: {}", exc.getMostSpecificCause().getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", "Could not complete operation due to a duplicate entry or linked record constraint.");
        return "redirect:/dashboard";
    }
}
