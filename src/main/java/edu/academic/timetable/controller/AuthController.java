package edu.academic.timetable.controller;

import edu.academic.timetable.dto.AuthResult;
import edu.academic.timetable.dto.GoogleRequest;
import edu.academic.timetable.dto.LoginRequest;
import edu.academic.timetable.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/demo")
    public AuthResult demoLogin(@Valid @RequestBody LoginRequest request) { return authService.demo(request); }

    @PostMapping("/google")
    public AuthResult googleLogin(@Valid @RequestBody GoogleRequest request) { return authService.google(request.credential()); }

    @GetMapping("/me")
    public AuthResult currentUser(@RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        return authService.current(authorizationHeader);
    }
}
