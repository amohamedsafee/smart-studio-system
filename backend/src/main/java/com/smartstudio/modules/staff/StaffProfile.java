package com.smartstudio.modules.staff;

import com.smartstudio.modules.accounts.Account;
import jakarta.persistence.*;

@Entity
@Table(name = "staff_profiles")
public class StaffProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "staff_id")
    private Long staffId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private Account account;

    @Column(name = "job_title", nullable = false, length = 100)
    private String jobTitle;

    @Column(name = "skill_area", length = 150)
    private String skillArea;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 20)
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.AVAILABLE;

    public Long getStaffId() { return staffId; }
    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public String getSkillArea() { return skillArea; }
    public void setSkillArea(String skillArea) { this.skillArea = skillArea; }
    public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; }
}
