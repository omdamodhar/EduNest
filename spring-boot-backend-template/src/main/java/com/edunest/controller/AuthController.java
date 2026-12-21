package com.edunest.controller;

import com.edunest.dto.AccountResponse;
import com.edunest.dto.LoginRequest;
import com.edunest.service.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
class AuthController {
    private final AuthService auth;
    private final HttpSessionSecurityContextRepository sessions;
    private final SecurityContextLogoutHandler logout = new SecurityContextLogoutHandler();

    AuthController(AuthService auth, HttpSessionSecurityContextRepository sessions) {
        this.auth = auth;
        this.sessions = sessions;
        logout.setSecurityContextRepository(sessions);
    }

    @GetMapping("/csrf")
    CsrfResponse csrf(CsrfToken token) {
        return new CsrfResponse(token.getHeaderName(), token.getToken());
    }

    @PostMapping("/login")
    @SecurityRequirement(name = "csrf")
    AccountResponse login(@Valid @RequestBody LoginRequest credentials,
                          HttpServletRequest request, HttpServletResponse response) {
        var account = auth.login(credentials);
        var oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(account.email(), null,
            AuthorityUtils.createAuthorityList("ROLE_" + account.role().name())));
        SecurityContextHolder.setContext(context);
        sessions.saveContext(context, request, response);
        return account;
    }

    @GetMapping("/me")
    AccountResponse current(Principal principal) {
        return auth.current(principal.getName());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "csrf")
    void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        logout.logout(request, response, authentication);
    }

    record CsrfResponse(String headerName, String token) {}
}
