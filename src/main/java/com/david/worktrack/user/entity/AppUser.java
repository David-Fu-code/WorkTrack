package com.david.worktrack.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser implements UserDetails {

    @Id
    @SequenceGenerator(name = "user_sequence", sequenceName = "user_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_sequence")
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name = "app_user_role", nullable = false)
    private AppUserRole appUserRole; // using enum

    @Builder.Default
    private boolean verified = false;

    @Builder.Default
    private boolean locked = false;

    @Builder.Default
    private boolean enabled = false;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + appUserRole.name());
    return Collections.singletonList(authority);
    }

    @Override
    public String getUsername() {
    return this.email;
    }

    @Override
    public String getPassword() {
    return this.password;
    }

    @Override
    public boolean isAccountNonLocked() {
    return !locked;
    }

    @Override
    public boolean isEnabled() {
    return enabled;
    }

}
