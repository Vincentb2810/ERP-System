package com.nebenprojekt.backend.security;

import com.nebenprojekt.backend.benutzer.AppUser;
import com.nebenprojekt.backend.benutzer.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Login und Logout übernimmt Spring Security selbst (siehe SecurityConfig):
 * POST /api/auth/login und POST /api/auth/logout.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository userRepository;

    public AuthController(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public CurrentUserResponse me(Authentication authentication) {
        AppUser user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        return new CurrentUserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().getName(),
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(a -> !a.startsWith("ROLE_"))
                        .sorted()
                        .toList());
    }

    /**
     * Liefert das CSRF-Token und setzt dabei das Cookie XSRF-TOKEN. Das Frontend
     * ruft das vor dem ersten POST auf und schickt das Token als Header
     * X-XSRF-TOKEN mit.
     */
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("headerName", token.getHeaderName(), "token", token.getToken());
    }
}
