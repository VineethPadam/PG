package com.example.pgmanagement.pg.security;

import com.example.pgmanagement.pg.entity.User;
import com.example.pgmanagement.pg.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom implementation of Spring Security's UserDetailsService.
 *
 * Spring Security calls loadUserByUsername() during the authentication flow.
 * This service fetches the User entity from the database and wraps it
 * in a CustomUserDetails object that Spring Security can work with.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // Constructor Injection (no @Autowired needed — single constructor)
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Loads user by username for authentication.
     * Called automatically by Spring Security's AuthenticationManager.
     *
     * @param username the username to look up
     * @return UserDetails wrapping the found User entity
     * @throws UsernameNotFoundException if no user exists with the given username
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with username: " + username
                ));

        return new CustomUserDetails(user);
    }
}
