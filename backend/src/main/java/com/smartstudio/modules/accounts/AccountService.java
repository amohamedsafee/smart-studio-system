package com.smartstudio.modules.accounts;

import com.smartstudio.core.exception.BadRequestException;
import com.smartstudio.core.exception.ConflictException;
import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.modules.accounts.dto.AccountResponse;
import com.smartstudio.modules.accounts.dto.CreateStaffAccountRequest;
import com.smartstudio.modules.accounts.dto.UpdateAccountRoleRequest;
import com.smartstudio.modules.staff.AvailabilityStatus;
import com.smartstudio.modules.staff.StaffProfile;
import com.smartstudio.modules.staff.StaffProfileRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(
            AccountRepository accountRepository,
            StaffProfileRepository staffProfileRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AccountResponse getById(Long accountId) {
        return accountRepository.findById(accountId)
                .map(AccountResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }

    public List<AccountResponse> listAll() {
        return accountRepository.findAll().stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Transactional
    public AccountResponse createStaffAccount(CreateStaffAccountRequest req) {
        if (req.role() == Role.CLIENT) {
            throw new BadRequestException("Use /api/auth/register to create CLIENT accounts");
        }
        if (accountRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ConflictException("An account with this email already exists");
        }
        Account account = new Account();
        account.setFullName(req.fullName().trim());
        account.setEmail(req.email().trim().toLowerCase());
        account.setPhone(req.phone());
        account.setPasswordHash(passwordEncoder.encode(req.password()));
        account.setRole(req.role());
        account.setActive(true);
        Account saved = accountRepository.save(account);

        StaffProfile profile = new StaffProfile();
        profile.setAccount(saved);
        profile.setJobTitle(req.jobTitle() != null && !req.jobTitle().isBlank()
                ? req.jobTitle().trim()
                : req.role().name());
        profile.setSkillArea(req.skillArea());
        profile.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        staffProfileRepository.save(profile);

        return AccountResponse.from(saved);
    }

    @Transactional
    public AccountResponse updateRoleAndStatus(Long accountId, UpdateAccountRoleRequest req) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        account.setRole(req.role());
        account.setActive(req.active());
        return AccountResponse.from(accountRepository.save(account));
    }
}
