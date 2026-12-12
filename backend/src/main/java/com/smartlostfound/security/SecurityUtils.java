package com.smartlostfound.security;

import com.smartlostfound.entity.Role;
import com.smartlostfound.entity.User;
import com.smartlostfound.exception.ResourceNotFoundException;
import com.smartlostfound.repository.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityUtils {

    private final UserRepository userRepository;

    public SecurityUtils(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<CustomUserDetails> getCurrentUserDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        if (auth.getPrincipal() instanceof CustomUserDetails details) {
            return Optional.of(details);
        }
        return Optional.empty();
    }

    public User getCurrentUser() {
        CustomUserDetails details = getCurrentUserDetails()
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
        return userRepository.findById(details.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public Optional<User> getCurrentUserOptional() {
        return getCurrentUserDetails().flatMap(d -> userRepository.findById(d.getId()));
    }

    public boolean isAdminOrModerator(User user) {
        if (user == null) {
            return false;
        }
        return user.getRole() == Role.ADMIN || user.getRole() == Role.MODERATOR;
    }
}
