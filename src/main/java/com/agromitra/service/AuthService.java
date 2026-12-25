package com.agromitra.service;

import com.agromitra.dto.AuthUserDto;
import com.agromitra.dto.ChangePasswordRequest;
import com.agromitra.entity.AdminUser;
import com.agromitra.repository.AdminUserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AdminUserRepository adminUserRepository, PasswordEncoder passwordEncoder) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AdminUser admin = adminUserRepository.findByUsername(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid username or password."));

        return User.withUsername(admin.getUsername())
                .password(admin.getPasswordHash())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + admin.getRole().toUpperCase())))
                .build();
    }

    @Transactional(readOnly = true)
    public AuthUserDto getUserProfile(String username) {
        AdminUser admin = adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));
        return new AuthUserDto(admin.getId(), admin.getUsername(), admin.getFullName(), admin.getRole());
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        AdminUser admin = adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));

        if (!passwordEncoder.matches(request.currentPassword(), admin.getPasswordHash())) {
            throw new BadCredentialsException("Current password is incorrect.");
        }
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match.");
        }
        if (request.newPassword().equals(request.currentPassword())) {
            throw new IllegalArgumentException("New password must be different from the current password.");
        }
        if (request.newPassword().equalsIgnoreCase(admin.getUsername())) {
            throw new IllegalArgumentException("New password must not match the username.");
        }

        admin.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        adminUserRepository.save(admin);
    }
}
