package com.seathop.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.seathop.mapper.UserMapper;
import com.seathop.model.Role;
import com.seathop.model.User;

@ExtendWith(MockitoExtension.class)
public class SeathopUserDetailsServiceTests {
    @Mock
    UserMapper userMapper;
    @InjectMocks
    SeathopUserDetailsService seathopUserDetailsService;

    private User createUser() {
        User user = new User();
        user.setEmail("default@example.com");
        user.setId(1L);
        user.setNoShowCount(0);
        user.setPasswordHash("hashPassword");
        user.setRole(Role.PASSENGER);
        user.setTokenVersion(0);
        user.setUsername("defaultUsername");
        return user;
    }

    @Test
    void loadUserByUsername_emailExist_returnUserDetails() throws UsernameNotFoundException {
        User user = createUser();

        when(userMapper.getUserByEmail(user.getEmail())).thenReturn(user);

        UserDetails userDetails = seathopUserDetailsService.loadUserByUsername("default@example.com");
        List<String> auth = userDetails.getAuthorities().stream().map(a -> a.getAuthority()).toList();

        assertEquals("default@example.com", userDetails.getUsername());
        assertEquals("hashPassword", userDetails.getPassword());
        assertEquals(List.of("ROLE_PASSENGER"), auth);
    }

    @Test
    void loadUserByUsername_emailNotExist_throwUsernameNotFoundException() throws UsernameNotFoundException {
        when(userMapper.getUserByEmail("fake@example.com")).thenReturn(null);

        var ex = assertThrows(UsernameNotFoundException.class,
                () -> seathopUserDetailsService.loadUserByUsername("fake@example.com"));

        assertEquals("User not found: fake@example.com", ex.getMessage());
    }
}