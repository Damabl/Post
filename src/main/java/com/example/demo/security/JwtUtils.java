package com.example.demo.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class JwtUtils {

    /**
     * Извлекает subject (user ID) из JWT токена
     */
    public String getUserIdFromToken(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getSubject();
        }
        return null;
    }

    /**
     * Извлекает email пользователя из JWT токена
     */
    public String getEmailFromToken(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getClaimAsString("email");
        }
        return null;
    }

    /**
     * Извлекает имя пользователя из JWT токена
     */
    public String getUsernameFromToken(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getClaimAsString("preferred_username");
        }
        return null;
    }

    /**
     * Извлекает роли пользователя из JWT токена
     */
    @SuppressWarnings("unchecked")
    public List<String> getRolesFromToken(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess != null) {
                return (List<String>) realmAccess.get("roles");
            }
        }
        return List.of();
    }

    /**
     * Извлекает имя пользователя (first name + last name) из JWT токена
     */
    public String getFullNameFromToken(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            String firstName = jwt.getClaimAsString("given_name");
            String lastName = jwt.getClaimAsString("family_name");
            
            if (firstName != null && lastName != null) {
                return firstName + " " + lastName;
            } else if (firstName != null) {
                return firstName;
            } else if (lastName != null) {
                return lastName;
            }
        }
        return null;
    }

    /**
     * Проверяет, есть ли у пользователя определенная роль
     */
    public boolean hasRole(Authentication authentication, String role) {
        List<String> roles = getRolesFromToken(authentication);
        return roles.contains(role);
    }

    /**
     * Проверяет, является ли пользователь администратором
     */
    public boolean isAdmin(Authentication authentication) {
        return hasRole(authentication, "admin");
    }

    /**
     * Проверяет, является ли пользователь обычным пользователем
     */
    public boolean isUser(Authentication authentication) {
        return hasRole(authentication, "user");
    }
}





