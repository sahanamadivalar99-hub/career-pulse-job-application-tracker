package com.tracker.security;

import com.tracker.model.User;
import com.tracker.repository.JobApplicationRepository;
import com.tracker.repository.UserRepository;
import com.tracker.service.DemoDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DemoDataService demoDataService;

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        if (identifier == null || identifier.isBlank()) {
            throw new UsernameNotFoundException("Email or username cannot be empty.");
        }

        String cleanId = identifier.trim();

        // Check if the login identifier corresponds to the primary demo student account
        boolean isDemoIdentifier = "sahana.bengaluru@example.com".equalsIgnoreCase(cleanId)
                || "developer".equalsIgnoreCase(cleanId)
                || "sahana".equalsIgnoreCase(cleanId);

        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(cleanId)
                .or(() -> userRepository.findByUsernameIgnoreCase(cleanId));

        User user;
        if (userOpt.isPresent()) {
            user = userOpt.get();
            // If it's the demo account, ensure password matches Sahana@123 and demo records are present
            if (isDemoIdentifier || Boolean.TRUE.equals(user.getIsDemo())) {
                try {
                    if (applicationRepository.countByUser(user) == 0) {
                        log.info("Demo user '{}' has 0 records; triggering self-healing seed...", cleanId);
                        user = demoDataService.seedOrUpdateDemoData();
                    } else if (!passwordEncoder.matches("Sahana@123", user.getPassword())) {
                        user.setPassword(passwordEncoder.encode("Sahana@123"));
                        user.setEnabled(true);
                        user = userRepository.save(user);
                    }
                } catch (Exception ex) {
                    log.warn("Notice: demo data auto-check during login encountered: {}", ex.getMessage());
                }
            }
        } else if (isDemoIdentifier) {
            // Demo user does not exist in the database yet -> seed immediately on-demand
            log.info("Demo user '{}' not found in database; initializing demo dataset on-demand...", cleanId);
            try {
                user = demoDataService.seedOrUpdateDemoData();
            } catch (Exception ex) {
                log.error("Error creating demo user on demand: {}", ex.getMessage());
                throw new UsernameNotFoundException("Unable to initialize demo account. Please retry: " + ex.getMessage());
            }
        } else {
            throw new UsernameNotFoundException("No account found with email or username: " + cleanId);
        }

        return new org.springframework.security.core.userdetails.User(
                user.getEmail() != null ? user.getEmail() : user.getUsername(),
                user.getPassword() != null ? user.getPassword() : "",
                user.isEnabled(),
                true,
                true,
                true,
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole() != null ? user.getRole() : "ROLE_USER"))
        );
    }
}
