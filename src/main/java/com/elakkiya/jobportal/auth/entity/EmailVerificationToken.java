package com.elakkiya.jobportal.auth.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name="email")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmailVerificationToken {
    @Id
    @Column(nullable=false,unique=true)
    private String email;

    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String token;

    @Column(nullable = false)
    private Instant expiresAt;
}
