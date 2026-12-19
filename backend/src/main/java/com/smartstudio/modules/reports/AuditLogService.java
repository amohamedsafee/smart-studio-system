package com.smartstudio.modules.reports;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartstudio.modules.accounts.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final AccountRepository accountRepository;
    private final ObjectMapper objectMapper;

    public AuditLogService(
            AuditLogRepository auditLogRepository,
            AccountRepository accountRepository,
            ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.accountRepository = accountRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void record(Long accountId, String entityName, Long entityId, String action, String oldValue, String newValue) {
        AuditLog log = new AuditLog();
        if (accountId != null) {
            accountRepository.findById(accountId).ifPresent(log::setAccount);
        }
        log.setEntityName(entityName);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setOldValue(toJson(oldValue));
        log.setNewValue(toJson(newValue));
        auditLogRepository.save(log);
    }

    private String toJson(String value) {
        if (value == null) return null;
        try {
            return objectMapper.writeValueAsString(Map.of("value", value));
        } catch (JsonProcessingException e) {
            return "{\"value\":\"\"}";
        }
    }
}
