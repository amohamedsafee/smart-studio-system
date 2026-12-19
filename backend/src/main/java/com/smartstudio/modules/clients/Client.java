package com.smartstudio.modules.clients;

import com.smartstudio.modules.accounts.Account;
import jakarta.persistence.*;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "client_id")
    private Long clientId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private Account account;

    @Column(length = 255)
    private String address;

    @Column(name = "preferred_contact", length = 50)
    private String preferredContact;

    @Column(columnDefinition = "TEXT")
    private String notes;

    public Long getClientId() { return clientId; }
    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPreferredContact() { return preferredContact; }
    public void setPreferredContact(String preferredContact) { this.preferredContact = preferredContact; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
