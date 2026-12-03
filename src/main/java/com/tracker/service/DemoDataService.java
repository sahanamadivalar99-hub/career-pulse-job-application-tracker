package com.tracker.service;

import com.tracker.dto.ResumeAnalysisResult;
import com.tracker.model.*;
import com.tracker.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class DemoDataService {

    private static final Logger log = LoggerFactory.getLogger(DemoDataService.class);
    public static final String DEMO_EMAIL = "sahana.bengaluru@example.com";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private ResumeAnalysisRepository resumeAnalysisRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private JobMatchRepository jobMatchRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Ensures the demo user and complete 6-month historical dataset exist idempotently.
     */
    @Transactional
    public User seedOrUpdateDemoData() {
        log.info("Checking and seeding realistic historical demo data for '{}'...", DEMO_EMAIL);
        User demoUser = seedOrUpdateDemoProfile();
        seedBengaluruCompanies(demoUser);
        seed18HistoricalApplications(demoUser);
        seedHistoricalRemindersAndInterviews(demoUser);
        seed4HistoricalResumesAndAnalyses(demoUser);
        seedInitialChatAssistant(demoUser);
        log.info("Historical demo data successfully populated for '{}'.", DEMO_EMAIL);
        return demoUser;
    }

    @Transactional
    public User seedOrUpdateDemoProfile() {
        Optional<User> byEmail = userRepository.findByEmailIgnoreCase(DEMO_EMAIL);
        Optional<User> byUsername = userRepository.findByUsername("developer");

        User user;
        if (byEmail.isPresent()) {
            user = byEmail.get();
        } else if (byUsername.isPresent()) {
            user = byUsername.get();
        } else {
            user = new User();
            user.setUsername("developer");
        }

        user.setEmail(DEMO_EMAIL);
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            user.setUsername("developer");
        } else if (!"developer".equals(user.getUsername()) && byUsername.isEmpty()) {
            user.setUsername("developer");
        }
        user.setFullName("Sahana Madivalar");
        user.setPassword(passwordEncoder.encode("Sahana@123"));
        user.setPhone("+91 98765 43210");
        user.setRole("ROLE_USER");
        user.setEnabled(true);
        user.setIsDemo(true);
        user.setTargetRole("Aspiring AI & Data Engineer");
        user.setLocation("Bangalore, India");
        user.setEducation("B.E. Computer Science and Engineering – AI & Data Science");
        user.setUniversity("Sapthagiri NPS University");
        user.setGraduationYear(2029);
        user.setExperience("Fresher / Student");
        user.setPreferredLocation("Bangalore");
        user.setPreferredEmployment("Internship and Full-Time");
        user.setSkills("Python, Java, SQL, Machine Learning, Data Structures, HTML, CSS, JavaScript, Git, Data Analysis");
        if (user.getCreatedAt() == null || user.getCreatedAt().isAfter(LocalDateTime.now().minusMonths(4))) {
            user.setCreatedAt(LocalDateTime.now().minusMonths(6));
        }
        return userRepository.save(user);
    }

    @Transactional
    public void seedBengaluruCompanies() {
        seedBengaluruCompanies(null);
    }

    @Transactional
    public void seedBengaluruCompanies(User user) {
        List<Company> companies = List.of(
            new Company("Infosys", "IT Services & Enterprise Consulting", "Electronic City, Bangalore", "https://www.infosys.com/careers"),
            new Company("Google", "Cloud, AI & Search Platforms", "Old Airport Road / ORR, Bangalore", "https://careers.google.com"),
            new Company("Amazon", "E-Commerce & AWS Cloud Infrastructure", "World Trade Center, Malleswaram, Bangalore", "https://amazon.jobs"),
            new Company("Microsoft", "Enterprise Cloud & Azure Platforms", "Lavelle Road, Bangalore", "https://careers.microsoft.com"),
            new Company("Bosch", "Mobility Solutions & IoT Engineering", "Adugodi, Bangalore", "https://www.bosch.in/careers"),
            new Company("Capgemini", "Management & Technology Services", "Whitefield, Bangalore", "https://www.capgemini.com/careers"),
            new Company("Wipro", "Cloud Solutions & Cognitive IT", "Sarjapur Road, Bangalore", "https://careers.wipro.com"),
            new Company("Accenture", "Management & Technology Consulting", "Outer Ring Road, Bellandur, Bangalore", "https://www.accenture.com/in-en/careers"),
            new Company("Flipkart", "E-Commerce & Retail Technology", "Devarabeesanahalli, Outer Ring Road, Bangalore", "https://www.flipkartcareers.com"),
            new Company("Zoho", "SaaS & Enterprise Business Applications", "Bannerghatta Road, Bangalore", "https://www.zoho.com/careers"),
            new Company("TCS", "Global Enterprise Solutions", "Whitefield, Bangalore", "https://www.tcs.com/careers"),
            new Company("IBM", "Hybrid Cloud & Enterprise Systems", "Manyata Tech Park, Nagavara, Bangalore", "https://www.ibm.com/in-en/employment"),
            new Company("Deloitte", "Audit, Consulting & Analytics", "Prestige Trade Tower, Palace Road, Bangalore", "https://www2.deloitte.com/ui/en/careers"),
            new Company("PhonePe", "Fintech & Digital Payments (UPI)", "Bellandur, Bangalore", "https://www.phonepe.com/careers"),
            new Company("Razorpay", "Payments Infrastructure & Neo-Banking", "Koramangala, Bangalore", "https://razorpay.com/jobs"),
            new Company("Oracle", "Cloud Infrastructure & Database Systems", "Marathahalli - Sarjapur ORR, Bangalore", "https://www.oracle.com/careers"),
            new Company("Cisco", "Networking, Security & Collaboration", "Cessna Business Park, Kadubeesanahalli, Bangalore", "https://jobs.cisco.com"),
            new Company("Siemens", "Industrial Software & Digital Enterprise", "Electronic City Phase 1, Bangalore", "https://jobs.siemens.com")
        );

        for (Company c : companies) {
            c.setUser(user);
            boolean exists = (user != null) 
                    ? companyRepository.findByNameIgnoreCaseAndUser(c.getName(), user).isPresent()
                    : companyRepository.findByNameIgnoreCase(c.getName()).isPresent();
            if (!exists) {
                c.setRating(4.5);
                c.setNotes("Prominent technology employer in Bangalore hiring freshers and interns.");
                companyRepository.save(c);
            }
        }
    }

    @Transactional
    public void seed18HistoricalApplications(User user) {
        // 1. Infosys - Selected (Offer) - Applied 5 months ago
        createOrUpdateApp(user, "Infosys", "Java Developer Intern", "Electronic City, Bangalore",
                ApplicationStatus.OFFER, LocalDate.of(2026, 6, 15),
                "₹25,000 - ₹35,000 / month",
                "Developing enterprise backend services using Java, Spring Boot, MySQL, and REST APIs for banking and financial clients.",
                "[Demo Record] Cleared 2 technical rounds and HR round. Received 6-month internship offer letter with PPO conversion opportunity. Formal acceptance pending.",
                LocalDateTime.of(2026, 8, 14, 11, 0), LocalDate.of(2026, 11, 20), "https://www.infosys.com/careers");

        // 2. Google - Interview (Upcoming #1) - Applied 2.5 months ago
        createOrUpdateApp(user, "Google", "AI/ML Intern", "RMZ Infinity, Old Madras Road, Bangalore",
                ApplicationStatus.INTERVIEW, LocalDate.of(2026, 9, 5),
                "₹80,000 - ₹1,00,000 / month",
                "Applied Machine Learning research internship focusing on LLM prompt engineering, data preprocessing pipelines, and model evaluation metrics.",
                "[Demo Record] Technical Screen 1 cleared on Oct 14th with strong feedback on Python and data structures. Round 2: Deep Learning & System Design scheduled for Nov 24, 2026 at 2:00 PM.",
                LocalDateTime.of(2026, 11, 24, 14, 0), LocalDate.of(2026, 11, 25), "https://careers.google.com");

        // 3. Amazon - Interview (Upcoming #2) - Applied 2 months ago
        createOrUpdateApp(user, "Amazon", "Software Development Intern", "World Trade Center, Malleswaram, Bangalore",
                ApplicationStatus.INTERVIEW, LocalDate.of(2026, 9, 18),
                "₹75,000 - ₹90,000 / month",
                "AWS Cloud team: High-scale distributed backend development, Java 21, DynamoDB, API Gateway, and resilient cloud architecture.",
                "[Demo Record] Online Assessment (OA) passed with 100% test case coverage. Live Bar Raiser coding interview scheduled for Nov 26, 2026 at 11:00 AM.",
                LocalDateTime.of(2026, 11, 26, 11, 0), LocalDate.of(2026, 11, 27), "https://amazon.jobs");

        // 4. Microsoft - Rejected (#1) - Applied 5 months ago
        createOrUpdateApp(user, "Microsoft", "Data Engineering Intern", "Lavelle Road, Bangalore",
                ApplicationStatus.REJECTED, LocalDate.of(2026, 6, 20),
                "₹80,000 - ₹95,000 / month",
                "Azure Synapse Analytics and ETL pipeline processing using Spark, Scala, and SQL.",
                "[Demo Record] Completed online test on July 2nd. Interview on July 18th. Received rejection feedback: required advanced Scala and distributed system internals. Led to improving data engineering skillset.",
                LocalDateTime.of(2026, 7, 18, 14, 0), null, "https://careers.microsoft.com");

        // 5. Bosch - Rejected (#2) - Applied 4.5 months ago
        createOrUpdateApp(user, "Bosch", "Graduate Engineer Trainee", "Adugodi, Bangalore",
                ApplicationStatus.REJECTED, LocalDate.of(2026, 7, 8),
                "₹5,00,000 - ₹6,50,000 PA",
                "Automotive embedded IoT engineering and sensor telemetry analytics.",
                "[Demo Record] Technical round focused on hardware microcontrollers and C++ rather than AI/Data. Profile not aligned.",
                null, null, "https://www.bosch.in/careers");

        // 6. Capgemini - Rejected (#3) - Applied 4 months ago
        createOrUpdateApp(user, "Capgemini", "Java Developer Intern", "Whitefield, Bangalore",
                ApplicationStatus.REJECTED, LocalDate.of(2026, 7, 22),
                "₹20,000 - ₹28,000 / month",
                "Core Java web development with Spring Framework, Hibernate, and SQL.",
                "[Demo Record] Assessment completed. Rejection email received on Aug 10. Position cancelled due to internal hiring freeze.",
                null, null, "https://www.capgemini.com/careers");

        // 7. Wipro - Rejected (#4) - Applied 3.5 months ago
        createOrUpdateApp(user, "Wipro", "Data Analyst Intern", "Sarjapur Road, Bangalore",
                ApplicationStatus.REJECTED, LocalDate.of(2026, 8, 5),
                "₹22,000 - ₹30,000 / month",
                "Power BI dashboarding, SQL querying, and financial data reporting.",
                "[Demo Record] Interview completed on Aug 25th. They selected an immediate 2026 graduate. Recommended applying for 2027-2029 batch next season.",
                LocalDateTime.of(2026, 8, 25, 16, 0), null, "https://careers.wipro.com");

        // 8. Accenture - Shortlisted (#1) - Applied 3 months ago
        createOrUpdateApp(user, "Accenture", "Graduate Engineer Trainee", "Outer Ring Road, Bellandur, Bangalore",
                ApplicationStatus.SHORTLISTED, LocalDate.of(2026, 8, 20),
                "₹4,50,000 - ₹6,50,000 PA",
                "Technology consulting graduate program: AI-assisted application modernization, cloud engineering, and agile delivery.",
                "[Demo Record] Cognitive & technical assessment cleared with 92% score. Shortlisted for final interview round scheduled for next drive.",
                null, LocalDate.of(2026, 11, 22), "https://www.accenture.com/in-en/careers");

        // 9. Flipkart - Shortlisted (#2) - Applied 2.5 months ago
        createOrUpdateApp(user, "Flipkart", "Data Analyst Intern", "Devarabeesanahalli, Outer Ring Road, Bangalore",
                ApplicationStatus.SHORTLISTED, LocalDate.of(2026, 9, 2),
                "₹50,000 - ₹70,000 / month",
                "E-commerce customer analytics, behavioral metrics tracking, SQL queries, and Python data visualization.",
                "[Demo Record] Resume screened and shortlisted by campus talent acquisition. Awaiting slot confirmation for technical interview.",
                null, LocalDate.of(2026, 11, 25), "https://www.flipkartcareers.com");

        // 10. Zoho - Shortlisted (#3) - Applied 2 months ago
        createOrUpdateApp(user, "Zoho", "Software Development Intern", "Bannerghatta Road, Bangalore",
                ApplicationStatus.SHORTLISTED, LocalDate.of(2026, 9, 25),
                "₹30,000 - ₹45,000 / month",
                "Zoho Analytics platform development: Java data processing engine, query optimization, and RESTful service design.",
                "[Demo Record] Cleared round 1 programming challenge (solved 5/5 problems). Shortlisted for face-to-face round.",
                null, LocalDate.of(2026, 11, 28), "https://www.zoho.com/careers");

        // 11. TCS - In Review (#1) - Applied 1.5 months ago
        createOrUpdateApp(user, "TCS", "Graduate Engineer Trainee", "Whitefield, Bangalore",
                ApplicationStatus.IN_REVIEW, LocalDate.of(2026, 10, 1),
                "₹3,60,000 - ₹7,00,000 PA",
                "TCS Digital AI & Cloud Innovation track for B.E. computer science graduates.",
                "[Demo Record] TCS NQT test score submitted. Application under review by HR team.",
                null, LocalDate.of(2026, 11, 21), "https://www.tcs.com/careers");

        // 12. IBM - In Review (#2) - Applied 1.2 months ago
        createOrUpdateApp(user, "IBM", "Python Developer Intern", "Manyata Tech Park, Nagavara, Bangalore",
                ApplicationStatus.IN_REVIEW, LocalDate.of(2026, 10, 12),
                "₹35,000 - ₹45,000 / month",
                "IBM Cloud & Red Hat OpenShift tools: Python scripting, FastAPI backend, containerized microservices, and automated testing.",
                "[Demo Record] Application and GitHub portfolio submitted. Hiring manager review in progress.",
                null, LocalDate.of(2026, 11, 23), "https://www.ibm.com/in-en/employment");

        // 13. Deloitte - In Review (#3) - Applied 1 month ago
        createOrUpdateApp(user, "Deloitte", "Data Engineering Intern", "Prestige Trade Tower, Palace Road, Bangalore",
                ApplicationStatus.IN_REVIEW, LocalDate.of(2026, 10, 18),
                "₹35,000 - ₹45,000 / month",
                "Enterprise data management: SQL ETL workflows, snowflake data warehousing, and business intelligence reporting.",
                "[Demo Record] Profile referred by alumnus. Preliminary candidate evaluation ongoing.",
                null, LocalDate.of(2026, 11, 27), "https://www2.deloitte.com/ui/en/careers");

        // 14. PhonePe - In Review (#4) - Applied 3 weeks ago
        createOrUpdateApp(user, "PhonePe", "Java Developer Intern", "Bellandur, Bangalore",
                ApplicationStatus.IN_REVIEW, LocalDate.of(2026, 10, 24),
                "₹45,000 - ₹60,000 / month",
                "High-throughput UPI payment gateway microservices with Java 21, Spring Boot, Kafka, and Redis caching.",
                "[Demo Record] Completed HackerRank assessment with 100% score. Candidate dossier under review.",
                null, LocalDate.of(2026, 11, 24), "https://www.phonepe.com/careers");

        // 15. Razorpay - Applied (#1) - Applied 2 weeks ago
        createOrUpdateApp(user, "Razorpay", "Software Development Intern", "Koramangala, Bangalore",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 11, 2),
                "₹40,000 - ₹55,000 / month",
                "Fintech payment checkout and merchant dashboard development using Java, Spring Boot, and PostgreSQL.",
                "[Demo Record] Applied on careers portal with customized AI resume and project demo link.",
                null, LocalDate.of(2026, 11, 26), "https://razorpay.com/jobs");

        // 16. Oracle - Applied (#2) - Applied 1.5 weeks ago
        createOrUpdateApp(user, "Oracle", "AI/ML Intern", "Marathahalli - Sarjapur Outer Ring Road, Bangalore",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 11, 5),
                "₹50,000 - ₹65,000 / month",
                "Oracle Cloud Infrastructure (OCI) AI Services: Natural language processing, vector databases, and machine learning pipelines.",
                "[Demo Record] Applied for Spring 2027 Internship Cohort.",
                null, LocalDate.of(2026, 11, 30), "https://www.oracle.com/careers");

        // 17. Cisco - Applied (#3) - Applied 10 days ago
        createOrUpdateApp(user, "Cisco", "Software Development Intern", "Cessna Business Park, Kadubeesanahalli, Bangalore",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 11, 8),
                "₹60,000 - ₹75,000 / month",
                "Network telemetry and cloud security platform development with Java, Python, and Linux networking.",
                "[Demo Record] Submitted application through campus recruitment portal.",
                null, LocalDate.of(2026, 12, 1), "https://jobs.cisco.com");

        // 18. Siemens - Applied (#4) - Applied 6 days ago
        createOrUpdateApp(user, "Siemens", "Data Engineering Intern", "Electronic City Phase 1, Bangalore",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 11, 12),
                "₹30,000 - ₹40,000 / month",
                "Industrial IoT data ingestion, time-series data pipelines, SQL transformations, and dashboard analytics.",
                "[Demo Record] Submitted application with academic project repository links.",
                null, LocalDate.of(2026, 12, 5), "https://jobs.siemens.com");
    }

    private void createOrUpdateApp(User user, String companyName, String jobRole, String location,
                                   ApplicationStatus status, LocalDate applicationDate,
                                   String salaryRange, String description, String notes,
                                   LocalDateTime interviewDate, LocalDate nextFollowUpDate, String link) {
        JobApplication app = applicationRepository.findByCompanyNameAndJobRoleAndUser(companyName, jobRole, user)
                .orElseGet(() -> {
                    JobApplication a = new JobApplication(companyName, jobRole, location, status, applicationDate);
                    a.setUser(user);
                    return a;
                });

        app.setLocation(location);
        app.setStatus(status);
        app.setApplicationDate(applicationDate);
        app.setSalaryRange(salaryRange);
        app.setJobDescription(description);
        app.setNotes(notes);
        app.setInterviewDate(interviewDate);
        app.setNextFollowUpDate(nextFollowUpDate);
        app.setJobLink(link);
        app.setIsDemo(true);
        applicationRepository.save(app);
    }

    @Transactional
    public void seedHistoricalRemindersAndInterviews(User user) {
        // --- 5 Completed Interviews ---
        createReminder(user, "Interview Completed – Infosys (Offer)", ReminderType.INTERVIEW,
                LocalDate.of(2026, 8, 14), LocalTime.of(11, 0), true,
                "[Demo Record - Completed] Infosys Final Round: Java OOP, multithreading, and REST architecture. Outcome: Cleared! Received offer letter on Aug 28th.",
                "https://teams.microsoft.com/demo-infosys-final-round");

        createReminder(user, "Interview Completed – Google Technical Round 1", ReminderType.INTERVIEW,
                LocalDate.of(2026, 10, 14), LocalTime.of(15, 30), true,
                "[Demo Record - Completed] Google AI/ML Round 1: Python data structures, NumPy, and algorithmic problem solving. Outcome: Cleared! Advanced to Round 2.",
                "https://meet.google.com/demo-google-round1");

        createReminder(user, "Interview Completed – Amazon Technical Screening", ReminderType.INTERVIEW,
                LocalDate.of(2026, 10, 22), LocalTime.of(10, 0), true,
                "[Demo Record - Completed] Amazon SDE Screening: Graph traversal, Java Collections, and time optimization. Outcome: Cleared! Advanced to Bar Raiser.",
                "https://chime.aws/demo-amazon-screening");

        createReminder(user, "Interview Completed – Microsoft Technical Round 1", ReminderType.INTERVIEW,
                LocalDate.of(2026, 7, 18), LocalTime.of(14, 0), true,
                "[Demo Record - Completed] Microsoft Data Engineering Round 1: SQL joins & distributed concepts. Outcome: Position required advanced Scala/Spark depth.",
                "https://teams.microsoft.com/demo-msft-interview");

        createReminder(user, "Interview Completed – Wipro Case Study Round", ReminderType.INTERVIEW,
                LocalDate.of(2026, 8, 25), LocalTime.of(16, 0), true,
                "[Demo Record - Completed] Wipro Data Analyst Case Study: Retail metrics exploration with Pandas & SQL. Outcome: Completed; prioritized immediate graduate.",
                "https://webex.com/demo-wipro-analyst");

        // --- 2 Upcoming Interviews ---
        createReminder(user, "Upcoming Interview – Google AI/ML Round 2", ReminderType.INTERVIEW,
                LocalDate.of(2026, 11, 24), LocalTime.of(14, 0), false,
                "[Demo Record - Upcoming] Google AI/ML Round 2: Deep Learning, PyTorch tensor ops, transformer attention mechanics, and scalable ML data pipelines. Link: https://meet.google.com/demo-google-interview-round2",
                "https://meet.google.com/demo-google-interview-round2");

        createReminder(user, "Upcoming Interview – Amazon Bar Raiser Coding", ReminderType.INTERVIEW,
                LocalDate.of(2026, 11, 26), LocalTime.of(11, 0), false,
                "[Demo Record - Upcoming] Amazon SDE Bar Raiser: Binary trees, dynamic programming, and Leadership Principles (Customer Obsession, Bias for Action). Link: https://chime.aws/demo-amazon-bar-raiser-round",
                "https://chime.aws/demo-amazon-bar-raiser-round");

        // --- Active Follow-Ups & Deadlines ---
        createReminder(user, "Follow-up with HR – Accenture", ReminderType.FOLLOW_UP,
                LocalDate.of(2026, 11, 22), LocalTime.of(11, 0), false,
                "[Demo Record] Check status on final interview drive for shortlisted candidates.", null);

        createReminder(user, "Google Round 2 Prep Review Deadline", ReminderType.DEADLINE,
                LocalDate.of(2026, 11, 23), LocalTime.of(18, 0), false,
                "[Demo Record] Review transformer architecture and run sample PyTorch code on Google Colab before tomorrow's interview.", null);
    }

    private void createReminder(User user, String title, ReminderType type, LocalDate date, LocalTime time, boolean completed, String notes, String link) {
        if (!reminderRepository.existsByTitleAndUser(title, user)) {
            Reminder r = new Reminder(title, type, date, time, notes);
            r.setUser(user);
            r.setCompleted(completed);
            r.setIsDemo(true);
            reminderRepository.save(r);
        }
    }

    @Transactional
    public void seed4HistoricalResumesAndAnalyses(User user) {
        // Report 1: 52/100 (June 2026 - Initial version)
        seedResumeReport(user,
                "Sahana_Madivalar_Resume_v1_Jun.pdf",
                52,
                LocalDate.of(2026, 6, 10),
                "SAHANA MADIVALAR | B.E. CSE Student\n" +
                "Email: sahana.bengaluru@example.com | Phone: +91 98765 43210\n\n" +
                "OBJECTIVE\nHardworking student looking for any software job to learn and grow.\n\n" +
                "EDUCATION\nSapthagiri NPS University | B.E. Computer Science | 2025-2029\n\n" +
                "SKILLS\nC, Java, HTML\n\n" +
                "PROJECTS\nCollege Calculator: Made a simple calculator using Java swing.",
                "Java, HTML, C",
                "Python, SQL, Machine Learning, Data Structures, Git, Spring Boot, REST APIs",
                "Teamwork",
                "Work Experience, Certifications, Professional Summary, Technical Highlights",
                "Expand project section with quantified results; add Git repository links; include database systems and web frameworks.",
                "Complete AWS Cloud Practitioner or Oracle Certified Java Associate.",
                "Replace generic objective with a focused professional summary highlighting AI & Data Engineering goals.",
                "Adopt modern single-column ATS layout; add bullet points with action verbs.");

        // Report 2: 61/100 (August 2026 - Added SQL & Python)
        seedResumeReport(user,
                "Sahana_Madivalar_Resume_v2_Aug.pdf",
                61,
                LocalDate.of(2026, 8, 1),
                "SAHANA MADIVALAR | Aspiring AI & Data Engineer\n" +
                "Bangalore, India | Email: sahana.bengaluru@example.com | GitHub: github.com/sahana-dev\n\n" +
                "SUMMARY\nComputer science engineering student with foundational knowledge in Java, Python, and SQL database management.\n\n" +
                "EDUCATION\nB.E. Computer Science & Engineering – AI & Data Science | Sapthagiri NPS University | CGPA: 8.5\n\n" +
                "TECHNICAL SKILLS\nJava, Python, SQL, HTML5, CSS3, Git\n\n" +
                "PROJECTS\n1. Student Performance Analyzer: Python script to read CSV data and generate summary statistics.\n2. Library Management System: Java and SQL database application.",
                "Java, Python, SQL, HTML5, CSS3, Git",
                "Machine Learning, Data Structures, PyTorch, Docker, REST APIs, Cloud Foundations",
                "Communication, Problem Solving",
                "Quantified Achievements, Cloud Credentials",
                "Detail metrics such as query execution speedup or percentage accuracy; add live deployment links.",
                "Consider Python Data Science or SQL specialization certifications.",
                "Quantify technical contributions in each academic project.",
                "Standardize date formats and margins for improved ATS parsing accuracy.");

        // Report 3: 73/100 (September 2026 - Added Campus Job Tracker)
        seedResumeReport(user,
                "Sahana_Madivalar_Resume_v3_Oct.pdf",
                73,
                LocalDate.of(2026, 9, 20),
                "SAHANA MADIVALAR | Aspiring AI & Data Engineer\n" +
                "Bangalore, India | sahana.bengaluru@example.com | github.com/sahana-dev | linkedin.com/in/sahana-madivalar\n\n" +
                "PROFESSIONAL SUMMARY\nDetail-oriented B.E. AI & Data Science student at Sapthagiri NPS University with proven hands-on experience in Java full-stack development, Python data processing, and relational database design. Built and deployed full-stack campus placement utilities.\n\n" +
                "TECHNICAL EXPERTISE\n- Languages: Python, Java, SQL, JavaScript\n- Frameworks: Spring Boot, REST APIs\n- Tools: Git, GitHub, MySQL, PostgreSQL, Linux\n- Core: Data Structures, OOP, Relational Modeling\n\n" +
                "PROJECTS\n1. Smart Campus Job Application Portal: Built full-stack tracker using Java, Spring Boot, and PostgreSQL managing 500+ student applications.\n2. Exploratory Data Analytics Pipeline: Cleaned and processed 50,000+ customer records using Python and Pandas.",
                "Python, Java, SQL, Spring Boot, REST APIs, Git, PostgreSQL, Data Structures, OOP",
                "Machine Learning, PyTorch, Docker, Deep Learning, Cloud Deployment",
                "Analytical Thinking, Agile Collaboration, Time Management",
                "Machine Learning Portfolio, Cloud Deployment Experience",
                "Incorporate machine learning model evaluations, ROC-AUC metrics, and cloud containerization.",
                "Pursue Machine Learning / Deep Learning Specialization.",
                "Add measurable benchmarks on system performance and API response times.",
                "Maintain clean standard typography and distinct subsection boundaries.");

        // Report 4: 84/100 (November 2026 - Latest Optimized Version)
        seedResumeReport(user,
                "Sahana_Madivalar_Resume_v4_Latest.pdf",
                84,
                LocalDate.of(2026, 11, 4),
                "SAHANA MADIVALAR | Aspiring AI & Data Engineer\n" +
                "Bangalore, India | sahana.bengaluru@example.com | +91 98765 43210 | github.com/sahana-dev | linkedin.com/in/sahana-madivalar\n\n" +
                "PROFESSIONAL SUMMARY\nProactive B.E. AI & Data Science scholar at Sapthagiri NPS University (Graduation 2029) with strong foundations in Machine Learning, Python, Java, and Distributed Data Systems. Selected as Java Developer Intern at Infosys and shortlisted by Google & Amazon for AI/ML engineering roles. Passionate about architecting scalable predictive models and enterprise software solutions.\n\n" +
                "CORE TECHNICAL COMPETENCIES\n- Programming Languages: Python (NumPy, Pandas, Scikit-Learn), Java (Core Java 21, Spring Boot), SQL\n- Machine Learning & Data: Data Preprocessing, Feature Engineering, Regression, Classification, Exploratory Data Analysis\n- Web & Databases: Spring Boot 3, RESTful APIs, PostgreSQL, MySQL, HTML5, CSS3, JavaScript\n- Developer Tools & Practices: Git, GitHub Actions, Docker basics, Linux CLI, Agile Development\n\n" +
                "FEATURED PROJECTS\n1. CareerPulse – Smart Job Application Tracker with AI Resume Analyzer\n- Engineered high-concurrency Spring Boot 3 application with PostgreSQL handling job applications, reminders, and resume parsing via Apache PDFBox.\n- Built algorithmic keyword extraction engine scoring resumes across 15+ ATS dimensions.\n\n2. Predictive Customer Churn Analytics Engine\n- Trained Random Forest & Logistic Regression models on 25,000+ records achieving 87% test accuracy.\n- Generated feature importance visualizations with Matplotlib & Seaborn.\n\nACHIEVEMENTS & MILESTONES\n- Winner, Inter-Collegiate Coding Hackathon, Bangalore (2025)\n- Java Full Stack Developer Internship Offer Letter, Infosys (Aug 2026)\n- Completed Python for Data Science and Machine Learning Bootcamp",
                "Python, Java, SQL, Machine Learning, Data Structures, Spring Boot, PostgreSQL, Git, Docker, REST APIs, HTML5, CSS3, JavaScript, Data Analysis",
                "Deep Learning, PyTorch, Model Deployment, Kubernetes",
                "Critical Thinking, Communication, Agile Collaboration, Leadership",
                "None (All core ATS sections verified)",
                "Expand deep learning experiments with PyTorch; deploy customer churn model on AWS or Render with Docker.",
                "Prepare for Google Professional Data Engineer or AWS Certified Machine Learning.",
                "Exceptional, measurable bullet points with action verbs and quantifiable impact.",
                "Optimal ATS readability score (100% heading and font compliance).");
    }

    private void seedResumeReport(User user, String fileName, int score, LocalDate uploadDate,
                                 String extractedText, String techSkills, String missingSkills,
                                 String softSkills, String missingSections, String projectSuggestions,
                                 String certRecs, String summarySuggestions, String formattingSuggestions) {
        Resume resume = resumeRepository.findByOriginalFileNameAndUser(fileName, user)
                .orElseGet(() -> {
                    Resume r = new Resume("demo_" + fileName, fileName, "application/pdf", 145000L, "uploads/resumes/" + fileName, extractedText);
                    r.setUser(user);
                    r.setIsDemo(true);
                    return r;
                });

        resume.setUploadDate(uploadDate.atTime(10, 30));
        resume.setExtractedText(extractedText);
        resume.setIsDemo(true);
        resume = resumeRepository.save(resume);

        Optional<ResumeAnalysis> analysisOpt = resumeAnalysisRepository.findByResumeId(resume.getId());
        ResumeAnalysis analysis = analysisOpt.orElseGet(ResumeAnalysis::new);
        analysis.setResume(resume);
        analysis.setAtsScore(score);
        analysis.setTechnicalSkills(techSkills);
        analysis.setMissingSkills(missingSkills);
        analysis.setSoftSkills(softSkills);
        analysis.setMissingSections(missingSections);
        analysis.setProjectSuggestions(projectSuggestions);
        analysis.setCertificationRecommendations(certRecs);
        analysis.setSummarySuggestions(summarySuggestions);
        analysis.setFormattingSuggestions(formattingSuggestions);
        analysis.setWordCount(extractedText.split("\\s+").length);
        analysis.setContactInfoPresent(true);
        analysis.setAnalyzedAt(uploadDate.atTime(10, 35));
        resumeAnalysisRepository.save(analysis);
    }

    private void seedInitialChatAssistant(User user) {
        if (chatMessageRepository.findAllByUserOrderByCreatedAtAsc(user).isEmpty()) {
            ChatMessage msg = new ChatMessage(
                "assistant",
                "Hello Sahana! 👋 I am your AI Career Assistant. I see you're preparing for your upcoming Google AI/ML Round 2 and Amazon Bar Raiser interviews, while holding an internship offer from Infosys. How can I help you practice today? We can run mock interview questions, review PyTorch algorithms, or refine your application notes.",
                "RULE_BASED"
            );
            msg.setUser(user);
            chatMessageRepository.save(msg);
        }
    }

    /**
     * Clears ONLY demo records belonging to the specified user.
     * Preserves real user records and personal configuration.
     */
    @Transactional
    public void clearDemoData(User user) {
        if (user == null) return;
        log.info("Clearing demo records for user ID {} ('{}')...", user.getId(), user.getEmail());
        reminderRepository.deleteByUserAndIsDemoTrue(user);

        // Unlink any non-demo reminders pointing to demo applications
        for (JobApplication app : applicationRepository.findAllByUser(user)) {
            if (Boolean.TRUE.equals(app.getIsDemo())) {
                for (Reminder r : reminderRepository.findByApplication(app)) {
                    r.setApplication(null);
                    reminderRepository.save(r);
                }
            }
        }
        applicationRepository.deleteByUserAndIsDemoTrue(user);

        // Unlink any job matches pointing to demo resumes
        for (Resume res : resumeRepository.findAllByUserOrderByUploadDateDesc(user)) {
            if (Boolean.TRUE.equals(res.getIsDemo())) {
                for (JobMatch jm : jobMatchRepository.findByResume(res)) {
                    jm.setResume(null);
                    jobMatchRepository.save(jm);
                }
            }
        }
        resumeRepository.deleteByUserAndIsDemoTrue(user);
        log.info("Demo records cleared successfully for user ID {}.", user.getId());
    }

    /**
     * Restores the complete historical demo experience for the current user.
     */
    @Transactional
    public void restoreDemoData(User user) {
        if (user == null) return;
        clearDemoData(user);
        seedBengaluruCompanies(user);
        seed18HistoricalApplications(user);
        seedHistoricalRemindersAndInterviews(user);
        seed4HistoricalResumesAndAnalyses(user);
        log.info("Demo data restored for user ID {}.", user.getId());
    }
}
