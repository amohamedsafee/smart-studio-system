package com.smartstudio.modules.notifications;

import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.modules.accounts.Account;
import com.smartstudio.modules.accounts.AccountRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository repository;
    private final AccountRepository accountRepository;

    public NotificationService(NotificationRepository repository, AccountRepository accountRepository) {
        this.repository = repository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public void notifyInApp(Long accountId, String message) {
        Account acc = accountRepository.findById(accountId).orElse(null);
        if (acc == null) return;
        Notification n = new Notification();
        n.setAccount(acc);
        n.setChannel(NotificationChannel.IN_APP);
        n.setMessage(message);
        n.setSentAt(LocalDateTime.now());
        n.setStatus(NotificationStatus.SENT);
        repository.save(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> listForAccount(Long accountId) {
        return repository.findByAccountAccountIdOrderBySentAtDesc(accountId)
                .stream().map(NotificationDto::from).toList();
    }

    @Transactional
    public NotificationDto markRead(Long id, Long accountId) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!n.getAccount().getAccountId().equals(accountId)) {
            throw new AccessDeniedException("Cannot modify another user's notification");
        }
        n.setReadAt(LocalDateTime.now());
        return NotificationDto.from(repository.save(n));
    }

    public record NotificationDto(Long notificationId, NotificationChannel channel, String message, LocalDateTime sentAt, LocalDateTime readAt, NotificationStatus status) {
        static NotificationDto from(Notification n) {
            return new NotificationDto(n.getNotificationId(), n.getChannel(), n.getMessage(), n.getSentAt(), n.getReadAt(), n.getStatus());
        }
    }
}
