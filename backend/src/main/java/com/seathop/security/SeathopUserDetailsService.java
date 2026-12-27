package com.seathop.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.seathop.mapper.UserMapper;
import com.seathop.model.User;

@Service
public class SeathopUserDetailsService implements UserDetailsService {
    private final UserMapper userMapper;

    public SeathopUserDetailsService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * Find user by email
     * 
     * @apiNote userDetails.getUsername() will return user's Email, not Username
     * @return a UserDetails object, which contains (username, hashed_password,
     *         roles)
     */
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userMapper.getUserByEmail(email);
        if (user == null)
            throw new UsernameNotFoundException("User not found: " + email);
        return org.springframework.security.core.userdetails.User
                .withUsername(email)
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}
