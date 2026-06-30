package com.epfafrica.covoit.security;

import com.epfafrica.covoit.dto.ErreurDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Gere les cas ou l'utilisateur est authentifie mais n'a pas le droit d'effectuer l'action
 * (role insuffisant ou regle d'ownership violee), renvoie un 403 JSON homogene.
 */
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Override
    public void handle(@NonNull HttpServletRequest request,
                        @NonNull HttpServletResponse response,
                        @NonNull AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErreurDTO erreur = new ErreurDTO(
                HttpStatus.FORBIDDEN.value(),
                "Acces refuse",
                "Vous etes connecte mais vous n'avez pas les droits necessaires pour cette action",
                request.getRequestURI()
        );
        response.getWriter().write(objectMapper.writeValueAsString(erreur));
    }
}
