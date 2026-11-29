package com.tracker.service;

import com.tracker.model.Company;
import com.tracker.model.User;
import com.tracker.repository.CompanyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        if (user != null) {
            long count = companyRepository.countByUser(user);
            if (count == 0) {
                seedTargetCompaniesForUser(user);
            }
            return companyRepository.findAllByUserOrUserIsNullOrderByNameAsc(user);
        }
        return companyRepository.findAllByOrderByNameAsc();
    }

    public List<Company> searchCompanies(String keyword) {
        User currentUser = userService.getCurrentUser();
        return searchCompanies(keyword, currentUser);
    }

    public List<Company> searchCompanies(String keyword, User user) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getCompaniesForUser(user);
        }
        if (user != null) {
            return companyRepository.searchCompaniesByUser(user, keyword.trim());
        }
        return companyRepository.findByNameContainingIgnoreCaseOrIndustryContainingIgnoreCase(keyword.trim(), keyword.trim());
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
        if (company.getUser() == null && user != null) {
            company.setUser(user);
        }
        if (company.getRating() == null) {
            company.setRating(4.0);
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
            if (companyRepository.findByNameIgnoreCaseAndUser(c.getName(), user).isEmpty()) {
                c.setNotes("Top target technology employer in Bangalore actively recruiting for engineering, AI/ML, and cloud roles.");
                companyRepository.save(c);
            }
        }
        log.info("Seeded 15 target companies for user '{}'.", user.getEmail());
    }
}
