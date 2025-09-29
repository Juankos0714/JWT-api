package com.techcore.secureauth.repository;

import com.techcore.secureauth.model.Account;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface AccountRepository extends R2dbcRepository<Account, Long> {
    Mono<Account> findByUsername(String username);
    Mono<Account> findByEmail(String email);
    Mono<Account> findByResetToken(String resetToken);
}
