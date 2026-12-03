package com.tracker.service;

import com.tracker.model.Company;
import com.tracker.model.User;
import com.tracker.repository.CompanyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    private static final Logger log = LoggerFactory.getLogger(CompanyService.class);

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserService userService;

    public List<Company> getAllCompanies() {
        User currentUser = userService.getCurrentUser();
        return getCompaniesForUser(currentUser);
    }

    public List<Company> getCompaniesForUser(User user) {
        if (user == null) {
            return Collections.emptyList();
        }
        try {
            long userCount = companyRepository.countByUser(user);
            if (userCount == 0) {
                seedTargetCompaniesForUser(user);
            }
            List<Company> list = companyRepository.findAllByUserOrUserIsNullOrderByNameAsc(user);
            return list != null ? list : Collections.emptyList();
        } catch (Exception ex) {
            log.error("Error loading companies for user '{}': {}", user.getEmail(), ex.getMessage(), ex);
            return Collections.emptyList();
        }
    }

    public List<Company> searchCompanies(String keyword) {
        User currentUser = userService.getCurrentUser();
        return searchCompanies(keyword, currentUser);
    }

    public List<Company> searchCompanies(String keyword, User user) {
        if (user == null) {
            return Collections.emptyList();
        }
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return getCompaniesForUser(user);
            }
            String clean = keyword.trim();
            List<Company> results = companyRepository.searchCompaniesByUser(user, clean);
            return results != null ? results : Collections.emptyList();
        } catch (Exception ex) {
            log.error("Error searching companies with keyword '{}': {}", keyword, ex.getMessage(), ex);
            return getCompaniesForUser(user);
        }
    }

    public Optional<Company> getCompanyById(Long id) {
        return companyRepository.findById(id);
    }

    @Transactional
    public Company saveCompany(Company company) {
        User currentUser = userService.getCurrentUser();
        return saveCompany(company, currentUser);
    }

    @Transactional
    public Company saveCompany(Company company, User user) {
        if (company == null) return null;
        if (user == null) {
            throw new IllegalArgumentException("You must be signed in to add or update a company.");
        }
        if (company.getUser() == null) {
            company.setUser(user);
        }
        if (company.getRating() == null) {
            company.setRating(4.0);
        }
        String cleanName = company.getName() != null ? company.getName().trim() : "";
        company.setName(cleanName);

        // First check if THIS user already has this company
        List<Company> userMatches = companyRepository.findAllByNameIgnoreCaseAndUser(cleanName, user);
        if (!userMatches.isEmpty()) {
            Company comp = userMatches.get(0);
            if (company.getIndustry() != null && !company.getIndustry().isBlank()) {
                comp.setIndustry(company.getIndustry().trim());
            }
            if (company.getLocation() != null && !company.getLocation().isBlank()) {
                comp.setLocation(company.getLocation().trim());
            }
            if (company.getWebsite() != null && !company.getWebsite().isBlank()) {
                comp.setWebsite(company.getWebsite().trim());
            }
            return companyRepository.save(comp);
        }

        // Claim an unowned global record if present
        List<Company> allMatches = companyRepository.findAllByNameIgnoreCase(cleanName);
        for (Company match : allMatches) {
            if (match.getUser() == null) {
                match.setUser(user);
                if (company.getIndustry() != null && !company.getIndustry().isBlank()) {
                    match.setIndustry(company.getIndustry().trim());
                }
                if (company.getLocation() != null && !company.getLocation().isBlank()) {
                    match.setLocation(company.getLocation().trim());
                }
                if (company.getWebsite() != null && !company.getWebsite().isBlank()) {
                    match.setWebsite(company.getWebsite().trim());
                }
                return companyRepository.save(match);
            }
        }

        return companyRepository.save(company);
    }

    @Transactional
    public Company getOrCreateCompany(String name, String location) {
        User currentUser = userService.getCurrentUser();
        return getOrCreateCompany(name, location, currentUser);
    }

    @Transactional
    public Company getOrCreateCompany(String name, String location, User user) {
        if (name == null || name.isBlank() || user == null) return null;
        String cleanName = name.trim();
        List<Company> existing = companyRepository.findAllByNameIgnoreCaseAndUser(cleanName, user);
        if (!existing.isEmpty()) {
            return existing.get(0);
        }

        // Claim unowned company if one exists
        List<Company> globalExisting = companyRepository.findAllByNameIgnoreCase(cleanName);
        for (Company c : globalExisting) {
            if (c.getUser() == null) {
                c.setUser(user);
                return companyRepository.save(c);
            }
        }

        try {
            Company c = new Company();
            c.setName(cleanName);
            c.setLocation(location);
            c.setIndustry("Technology & Software");
            c.setRating(4.2);
            c.setUser(user);
            return companyRepository.save(c);
        } catch (Exception ex) {
            log.warn("Notice: could not auto-create company '{}': {}", cleanName, ex.getMessage());
            return null;
        }
    }

    @Transactional
    public void deleteCompany(Long id) {
        User currentUser = userService.getCurrentUser();
        deleteCompany(id, currentUser);
    }

    @Transactional
    public void deleteCompany(Long id, User user) {
        if (id == null || user == null) return;
        Optional<Company> opt = companyRepository.findByIdAndUser(id, user);
        if (opt.isPresent()) {
            companyRepository.delete(opt.get());
            return;
        }
        Optional<Company> global = companyRepository.findById(id);
        if (global.isPresent() && global.get().getUser() == null) {
            companyRepository.delete(global.get());
        }
    }

    public void seedTargetCompaniesForUser(User user) {
        if (user == null) return;
        log.info("Seeding realistic target companies for user '{}'...", user.getEmail());

        List<Company> defaultCompanies = List.of(
            new Company("Google", "Cloud, AI & Search Platforms", "Old Airport Road / ORR, Bangalore", "https://careers.google.com", 4.6, user),
            new Company("Microsoft", "Enterprise Cloud & AI Solutions", "Lavelle Road, Bangalore", "https://careers.microsoft.com", 4.5, user),
            new Company("Amazon", "E-Commerce & AWS Cloud Infrastructure", "World Trade Center, Malleswaram, Bangalore", "https://amazon.jobs", 4.3, user),
            new Company("Infosys", "IT Services & Enterprise Consulting", "Electronic City, Bangalore", "https://www.infosys.com/careers", 4.0, user),
            new Company("TCS", "Global IT & Technology Solutions", "Whitefield, Bangalore", "https://www.tcs.com/careers", 4.1, user),
            new Company("Wipro", "Cloud Solutions & Cognitive IT", "Sarjapur Road, Bangalore", "https://careers.wipro.com", 3.9, user),
            new Company("Accenture", "Management & Technology Consulting", "Outer Ring Road, Bellandur, Bangalore", "https://www.accenture.com/in-en/careers", 4.2, user),
            new Company("IBM", "Hybrid Cloud & Quantum Systems", "Manyata Tech Park, Nagavara, Bangalore", "https://www.ibm.com/in-en/employment", 4.2, user),
            new Company("NVIDIA", "Accelerated Computing & AI Hardware", "Whitefield, Bangalore", "https://www.nvidia.com/en-us/about-nvidia/careers", 4.7, user),
            new Company("Oracle", "Cloud Infrastructure & Database Systems", "Marathahalli - Sarjapur ORR, Bangalore", "https://www.oracle.com/careers", 4.1, user),
            new Company("Deloitte", "Audit, Consulting & Risk Advisory", "Prestige Trade Tower, Palace Road, Bangalore", "https://www2.deloitte.com/careers", 4.1, user),
            new Company("Flipkart", "E-Commerce & Retail Technology", "Devarabeesanahalli, Outer Ring Road, Bangalore", "https://www.flipkartcareers.com", 4.3, user),
            new Company("Adobe", "Digital Media & Creative Cloud", "Prestige Tech Park, Bangalore", "https://careers.adobe.com", 4.5, user),
            new Company("Zoho", "SaaS & Enterprise Business Applications", "Bannerghatta Road, Bangalore", "https://www.zoho.com/careers", 4.4, user),
            new Company("Cisco", "Networking, Security & Cloud Collaboration", "Cessna Business Park, Kadubeesanahalli, Bangalore", "https://jobs.cisco.com", 4.3, user)
        );

        for (Company c : defaultCompanies) {
            String compName = c.getName().trim();
            try {
                if (!companyRepository.findAllByNameIgnoreCaseAndUser(compName, user).isEmpty()) {
                    continue;
                }
                // Check if an unowned global company exists to claim
                List<Company> matches = companyRepository.findAllByNameIgnoreCase(compName);
                Company unowned = matches.stream().filter(m -> m.getUser() == null).findFirst().orElse(null);
                if (unowned != null) {
                    unowned.setUser(user);
                    if (unowned.getIndustry() == null || unowned.getIndustry().isBlank()) {
                        unowned.setIndustry(c.getIndustry());
                    }
                    if (unowned.getLocation() == null || unowned.getLocation().isBlank()) {
                        unowned.setLocation(c.getLocation());
                    }
                    if (unowned.getWebsite() == null || unowned.getWebsite().isBlank()) {
                        unowned.setWebsite(c.getWebsite());
                    }
                    if (unowned.getRating() == null) {
                        unowned.setRating(c.getRating());
                    }
                    companyRepository.save(unowned);
                } else {
                    c.setNotes("Top target technology employer in Bangalore actively recruiting for engineering, AI/ML, and cloud roles.");
                    companyRepository.save(c);
                }
            } catch (Exception ex) {
                log.warn("Notice: could not seed company '{}': {}", compName, ex.getMessage());
            }
        }
        log.info("Finished seeding/updating target companies for user '{}'.", user.getEmail());
    }
}
