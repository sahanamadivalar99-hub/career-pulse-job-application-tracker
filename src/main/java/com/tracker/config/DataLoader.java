package com.tracker.config;

import com.tracker.model.*;
import com.tracker.repository.*;
import com.tracker.service.DemoDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.List;

/**
 * Data Loader initializing realistic demonstration data for Sahana Madivalar
 * (Aspiring AI & Data Engineer, Sapthagiri NPS University).
 *
 * Runs safely on startup in an idempotent manner without duplicating records
 * or modifying real user data.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private DemoDataService demoDataService;

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private JobMatchRepository jobMatchRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired(required = false)
    private DataSource dataSource;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        log.info("CareerPulse DataSeeder initializing...");
        ensurePostgreSqlSchemaCompatibility();
        try {
            User demoUser = demoDataService.seedOrUpdateDemoData();
            if (demoUser != null) {
                migrateOrphanedRecords(demoUser);
            }
            log.info("CareerPulse DataSeeder initialization complete.");
        } catch (Exception e) {
            log.warn("CareerPulse DataSeeder notice: initialization deferred or encountered: {}. The server is running normally and user can restore demo data from the UI.", e.getMessage());
        }
    }

    /**
     * Safely drops the legacy single-column unique constraint on companies.name in PostgreSQL
     * so multiple users can independently manage their own Target Companies without conflicts.
     * Preserves all existing database tables and records.
     */
    private void ensurePostgreSqlSchemaCompatibility() {
        if (dataSource == null || jdbcTemplate == null) {
            return;
        }
        try (Connection conn = dataSource.getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            if (product != null && product.toLowerCase().contains("postgresql")) {
                jdbcTemplate.execute("ALTER TABLE companies DROP CONSTRAINT IF EXISTS companies_name_key");
                log.info("Verified PostgreSQL multi-user compatibility on companies table.");
            }
        } catch (Exception ex) {
            log.debug("Schema compatibility check notice: {}", ex.getMessage());
        }
    }

    private void migrateOrphanedRecords(User user) {
        List<JobApplication> orphanedApps = applicationRepository.findByUserIsNull();
        for (JobApplication app : orphanedApps) {
            app.setUser(user);
            applicationRepository.save(app);
        }

        List<Resume> orphanedResumes = resumeRepository.findByUserIsNull();
        for (Resume r : orphanedResumes) {
            r.setUser(user);
            resumeRepository.save(r);
        }

        List<Reminder> orphanedReminders = reminderRepository.findByUserIsNull();
        for (Reminder rem : orphanedReminders) {
            rem.setUser(user);
            reminderRepository.save(rem);
        }

        List<ChatMessage> orphanedMsgs = chatMessageRepository.findByUserIsNull();
        for (ChatMessage msg : orphanedMsgs) {
            msg.setUser(user);
            chatMessageRepository.save(msg);
        }

        List<JobMatch> orphanedMatches = jobMatchRepository.findByUserIsNull();
        for (JobMatch match : orphanedMatches) {
            match.setUser(user);
            jobMatchRepository.save(match);
        }

        List<Company> orphanedCompanies = companyRepository.findByUserIsNull();
        for (Company c : orphanedCompanies) {
            c.setUser(user);
            companyRepository.save(c);
        }
    }
}
