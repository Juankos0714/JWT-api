package com.techcore.secureauth.service;

import com.techcore.secureauth.config.TokenManager;
import com.techcore.secureauth.model.AuthenticationRequest;
import com.techcore.secureauth.model.AccountCreationRequest;
import com.techcore.secureauth.model.PasswordResetRequest;
import com.techcore.secureauth.model.Account;
import com.techcore.secureauth.repository.AccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenManager tokenManager;

    public AccountService(AccountRepository accountRepository, PasswordEncoder passwordEncoder, TokenManager tokenManager) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenManager = tokenManager;
    }

    public Mono<String> register(AccountCreationRequest request) {
        return accountRepository.findByUsername(request.username())
                .flatMap(existing -> Mono.<String>error(new RuntimeException("Username already exists")))
                .switchIfEmpty(accountRepository.findByEmail(request.email())
                        .flatMap(existing -> Mono.<String>error(new RuntimeException("Email already exists")))
                        .switchIfEmpty(Mono.defer(() -> {
                            Account account = new Account(null, request.username(), passwordEncoder.encode(request.password()),
                                    request.email(), request.role(), null, null);
                            return accountRepository.save(account)
                                    .map(saved -> tokenManager.generateToken(saved.username(), saved.role()));
                        })));
    }

    public Mono<String> login(AuthenticationRequest request) {
        return accountRepository.findByUsername(request.username())
                .filter(account -> passwordEncoder.matches(request.password(), account.password()))
                .switchIfEmpty(Mono.error(new RuntimeException("Invalid credentials")))
                .map(account -> tokenManager.generateToken(account.username(), account.role()));
    }
    
    public Mono<String> requestPasswordReset(String email) {
        String token = UUID.randomUUID().toString();
        return accountRepository.findByEmail(email)
                .switchIfEmpty(Mono.error(new RuntimeException("Email not found")))
                .flatMap(account -> accountRepository.save(new Account(account.id(), account.username(), account.password(), account.email(),
                        account.role(), token, LocalDateTime.now().plusHours(1))))
                .map(account -> token);
    }

    public Mono<String> resetPassword(PasswordResetRequest request) {
        return accountRepository.findByResetToken(request.token())
                .filter(account -> account.resetTokenExpiry() != null && account.resetTokenExpiry().isAfter(LocalDateTime.now()))
                .switchIfEmpty(Mono.error(new RuntimeException("Invalid or expired token")))
                .flatMap(account -> accountRepository.save(new Account(account.id(), account.username(),
                        passwordEncoder.encode(request.newPassword()), account.email(), account.role(), null, null)))
                .map(account -> "Password reset successfully");
    }
}
