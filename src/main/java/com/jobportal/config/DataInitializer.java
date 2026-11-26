package com.jobportal.config;

import com.jobportal.model.*;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
        UserRepository userRepository,
        JobRepository jobRepository,
        JobApplicationRepository applicationRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Database is empty. Seeding initial Job Portal demo users and jobs...");

            // 1. Create Recruiters
            User recruiter1 = new User();
            recruiter1.setEmail("recruiter@techcorp.com");
            recruiter1.setPassword(passwordEncoder.encode("password123"));
            recruiter1.setFullName("Sarah Jenkins");
            recruiter1.setRole(Role.RECRUITER);
            recruiter1.setPhone("+1 (555) 019-2834");
            recruiter1.setCompanyName("TechCorp Innovations");
            recruiter1.setCompanyWebsite("https://techcorp.example.com");
            recruiter1.setHeadline("Head of Technical Talent Acquisition");
            recruiter1.setExperienceYears(8);
            userRepository.save(recruiter1);

            User recruiter2 = new User();
            recruiter2.setEmail("recruiter@cloudscale.io");
            recruiter2.setPassword(passwordEncoder.encode("password123"));
            recruiter2.setFullName("Marcus Vance");
            recruiter2.setRole(Role.RECRUITER);
            recruiter2.setPhone("+1 (555) 028-4921");
            recruiter2.setCompanyName("CloudScale Systems");
            recruiter2.setCompanyWebsite("https://cloudscale.example.com");
            recruiter2.setHeadline("Director of Engineering Hiring");
            recruiter2.setExperienceYears(10);
            userRepository.save(recruiter2);

            // 2. Create Job Seekers
            User seeker1 = new User();
            seeker1.setEmail("alex.coder@gmail.com");
            seeker1.setPassword(passwordEncoder.encode("password123"));
            seeker1.setFullName("Alex Rivera");
            seeker1.setRole(Role.JOB_SEEKER);
            seeker1.setPhone("+1 (555) 037-1849");
            seeker1.setHeadline("Full Stack Java & Spring Boot Developer");
            seeker1.setSkills("Java 21, Spring Boot, Spring Security, Hibernate, MySQL, Docker, React, REST APIs");
            seeker1.setExperienceYears(4);
            seeker1.setEducation("B.Tech in Computer Science");
            userRepository.save(seeker1);

            User seeker2 = new User();
            seeker2.setEmail("priya.dev@gmail.com");
            seeker2.setPassword(passwordEncoder.encode("password123"));
            seeker2.setFullName("Priya Sharma");
            seeker2.setRole(Role.JOB_SEEKER);
            seeker2.setPhone("+1 (555) 046-2738");
            seeker2.setHeadline("Senior Cloud Architect & Microservices Specialist");
            seeker2.setSkills("Java, Spring Cloud, AWS, Kubernetes, MySQL, Kafka, Redis, CI/CD");
            seeker2.setExperienceYears(7);
            seeker2.setEducation("M.S. in Software Systems");
            userRepository.save(seeker2);

            // 3. Create Sample Jobs
            Job job1 = new Job();
            job1.setTitle("Senior Java Backend Engineer");
            job1.setCompanyName("TechCorp Innovations");
            job1.setLocation("San Francisco, CA");
            job1.setWorkplaceType(WorkplaceType.HYBRID);
            job1.setJobType(JobType.FULL_TIME);
            job1.setCategory("Software Engineering");
            job1.setExperienceLevel("Senior");
            job1.setMinSalary(new BigDecimal("130000.00"));
            job1.setMaxSalary(new BigDecimal("165000.00"));
            job1.setCurrency("USD");
            job1.setDescription("TechCorp is seeking an experienced Senior Java Backend Engineer to design and scale enterprise microservices processing millions of daily transactions.");
            job1.setRequirements("• 5+ years of Java backend experience\n• Strong expertise in Spring Boot, Spring Security, and JPA/Hibernate\n• Deep understanding of MySQL database optimization and indexing\n• Experience with RESTful API design and Docker containers");
            job1.setBenefits("• Comprehensive medical, dental, and vision insurance\n• 401(k) matching up to 5%\n• Flexible hybrid schedule (2 days in office)\n• $2,500 annual continuous learning budget");
            job1.setIsActive(true);
            job1.setRecruiter(recruiter1);
            job1.setDeadline(LocalDate.now().plusDays(45));
            jobRepository.save(job1);

            Job job2 = new Job();
            job2.setTitle("Full Stack Java Developer");
            job2.setCompanyName("TechCorp Innovations");
            job2.setLocation("Austin, TX");
            job2.setWorkplaceType(WorkplaceType.REMOTE);
            job2.setJobType(JobType.FULL_TIME);
            job2.setCategory("Software Engineering");
            job2.setExperienceLevel("Mid Level");
            job2.setMinSalary(new BigDecimal("95000.00"));
            job2.setMaxSalary(new BigDecimal("125000.00"));
            job2.setCurrency("USD");
            job2.setDescription("Join our rapid product team building next-generation portals. You will build clean REST APIs in Spring Boot and modern frontend web dashboards.");
            job2.setRequirements("• 3+ years in full stack web development\n• Hands-on proficiency with Spring Boot, HTML5, CSS3, JavaScript\n• Familiarity with MySQL database schema design\n• Solid git version control practices");
            job2.setBenefits("• 100% remote flexibility with home office stipend\n• Unlimited paid time off\n• Generous annual performance bonus");
            job2.setIsActive(true);
            job2.setRecruiter(recruiter1);
            job2.setDeadline(LocalDate.now().plusDays(30));
            jobRepository.save(job2);

            Job job3 = new Job();
            job3.setTitle("Cloud Infrastructure & DevOps Specialist");
            job3.setCompanyName("CloudScale Systems");
            job3.setLocation("Seattle, WA");
            job3.setWorkplaceType(WorkplaceType.HYBRID);
            job3.setJobType(JobType.FULL_TIME);
            job3.setCategory("DevOps");
            job3.setExperienceLevel("Senior");
            job3.setMinSalary(new BigDecimal("140000.00"));
            job3.setMaxSalary(new BigDecimal("175000.00"));
            job3.setCurrency("USD");
            job3.setDescription("CloudScale Systems is looking for a DevOps Engineer to manage multi-region Kubernetes clusters, CI/CD automated deployments, and high-availability database clusters.");
            job3.setRequirements("• 4+ years managing production cloud infrastructure (AWS/GCP)\n• Strong expertise in Kubernetes, Docker, and Terraform\n• Experience with MySQL replication and automated backup recovery\n• Proficiency in shell scripting and automation");
            job3.setBenefits("• Competitive salary and stock options\n• Health and wellness allowance\n• Relocation package available");
            job3.setIsActive(true);
            job3.setRecruiter(recruiter2);
            job3.setDeadline(LocalDate.now().plusDays(60));
            jobRepository.save(job3);

            Job job4 = new Job();
            job4.setTitle("Data Platform Engineer (Java & Python)");
            job4.setCompanyName("CloudScale Systems");
            job4.setLocation("New York, NY");
            job4.setWorkplaceType(WorkplaceType.REMOTE);
            job4.setJobType(JobType.FULL_TIME);
            job4.setCategory("Data & AI");
            job4.setExperienceLevel("Mid Level");
            job4.setMinSalary(new BigDecimal("110000.00"));
            job4.setMaxSalary(new BigDecimal("140000.00"));
            job4.setCurrency("USD");
            job4.setDescription("Design real-time ingestion pipelines and ETL workflows powering customer intelligence dashboards.");
            job4.setRequirements("• 3+ years experience with Java or Python data pipelines\n• Strong SQL skills (MySQL/PostgreSQL) and schema tuning\n• Familiarity with message brokers (Kafka or RabbitMQ)\n• Understanding of data modeling best practices");
            job4.setBenefits("• Competitive base + equity compensation\n• Flexible hours and remote work\n• Health, dental, and vision coverage");
            job4.setIsActive(true);
            job4.setRecruiter(recruiter2);
            job4.setDeadline(LocalDate.now().plusDays(40));
            jobRepository.save(job4);

            // 4. Create Initial Sample Applications
            JobApplication app1 = new JobApplication();
            app1.setJob(job1);
            app1.setApplicant(seeker1);
            app1.setStatus(ApplicationStatus.UNDER_REVIEW);
            app1.setCoverLetter("Dear Hiring Team at TechCorp, I have 4 years of hands-on experience building enterprise Spring Boot microservices with Hibernate and MySQL. I would love to contribute to your core backend engineering team!");
            app1.setRecruiterNotes("Strong Java and Spring Boot fundamentals. Scheduled for initial screening.");
            applicationRepository.save(app1);

            JobApplication app2 = new JobApplication();
            app2.setJob(job3);
            app2.setApplicant(seeker2);
            app2.setStatus(ApplicationStatus.SHORTLISTED);
            app2.setCoverLetter("Hi Marcus, I have 7 years of distributed systems and cloud infrastructure experience with Kubernetes and AWS. My background fits the Senior DevOps posting perfectly.");
            app2.setRecruiterNotes("Impressive portfolio and certifications. Moving to technical round.");
            applicationRepository.save(app2);

            log.info("Demo data seeding completed successfully!");
        }
    }
}
