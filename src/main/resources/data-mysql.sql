-- Sample Seed Data for Job Portal Application
-- Passwords are all BCrypt encoded for 'password123': $2a$10$w09Zq8g9qY1fA/fGkWXWbODQe4wO4e3pqv2H6jI.d1e7j1S72.eey
-- Or generated dynamically via Spring Boot DataInitializer on startup!

USE jobportal_db;

-- 1. Insert Initial Recruiters and Job Seekers
INSERT INTO users (id, email, password, full_name, role, phone, company_name, company_website, headline, skills, experience_years, education) VALUES
(1, 'recruiter@techcorp.com', '$2a$10$tJ9fF7X4i.gI2p/23p2/8u6qF8R1K4T8O9b7e7V.L9C2S5Q8O9.W2', 'Sarah Jenkins', 'RECRUITER', '+1 555-0192', 'TechCorp Innovations', 'https://techcorp.example.com', 'Senior Tech Talent Lead', 'Technical Recruiting, Talent Acquisition', 8, 'M.S. Human Resources'),
(2, 'recruiter@cloudscale.io', '$2a$10$tJ9fF7X4i.gI2p/23p2/8u6qF8R1K4T8O9b7e7V.L9C2S5Q8O9.W2', 'Marcus Vance', 'RECRUITER', '+1 555-0284', 'CloudScale Systems', 'https://cloudscale.example.com', 'Director of Engineering Hiring', 'Executive Search, Cloud Talent', 10, 'B.S. Business Management'),
(3, 'alex.coder@gmail.com', '$2a$10$tJ9fF7X4i.gI2p/23p2/8u6qF8R1K4T8O9b7e7V.L9C2S5Q8O9.W2', 'Alex Rivera', 'JOB_SEEKER', '+1 555-0371', NULL, NULL, 'Full Stack Java & Spring Boot Developer', 'Java 21, Spring Boot, MySQL, REST API, React, Docker', 4, 'B.Tech Computer Science'),
(4, 'priya.dev@gmail.com', '$2a$10$tJ9fF7X4i.gI2p/23p2/8u6qF8R1K4T8O9b7e7V.L9C2S5Q8O9.W2', 'Priya Sharma', 'JOB_SEEKER', '+1 555-0462', NULL, NULL, 'Senior Backend & Cloud Architect', 'Java, Microservices, Kubernetes, AWS, Kafka, Hibernate', 6, 'M.S. Software Engineering')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name);

-- 2. Insert Featured Jobs
INSERT INTO jobs (id, title, company_name, location, workplace_type, job_type, category, experience_level, min_salary, max_salary, currency, description, requirements, benefits, is_active, recruiter_id, deadline) VALUES
(1, 'Senior Java Backend Engineer', 'TechCorp Innovations', 'San Francisco, CA', 'HYBRID', 'FULL_TIME', 'Software Engineering', 'Senior', 135000.00, 165000.00, 'USD', 
 'We are looking for a high-performing Senior Java Engineer to lead our enterprise cloud services development. You will design scalable microservices and optimize high-throughput distributed architectures.',
 '5+ years experience in Java and Spring Boot\nProficiency in Hibernate/JPA and MySQL optimization\nExperience building and consuming RESTful APIs\nKnowledge of Docker and CI/CD pipelines',
 'Comprehensive health, dental, and vision insurance\n401(k) matching up to 5%\n$2,500 annual learning stipend\nFlexible work hours and remote allowance',
 TRUE, 1, '2026-12-31'),

(2, 'Full Stack Java Developer', 'TechCorp Innovations', 'Austin, TX', 'REMOTE', 'FULL_TIME', 'Software Engineering', 'Mid Level', 95000.00, 125000.00, 'USD',
 'Join our core platform team building modern web applications. You will collaborate with product designers, implement robust REST endpoints in Spring Boot, and build responsive frontend user interfaces.',
 '3+ years experience with Java, Spring Boot, and relational databases (MySQL/PostgreSQL)\nStrong knowledge of HTML5, CSS3, JavaScript (ES6+)\nExperience with Git and Agile development',
 'Remote work flexibility with home office setup budget\nUnlimited paid time off\nWellness programs and mental health support',
 TRUE, 1, '2026-12-15'),

(3, 'Cloud Infrastructure & DevOps Engineer', 'CloudScale Systems', 'Seattle, WA', 'HYBRID', 'FULL_TIME', 'DevOps', 'Senior', 140000.00, 175000.00, 'USD',
 'CloudScale Systems is seeking a talented DevOps Engineer to manage our Kubernetes clusters, AWS infrastructure, and automate our multi-region deployment pipelines.',
 'Strong background in Linux, Docker, and Kubernetes\nExperience with Terraform or CloudFormation\nProficiency in scripting (Bash, Python, or Go)\nUnderstanding of MySQL clustering and backup automation',
 'Top-tier medical coverage\nStock options and annual performance bonus\nCatered lunches and gym membership',
 TRUE, 2, '2027-01-15'),

(4, 'Frontend UI/UX Web Developer', 'CloudScale Systems', 'Remote', 'REMOTE', 'FULL_TIME', 'Product & Design', 'Mid Level', 90000.00, 115000.00, 'USD',
 'Help us build intuitive dashboards and self-service portals. You will translate wireframes into clean, accessible, and fast web experiences using modern CSS and JavaScript.',
 'Strong expertise in responsive web design, CSS Grid/Flexbox\nDeep understanding of vanilla JavaScript and modern frameworks\nEye for UI design details and usability',
 'Competitive salary + equity\nFlexible working hours\nAnnual company retreats',
 TRUE, 2, '2026-12-20')
ON DUPLICATE KEY UPDATE title=VALUES(title);
