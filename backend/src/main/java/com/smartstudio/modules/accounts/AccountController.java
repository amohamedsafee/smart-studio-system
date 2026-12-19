package com.smartstudio.modules.accounts;

import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.accounts.dto.AccountResponse;
import com.smartstudio.modules.accounts.dto.CreateStaffAccountRequest;
import com.smartstudio.modules.accounts.dto.UpdateAccountRoleRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/me")
    public ResponseEntity<AccountResponse> me(@AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(accountService.getById(principal.getAccountId()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AccountResponse>> listAll() {
        return ResponseEntity.ok(accountService.listAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AccountResponse> createStaff(@Valid @RequestBody CreateStaffAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createStaffAccount(request));
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AccountResponse> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAccountRoleRequest request) {
        return ResponseEntity.ok(accountService.updateRoleAndStatus(id, request));
    }
}
