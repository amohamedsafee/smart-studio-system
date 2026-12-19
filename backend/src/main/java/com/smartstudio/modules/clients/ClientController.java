package com.smartstudio.modules.clients;

import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.clients.dto.ClientProfileResponse;
import com.smartstudio.modules.clients.dto.UpdateClientProfileRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ClientProfileResponse> getMyProfile(@AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(clientService.getByAccountId(principal.getAccountId()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ClientProfileResponse> updateMyProfile(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody UpdateClientProfileRequest request) {
        return ResponseEntity.ok(clientService.updateByAccountId(principal.getAccountId(), request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR','ACCOUNTANT')")
    public ResponseEntity<List<ClientProfileResponse>> search(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(clientService.search(q));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR','ACCOUNTANT')")
    public ResponseEntity<ClientProfileResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<ClientProfileResponse> updateById(
            @PathVariable Long id,
            @Valid @RequestBody UpdateClientProfileRequest request) {
        return ResponseEntity.ok(clientService.updateById(id, request));
    }
}
