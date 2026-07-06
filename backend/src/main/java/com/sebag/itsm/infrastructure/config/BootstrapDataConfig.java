package com.sebag.itsm.infrastructure.config;

import com.sebag.itsm.domain.auth.Role;
import com.sebag.itsm.domain.auth.RoleName;
import com.sebag.itsm.domain.auth.UserAccount;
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
}
