package com.enterprise.support.config;

import com.enterprise.support.entity.Department;
import com.enterprise.support.entity.Role;
import com.enterprise.support.entity.RoleName;
import com.enterprise.support.entity.User;
import com.enterprise.support.repository.DepartmentRepository;
import com.enterprise.support.repository.RoleRepository;
import com.enterprise.support.repository.UserRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = createRoleIfMissing(RoleName.ADMIN, "System administrator");
        Role supportAgentRole = createRoleIfMissing(RoleName.SUPPORT_AGENT, "Support team member");
        Role userRole = createRoleIfMissing(RoleName.USER, "Regular application user");

        Department itSupport = createDepartmentIfMissing("IT Support", "Handles IT support requests");
        Department software = createDepartmentIfMissing("Software", "Handles software-related requests");

        createUserIfMissing(
                "Admin User",
                "admin@example.com",
                "{noop}admin123",
                itSupport,
                adminRole
        );
        createUserIfMissing(
                "Support Agent",
                "agent@example.com",
                "{noop}agent123",
                itSupport,
                supportAgentRole
        );
        createUserIfMissing(
                "Regular User",
                "user@example.com",
                "{noop}user123",
                software,
                userRole
        );
    }

    private Role createRoleIfMissing(RoleName name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(name)
                        .description(description)
                        .build()));
    }

    private Department createDepartmentIfMissing(String name, String description) {
        return departmentRepository.findByName(name)
                .orElseGet(() -> departmentRepository.save(Department.builder()
                        .name(name)
                        .description(description)
                        .active(true)
                        .build()));
    }

    private void createUserIfMissing(
            String fullName,
            String email,
            String password,
            Department department,
            Role role
    ) {
        if (userRepository.existsByEmail(email)) {
            return;
        }

        userRepository.save(User.builder()
                .fullName(fullName)
                .email(email)
                .password(password)
                .department(department)
                .roles(Set.of(role))
                .active(true)
                .build());
    }
}
