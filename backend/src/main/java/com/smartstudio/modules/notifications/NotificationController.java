package com.smartstudio.modules.notifications;

import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.accounts.Account;
import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

enum NotificationChannel { EMAIL, IN_APP }
enum NotificationStatus { QUEUED, SENT, FAILED }

@Entity
@Table(name = "notifications")
class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationChannel channel;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationStatus status = NotificationStatus.SENT;

    public Long getNotificationId() { return notificationId; }
    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel channel) { this.channel = channel; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public LocalDateTime getReadAt() { return readAt; }
    public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }
    public NotificationStatus getStatus() { return status; }
    public void setStatus(NotificationStatus status) { this.status = status; }
}

interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByAccountAccountIdOrderBySentAtDesc(Long accountId);
}

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationService.NotificationDto>> list(@AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(notificationService.listForAccount(principal.getAccountId()));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationService.NotificationDto> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(notificationService.markRead(id, principal.getAccountId()));
    }
}
