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
        try {
            if (user != null) {
                long userCount = companyRepository.countByUser(user);
                long totalCount = companyRepository.count();
                // If user has fewer than 10 companies or total is fewer than 15, seed or link them safely
                if (userCount < 10 || totalCount < 15) {
                    seedTargetCompaniesForUser(user);
                }
                List<Company> list = companyRepository.findAllByUserOrUserIsNullOrderByNameAsc(user);
                if (list != null && !list.isEmpty()) {
                    return list;
                }
            }
            return companyRepository.findAllByOrderByNameAsc();
        } catch (Exception ex) {
            log.error("Error loading companies for user: {}", ex.getMessage(), ex);
            try {
                return companyRepository.findAllByOrderByNameAsc();
            } catch (Exception e) {
                return Collections.emptyList();
            }
        }
    }

    public List<Company> searchCompanies(String keyword) {
        User currentUser = userService.getCurrentUser();
        return searchCompanies(keyword, currentUser);
    }

    public List<Company> searchCompanies(String keyword, User user) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return getCompaniesForUser(user);
            }
            String clean = keyword.trim();
            if (user != null) {
                return companyRepository.searchCompaniesByUser(user, clean);
            }
            return companyRepository.findByNameContainingIgnoreCaseOrIndustryContainingIgnoreCase(clean, clean);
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
        if (company.getUser() == null && user != null) {
            company.setUser(user);
        }
        if (company.getRating() == null) {
            company.setRating(4.0);
        }
        String cleanName = company.getName() != null ? company.getName().trim() : "";
        Optional<Company> existing = companyRepository.findByNameIgnoreCase(cleanName);
        if (existing.isPresent()) {
            Company comp = existing.get();
            if (company.getIndustry() != null && !company.getIndustry().isBlank()) {
                comp.setIndustry(company.getIndustry().trim());
            }
            if (company.getLocation() != null && !company.getLocation().isBlank()) {
                comp.setLocation(company.getLocation().trim());
            }
            if (company.getWebsite() != null && !company.getWebsite().isBlank()) {
                comp.setWebsite(company.getWebsite().trim());
            }
            if (user != null) {
                comp.setUser(user);
            }
            return companyRepository.save(comp);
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
        if (name == null || name.isBlank()) return null;
        String cleanName = name.trim();
        Optional<Company> existing = (user != null)
                ? companyRepository.findByNameIgnoreCaseAndUser(cleanName, user)
                : companyRepository.findByNameIgnoreCase(cleanName);

        if (existing.isPresent()) {
            return existing.get();
        }

        // Also check if company exists globally
        Optional<Company> globalExisting = companyRepository.findByNameIgnoreCase(cleanName);
        if (globalExisting.isPresent()) {
            Company c = globalExisting.get();
            if (user != null && c.getUser() == null) {
                c.setUser(user);
                companyRepository.save(c);
            }
            return c;
        }

        Company c = new Company();
        c.setName(cleanName);
        c.setLocation(location);
        c.setIndustry("Technology & Software");
        c.setRating(4.2);
        c.setUser(user);
        return companyRepository.save(c);
    }

    @Transactional
    public void deleteCompany(Long id) {
        User currentUser = userService.getCurrentUser();
        deleteCompany(id, currentUser);
    }

    @Transactional
    public void deleteCompany(Long id, User user) {
        if (id == null) return;
        try {
            if (user != null) {
                Optional<Company> opt = companyRepository.findByIdAndUser(id, user);
                if (opt.isPresent()) {
                    companyRepository.delete(opt.get());
                    return;
                }
                Optional<Company> global = companyRepository.findById(id);
                if (global.isPresent() && global.get().getUser() == null) {
                    companyRepository.delete(global.get());
                    return;
                }
            } else {
                companyRepository.deleteById(id);
            }
        } catch (Exception ex) {
            log.error("Error deleting company ID {}: {}", id, ex.getMessage(), ex);
        }
    }

    @Transactional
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
                // Check if company exists globally or for this user
                Optional<Company> existing = companyRepository.findByNameIgnoreCase(compName);
                if (existing.isPresent()) {
                    Company comp = existing.get();
                    if (comp.getUser() == null) {
                        comp.setUser(user);
                    }
                    if (comp.getIndustry() == null || comp.getIndustry().isBlank()) {
                        comp.setIndustry(c.getIndustry());
                    }
                    if (comp.getLocation() == null || comp.getLocation().isBlank()) {
                        comp.setLocation(c.getLocation());
                    }
                    if (comp.getWebsite() == null || comp.getWebsite().isBlank()) {
                        comp.setWebsite(c.getWebsite());
                    }
                    if (comp.getRating() == null) {
                        comp.setRating(c.getRating());
                    }
                    companyRepository.save(comp);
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
