package com.test.serverapp.seeder;

import com.test.serverapp.model.Privilege;
import com.test.serverapp.model.Role;
import com.test.serverapp.model.User;
import com.test.serverapp.repository.PrivilegeRepository;
import com.test.serverapp.repository.RoleRepository;
import com.test.serverapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Seeds the privilege catalogue, the two roles and one admin account. Every
 * step checks the database first, so a restart never duplicates anything.
 */
@Component
@RequiredArgsConstructor
public class AuthSeeder implements ApplicationRunner {

    private static final List<String> READ_PRIVILEGES = List.of(
            "GET:PROVINCE", "GET:PROVINCES",
            "GET:BRANCH", "GET:BRANCHES",
            "GET:STORE", "GET:STORES",
            "GET:WHITELIST_STORE", "GET:WHITELIST_STORES");

    private static final List<String> WRITE_PRIVILEGES = List.of(
            "CREATE:PROVINCE", "UPDATE:PROVINCE", "DELETE:PROVINCE",
            "CREATE:BRANCH", "UPDATE:BRANCH", "DELETE:BRANCH",
            "CREATE:STORE", "UPDATE:STORE", "DELETE:STORE",
            "CREATE:WHITELIST_STORE", "UPDATE:WHITELIST_STORE", "DELETE:WHITELIST_STORE");

    private final PrivilegeRepository privilegeRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@mail.com}")
    private String adminEmail;

    @Value("${app.admin.password:Admin123}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Set<Privilege> read = seedPrivileges(READ_PRIVILEGES);
        Set<Privilege> all = new HashSet<>(read);
        all.addAll(seedPrivileges(WRITE_PRIVILEGES));

        seedRole("ADMIN", all);
        seedRole("EMPLOYEE", read);
        seedAdminUser();
    }

    private Set<Privilege> seedPrivileges(List<String> names) {
        Set<Privilege> privileges = new HashSet<>();
        for (String name : names) {
            privileges.add(privilegeRepository.findByName(name).orElseGet(() -> {
                Privilege privilege = new Privilege();
                privilege.setName(name);
                return privilegeRepository.save(privilege);
            }));
        }
        return privileges;
    }

    private void seedRole(String name, Set<Privilege> privileges) {
        Role role = roleRepository.findByName(name).orElseGet(Role::new);
        role.setName(name);
        role.setPrivileges(privileges);
        roleRepository.save(role);
    }

    private void seedAdminUser() {
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }

        User admin = new User();
        admin.setName("Administrator");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRoles(Set.of(roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Role missing: ADMIN"))));
        userRepository.save(admin);
    }
}
