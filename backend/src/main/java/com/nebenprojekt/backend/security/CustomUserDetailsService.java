package com.nebenprojekt.backend.security;

import com.nebenprojekt.backend.benutzer.AppUser;
import com.nebenprojekt.backend.benutzer.AppUserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Lädt Benutzer für den Login. Als Berechtigungen bekommt der Benutzer seine
 * Rolle (z. B. ROLE_ADMIN) und alle Rechte der Rolle aus role_permission
 * (z. B. CUSTOMER_READ), die in den Controllern per @PreAuthorize geprüft werden.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    public CustomUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Unbekannter Benutzer"));

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()));
        user.getRole().getPermissions()
                .forEach(p -> authorities.add(new SimpleGrantedAuthority(p.getName())));

        return new User(user.getEmail(), user.getPassword(), authorities);
    }
}
