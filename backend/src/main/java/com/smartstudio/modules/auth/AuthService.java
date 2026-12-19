package com.smartstudio.modules.auth;

import com.smartstudio.core.exception.ConflictException;
import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.core.security.JwtService;
import com.smartstudio.modules.accounts.Account;
import com.smartstudio.modules.accounts.AccountRepository;
import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.auth.dto.AuthResponse;
import com.smartstudio.modules.auth.dto.LoginRequest;
import com.smartstudio.modules.auth.dto.RegisterRequest;
import com.smartstudio.modules.clients.Client;
import com.smartstudio.modules.clients.ClientRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            AccountRepository accountRepository,
            ClientRepository clientRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (accountRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("An account with this email already exists");
        }
        Account account = new Account();
        account.setFullName(request.fullName().trim());
        account.setEmail(request.email().trim().toLowerCase());
        account.setPhone(request.phone());
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        account.setRole(Role.CLIENT);
        account.setActive(true);
        Account saved = accountRepository.save(account);

        Client client = new Client();
        client.setAccount(saved);
        client.setPreferredContact("EMAIL");
        clientRepository.save(client);

        AccountPrincipal principal = new AccountPrincipal(saved);
        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, saved.getAccountId(), saved.getFullName(), saved.getEmail(), saved.getRole());
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));
        AccountPrincipal principal = (AccountPrincipal) auth.getPrincipal();
        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, principal.getAccountId(), principal.getFullName(), principal.getUsername(), principal.getRole());
    }
}
