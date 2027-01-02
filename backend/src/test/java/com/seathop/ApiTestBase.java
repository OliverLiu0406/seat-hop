package com.seathop;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.seathop.dto.IssuedToken;
import com.seathop.mapper.*;
import com.seathop.model.*;
import com.seathop.security.JwtService;

import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class ApiTestBase {
    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected JsonMapper jsonMapper;
    @Autowired
    protected JwtService jwtService;
    @Autowired
    protected PasswordEncoder passwordEncoder;
    @Autowired
    protected UserMapper userMapper;
    @Autowired
    protected StopMapper stopMapper;
    @Autowired
    protected RouteMapper routeMapper;
    @Autowired
    protected RouteStopMapper routeStopMapper;
    @Autowired
    protected TimetableEntryMapper timetableEntryMapper;
    @Autowired
    protected TripMapper tripMapper;
    @Autowired
    protected TripSegmentMapper tripSegmentMapper;

    protected String getTokenFor(Long id, Role role) {
        User user = new User();
        user.setEmail("temp@" + role.toString().toLowerCase() + ".com");
        user.setId(id);
        user.setNoShowCount(0);
        user.setPasswordHash(passwordEncoder.encode("rawPassword"));
        user.setRole(role);
        user.setTokenVersion(0);
        user.setUsername("temp");
        userMapper.insert(user);
        IssuedToken issuedToken = jwtService.generateToken(user.getId(), user.getRole().toString(),
                user.getTokenVersion());
        return issuedToken.token();
    }
}
