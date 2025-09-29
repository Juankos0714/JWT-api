package com.techcore.secureauth.controller;

import com.techcore.secureauth.model.*;
import com.techcore.secureauth.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController @RequestMapping("/api/security")
public class SecurityController {

    private final AccountService accountService;

    public SecurityController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<String> register( @Valid @RequestBody AccountCreationRequest request) {
        return accountService.register(request);
    }

    @PostMapping("/login")
    public Mono<String> login( @Valid @RequestBody AuthenticationRequest request) {
        return accountService.login(request);
    }

    @PostMapping("/reset-password-request")
    public Mono<String> requestPasswordReset( @RequestParam String email) {
        return accountService.requestPasswordReset(email);
    }

    @PostMapping("/reset-password")
    public Mono<String> resetPassword( @Valid @RequestBody PasswordResetRequest request) {
        return accountService.resetPassword(request);
    }

    @GetMapping("/management/test")
    public Mono<String> adminTest() {
        return Mono.just("Management access granted");
    }
    
    @GetMapping("/protected/test")
    public Mono<String> userTest() {
        return Mono.just("Protected resource access granted");
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Mono<String> handleInvalidCredentials(RuntimeException ex) {
        return Mono.just("Invalid credentials provided");
    }
}
