package com.k3sshop.auth.controller;

import com.k3sshop.auth.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JdbcTemplate jdbcTemplate;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(JdbcTemplate jdbcTemplate, JwtService jwtService) {
        this.jdbcTemplate = jdbcTemplate;
        this.jwtService = jwtService;
    }

    public record LoginRequest(String username, String password) {}

    private record UserRow(Long id, String username, String password, String nickname) {}

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        if (request == null || !StringUtils.hasText(request.username()) || !StringUtils.hasText(request.password())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("code", 400, "message", "用户名和密码不能为空"));
        }

        List<UserRow> users = jdbcTemplate.query(
                "SELECT id, username, password, nickname FROM sys_user WHERE username = ? LIMIT 1",
                (rs, rowNum) -> new UserRow(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("nickname")
                ),
                request.username().trim()
        );

        if (users.isEmpty() || !passwordEncoder.matches(request.password(), users.get(0).password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("code", 401, "message", "用户名或密码错误"));
        }

        UserRow user = users.get(0);
        String token = jwtService.generateToken(user.id(), user.username(), user.nickname());

        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "登录成功",
                "token", token,
                "username", user.username(),
                "nickname", user.nickname(),
                "expiresIn", jwtService.getExpireSeconds()
        ));
    }
}
