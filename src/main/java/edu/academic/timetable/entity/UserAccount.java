package edu.academic.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users", uniqueConstraints =
        @UniqueConstraint(name = "uq_app_users_email", columnNames = "email"))
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Column(nullable = false, length = 254)
    private String email;

    protected UserAccount() {}

    public UserAccount(String name, String passwordHash, UserRole role, String email) {
        this.name = name;
        this.passwordHash = passwordHash;
        this.role = role;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPasswordHash() { return passwordHash; }
    public UserRole getRole() { return role; }
    public String getEmail() { return email; }
}
