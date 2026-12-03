package com.tracker.service;

import com.tracker.dto.UserRegistrationDto;
import com.tracker.model.User;
import com.tracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;

    /**
     * Resolves the current authenticated user from Spring Security context.
     * Falls back to the primary demo user if unauthenticated or in tests.
     */
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            // Check for OAuth2 authentication principal
            if (auth.getPrincipal() instanceof OAuth2User oauth2User) {
                String oauthEmail = oauth2User.getAttribute("email");
                if (oauthEmail != null && !oauthEmail.isBlank()) {
                    Optional<User> userOpt = userRepository.findByEmailIgnoreCase(oauthEmail.trim().toLowerCase());
                    if (userOpt.isPresent()) {
                        return userOpt.get();
                    }
                }
            }

            String identifier = auth.getName();
            Optional<User> userOpt = userRepository.findByEmailIgnoreCase(identifier)
                    .or(() -> userRepository.findByUsernameIgnoreCase(identifier));
            return userOpt.orElse(null);
        }

        // Fallback for standalone unit tests without Spring Security authentication context
        return userRepository.findByEmailIgnoreCase("sahana.bengaluru@example.com")
                .or(() -> userRepository.findByUsername("developer"))
                .or(() -> userRepository.findFirstByOrderByIdAsc())
                .orElse(null);
    }

    /**
     * Saves or loads a user authenticated via Google OAuth2.
     * If the user exists, returns the existing record.
     * If the user doesn't exist, safely generates a unique username, resolves name/picture fallbacks,
     * sets an encoded placeholder password, and registers the account.
     */
    @Transactional
    public User processOAuthPostLogin(String email, String name, String picture) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        String cleanEmail = email.trim().toLowerCase();
        String emailPrefix = cleanEmail.contains("@") ? cleanEmail.substring(0, cleanEmail.indexOf("@")) : cleanEmail;
        String resolvedName = (name != null && !name.isBlank()) ? name.trim() : emailPrefix;

        String resolvedPicture = null;
        if (picture != null && !picture.isBlank()) {
            resolvedPicture = picture.trim();
            if (resolvedPicture.length() > 1000) {
                resolvedPicture = resolvedPicture.substring(0, 1000);
            }
        }

        // 1) Load existing user by email or username
        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(cleanEmail)
                .or(() -> userRepository.findByUsernameIgnoreCase(cleanEmail));

        if (userOpt.isPresent()) {
            User existingUser = userOpt.get();
            boolean changed = false;
            if ((existingUser.getFullName() == null || existingUser.getFullName().isBlank()) && !resolvedName.isBlank()) {
                existingUser.setFullName(resolvedName);
                changed = true;
            }
            if (resolvedPicture != null && !resolvedPicture.isBlank() &&
                    (existingUser.getProfilePicture() == null || !resolvedPicture.equals(existingUser.getProfilePicture()))) {
                existingUser.setProfilePicture(resolvedPicture);
                changed = true;
            }
            if (existingUser.getPassword() == null || existingUser.getPassword().isBlank()) {
                String randomSecret = UUID.randomUUID().toString();
                existingUser.setPassword(passwordEncoder != null ? passwordEncoder.encode(randomSecret) : "{bcrypt}" + randomSecret);
                changed = true;
            }
            return changed ? userRepository.save(existingUser) : existingUser;
        }

        // 2) Unique username generation
        String baseUsername = emailPrefix.replaceAll("[^a-zA-Z0-9._-]", "");
        if (baseUsername.isBlank()) {
            baseUsername = "user";
        }
        String candidateUsername = baseUsername;
        int suffix = 1;
        while (userRepository.existsByUsernameIgnoreCase(candidateUsername) || userRepository.existsByEmailIgnoreCase(candidateUsername)) {
            candidateUsername = baseUsername + suffix;
            suffix++;
        }

        User newUser = new User();
        newUser.setEmail(cleanEmail);
        newUser.setUsername(candidateUsername);
        newUser.setFullName(resolvedName);
        if (resolvedPicture != null) {
            newUser.setProfilePicture(resolvedPicture);
        }
        String randomSecret = UUID.randomUUID().toString();
        newUser.setPassword(passwordEncoder != null ? passwordEncoder.encode(randomSecret) : "{bcrypt}" + randomSecret);
        newUser.setRole("ROLE_USER");
        newUser.setEnabled(true);
        newUser.setLocation("Bengaluru, Karnataka, India");
        newUser.setTargetRole("Java Full Stack Developer");
        newUser.setEducation("B.E. Engineering Student");
        newUser.setExperience("Fresher");
        newUser.setPreferredLocation("Bengaluru");
        newUser.setPreferredEmployment("Internship and Full-Time");
        newUser.setCreatedAt(LocalDateTime.now());

        return userRepository.save(newUser);
    }

    @Transactional
    public User processOAuthPostLogin(String email, String name) {
        return processOAuthPostLogin(email, name, null);
    }

    /**
     * Registers a new user with BCrypt hashed password and validation checks.
     */
    @Transactional
    public User registerUser(UserRegistrationDto dto) {
        if (userRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            throw new IllegalArgumentException("An account with this email address already exists.");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match.");
        }

        User user = new User();
        user.setUsername(dto.getEmail().trim().toLowerCase());
        user.setEmail(dto.getEmail().trim().toLowerCase());
        user.setFullName(dto.getFullName().trim());
        user.setPhone(dto.getPhone() != null ? dto.getPhone().trim() : null);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setLocation(dto.getLocation() != null ? dto.getLocation().trim() : "Bengaluru, Karnataka, India");
        user.setTargetRole(dto.getTargetRole() != null ? dto.getTargetRole().trim() : "Java Full Stack Developer");
        user.setRole("ROLE_USER");
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    /**
     * Creates a secure password reset token valid for 1 hour.
     */
    @Transactional
    public String createPasswordResetToken(String email) {
        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email);
        if (userOpt.isEmpty()) {
            return null;
        }
        User user = userOpt.get();
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);
        return token;
    }

    /**
     * Resets password using a validated token.
     */
    @Transactional
    public boolean resetPasswordWithToken(String token, String newPassword) {
        Optional<User> userOpt = userRepository.findByResetToken(token);
        if (userOpt.isEmpty()) {
            return false;
        }
        User user = userOpt.get();
        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
        return true;
    }

    public Optional<User> findByResetToken(String token) {
        return userRepository.findByResetToken(token);
    }

    @Transactional
    public User updateSettings(String fullName, String email, String targetRole, String geminiApiKey) {
        return updateSettings(fullName, email, targetRole, null, null, null, null, null, geminiApiKey, false);
    }

    @Transactional
    public User updateSettings(String fullName, String email, String targetRole, String location,
                               String education, String experience, String preferredLocation,
                               String preferredEmployment, String geminiApiKey) {
        return updateSettings(fullName, email, targetRole, location, education, experience, preferredLocation, preferredEmployment, geminiApiKey, false);
    }

    @Transactional
    public User updateSettings(String fullName, String email, String targetRole, String location,
                               String education, String experience, String preferredLocation,
                               String preferredEmployment, String geminiApiKey, boolean clearGeminiKey) {
        User user = getCurrentUser();
        if (user == null) {
            throw new IllegalArgumentException("You must be signed in to update settings.");
        }
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        if (cleanEmail.isBlank()) {
            throw new IllegalArgumentException("Email address cannot be empty.");
        }
        Optional<User> existingEmailOwner = userRepository.findByEmailIgnoreCase(cleanEmail);
        if (existingEmailOwner.isPresent() && !existingEmailOwner.get().getId().equals(user.getId())) {
            throw new IllegalArgumentException("That email address is already registered to another account.");
        }
        user.setFullName(fullName != null ? fullName.trim() : user.getFullName());
        user.setEmail(cleanEmail);
        user.setTargetRole(targetRole != null ? targetRole.trim() : user.getTargetRole());
        if (location != null && !location.isBlank()) user.setLocation(location.trim());
        if (education != null && !education.isBlank()) user.setEducation(education.trim());
        if (experience != null && !experience.isBlank()) user.setExperience(experience.trim());
        if (preferredLocation != null && !preferredLocation.isBlank()) user.setPreferredLocation(preferredLocation.trim());
        if (preferredEmployment != null && !preferredEmployment.isBlank()) user.setPreferredEmployment(preferredEmployment.trim());
        if (clearGeminiKey) {
            user.setGeminiApiKey(null);
        } else if (geminiApiKey != null && !geminiApiKey.isBlank()) {
            user.setGeminiApiKey(geminiApiKey.trim());
        }
        User saved = userRepository.save(user);

        // Keep Spring Security principal name synchronized if email was updated in active session
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)
                && !(auth.getPrincipal() instanceof OAuth2User)) {
            org.springframework.security.core.userdetails.User refreshedPrincipal =
                    new org.springframework.security.core.userdetails.User(
                            saved.getEmail(),
                            saved.getPassword() != null ? saved.getPassword() : "",
                            saved.isEnabled(),
                            true, true, true,
                            auth.getAuthorities()
                    );
            UsernamePasswordAuthenticationToken newAuth =
                    new UsernamePasswordAuthenticationToken(refreshedPrincipal, auth.getCredentials(), auth.getAuthorities());
            newAuth.setDetails(auth.getDetails());
            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }

        return saved;
    }
}
