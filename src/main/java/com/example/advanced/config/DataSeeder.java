package com.example.advanced.config;

import com.example.advanced.entity.*;
import com.example.advanced.repository.AppUserRepository;
import com.example.advanced.repository.DeductionRepository;
import com.example.advanced.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Loads demo users, employees, and deduction rates on first startup (skipped in test profile). */
@Configuration
@Profile("!test")
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(
            EmployeeRepository employeeRepository,
            DeductionRepository deductionRepository,
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            seedDeductions(deductionRepository);
            if (employeeRepository.count() == 0) {
                seedEmployees(employeeRepository);
            }
            if (appUserRepository.count() == 0) {
                seedUsers(appUserRepository, employeeRepository, passwordEncoder);
            }
        };
    }

    private void seedDeductions(DeductionRepository repository) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(createDeduction("House", "14.00", DeductionCategory.ALLOWANCE));
        repository.save(createDeduction("Transport", "14.00", DeductionCategory.ALLOWANCE));
        repository.save(createDeduction("EmployeeTax", "30.00", DeductionCategory.DEDUCTION));
        repository.save(createDeduction("Pension", "6.00", DeductionCategory.DEDUCTION));
        repository.save(createDeduction("MedicalInsurance", "5.00", DeductionCategory.DEDUCTION));
        repository.save(createDeduction("Others", "4.00", DeductionCategory.DEDUCTION));
    }

    private Deduction createDeduction(String name, String percentage, DeductionCategory category) {
        Deduction deduction = new Deduction();
        deduction.setName(name);
        deduction.setPercentage(new BigDecimal(percentage));
        deduction.setCategory(category);
        deduction.setActive(true);
        return deduction;
    }

    private void seedEmployees(EmployeeRepository repository) {
        repository.save(createEmployee(
                "Peter", "Mugisha", "peter.mugisha@gov.rw", "GASABO", "+250788100001",
                LocalDate.of(1985, 3, 15), "EMP001", "Finance", "Accountant",
                new BigDecimal("700000.00"), EmploymentStatus.ACTIVE, LocalDate.of(2018, 1, 10)));

        repository.save(createEmployee(
                "Alice", "Uwase", "alice.uwase@gov.rw", "MUSANZE", "+250788200002",
                LocalDate.of(1990, 7, 22), "EMP002", "Human Resources", "HR Officer",
                new BigDecimal("550000.00"), EmploymentStatus.ACTIVE, LocalDate.of(2020, 6, 1)));

        repository.save(createEmployee(
                "Jean", "Habimana", "jean.habimana@gov.rw", "HUYE", "+250788300003",
                LocalDate.of(1978, 11, 5), "EMP003", "IT", "Systems Analyst",
                new BigDecimal("800000.00"), EmploymentStatus.INACTIVE, LocalDate.of(2015, 9, 20)));
    }

    private Employee createEmployee(
            String firstName, String lastName, String email, String district, String mobile,
            LocalDate dob, String employeeId, String department, String position,
            BigDecimal salary, EmploymentStatus status, LocalDate joiningDate) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setDistrict(district);
        employee.setMobile(mobile);
        employee.setDateOfBirth(dob);

        Employment employment = new Employment();
        employment.setEmployeeId(employeeId);
        employment.setDepartment(department);
        employment.setPosition(position);
        employment.setSalary(salary);
        employment.setStatus(status);
        employment.setJoiningDate(joiningDate);
        employee.setEmployment(employment);
        return employee;
    }

    private void seedUsers(
            AppUserRepository userRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder) {
        AppUser admin = new AppUser();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(UserRole.ADMIN);
        userRepository.save(admin);

        employeeRepository.findAll().stream()
                .filter(e -> e.getEmployment() != null && e.getEmployment().getStatus() == EmploymentStatus.ACTIVE)
                .forEach(employee -> {
                    AppUser user = new AppUser();
                    user.setUsername(employee.getEmail());
                    user.setPassword(passwordEncoder.encode("employee123"));
                    user.setRole(UserRole.EMPLOYEE);
                    user.setEmployee(employee);
                    userRepository.save(user);
                });
    }
}
