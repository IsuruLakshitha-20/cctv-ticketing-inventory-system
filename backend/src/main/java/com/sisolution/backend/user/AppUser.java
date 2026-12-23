package com.sisolution.backend.user;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
public class AppUser {
    @Id private UUID id;
    @Column(nullable = false, unique = true, length = 80) private String username;
    @Column(nullable = false, unique = true, length = 254) private String email;
    @Column(name = "username_normalized", nullable = false, length = 80, unique = true)
    private String usernameNormalized;
    @Column(name = "email_normalized", nullable = false, length = 254, unique = true)
    private String emailNormalized;
    @Column(name = "password_hash", nullable = false, length = 100) private String passwordHash;
    @Column(name = "full_name", nullable = false, length = 160) private String fullName;
    @Column(nullable = false) private boolean enabled = true;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    protected AppUser() {}
    public AppUser(String username, String email, String passwordHash, String fullName) {
        this.id = UUID.randomUUID(); this.username = UserIdentifierNormalizer.normalize(username);
        this.email = UserIdentifierNormalizer.normalize(email); this.passwordHash = passwordHash;
        this.fullName = fullName; this.enabled = true;
    }
    public void addRole(Role role) { roles.add(role); }
    @PrePersist void beforeInsert() { if (id == null) id = UUID.randomUUID(); normalizeIdentifiers(); createdAt = Instant.now(); updatedAt = createdAt; }
    @PreUpdate void beforeUpdate() { normalizeIdentifiers(); updatedAt = Instant.now(); }
    private void normalizeIdentifiers() {
        username = UserIdentifierNormalizer.normalize(username);
        email = UserIdentifierNormalizer.normalize(email);
        usernameNormalized = UserIdentifierNormalizer.normalize(username);
        emailNormalized = UserIdentifierNormalizer.normalize(email);
    }
    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public boolean isEnabled() { return enabled; }
    public Set<Role> getRoles() { return roles; }
}
