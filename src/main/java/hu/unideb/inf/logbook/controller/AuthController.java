package hu.unideb.inf.logbook.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Tells the frontend who is logged in. The login form calls this to check a username/password pair
@RestController
@RequestMapping("/api")
public class AuthController {

    public record CurrentUser(String username, String role) {
    }

    @GetMapping("/me")
    public CurrentUser me(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse(null);
        return new CurrentUser(authentication.getName(), role);
    }
}
