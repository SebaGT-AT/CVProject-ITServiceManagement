package com.sebag.itsm.infrastructure.config;

import com.sebag.itsm.domain.auth.Role;
import com.sebag.itsm.domain.auth.RoleName;
import com.sebag.itsm.domain.auth.UserAccount;
import com.sebag.itsm.domain.ticket.Category;
import com.sebag.itsm.domain.ticket.PriorityPolicy;
import com.sebag.itsm.domain.ticket.TicketPriority;
import com.sebag.itsm.infrastructure.persistence.CategoryRepository;
import com.sebag.itsm.infrastructure.persistence.PriorityPolicyRepository;
import com.sebag.itsm.infrastructure.persistence.RoleRepository;
import com.sebag.itsm.infrastructure.persistence.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BootstrapDataConfig {

    @Bean
    public CommandLineRunner bootstrapUsers(
            RoleRepository roleRepository,
            UserAccountRepository userAccountRepository,
            CategoryRepository categoryRepository,
            PriorityPolicyRepository priorityPolicyRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                    .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_ADMIN)));
            Role agentRole = roleRepository.findByName(RoleName.ROLE_AGENT)
                    .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_AGENT)));
            Role clientRole = roleRepository.findByName(RoleName.ROLE_CLIENT)
                    .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_CLIENT)));

            createUserIfMissing(userAccountRepository, passwordEncoder, adminRole,
                    "Admin ITSM", "admin@itsm.local", "admin", "Admin123!");
            createUserIfMissing(userAccountRepository, passwordEncoder, agentRole,
                    "Agent ITSM", "agent@itsm.local", "agent", "Agent123!");
            createUserIfMissing(userAccountRepository, passwordEncoder, clientRole,
                    "Client ITSM", "client@itsm.local", "client", "Client123!");

            createCategoryIfMissing(categoryRepository, "Hardware", "Physical equipment incidents and requests");
            createCategoryIfMissing(categoryRepository, "Software", "Application failures and installation requests");
            createCategoryIfMissing(categoryRepository, "Networks", "Connectivity and network infrastructure issues");
            createCategoryIfMissing(categoryRepository, "Servers", "Server and operating environment incidents");
            createCategoryIfMissing(categoryRepository, "Database", "Database access, performance or integrity issues");
            createCategoryIfMissing(categoryRepository, "Security", "Security events and hardening requests");
            createCategoryIfMissing(categoryRepository, "Access", "Credentials, permissions and onboarding access");
            createCategoryIfMissing(categoryRepository, "Other", "General support requests");

            createPriorityPolicyIfMissing(priorityPolicyRepository, TicketPriority.LOW, 24L, 72L);
            createPriorityPolicyIfMissing(priorityPolicyRepository, TicketPriority.MEDIUM, 8L, 24L);
            createPriorityPolicyIfMissing(priorityPolicyRepository, TicketPriority.HIGH, 2L, 8L);
            createPriorityPolicyIfMissing(priorityPolicyRepository, TicketPriority.CRITICAL, 1L, 4L);
        };
    }

    private void createUserIfMissing(
            UserAccountRepository repository,
            PasswordEncoder passwordEncoder,
            Role role,
            String fullName,
            String email,
            String username,
            String password
    ) {
        if (repository.findByUsername(username).isPresent()) {
            return;
        }

        UserAccount user = new UserAccount(fullName, email, username, passwordEncoder.encode(password), true);
        user.assignRole(role);
        repository.save(user);
    }

    private void createCategoryIfMissing(CategoryRepository repository, String name, String description) {
        if (repository.findByNameIgnoreCase(name).isPresent()) {
            return;
        }

        repository.save(new Category(name, description, true));
    }

    private void createPriorityPolicyIfMissing(
            PriorityPolicyRepository repository,
            TicketPriority code,
            long responseTargetHours,
            long resolutionTargetHours
    ) {
        if (repository.findByCode(code).isPresent()) {
            return;
        }

        repository.save(new PriorityPolicy(code, responseTargetHours, resolutionTargetHours, true));
    }
}
