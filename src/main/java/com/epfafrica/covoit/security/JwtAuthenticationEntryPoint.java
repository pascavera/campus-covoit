package com.epfafrica.covoit.security;

import com.epfafrica.covoit.dto.ErreurDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Point d'entree appele par Spring Security quand une requete non authentifiee
 * tente d'acceder a une ressource protegee. Garantit une reponse JSON 401
 * coherente avec le reste de l'API (au lieu d'une redirection login HTML par defaut).
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Override
    public void commence(@NonNull HttpServletRequest request,
                          @NonNull HttpServletResponse response,
                          @NonNull AuthenticationException authException) throws IOException, ServletException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErreurDTO erreur = new ErreurDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "Non authentifie",
                "Vous devez etre connecte (jeton JWT manquant ou invalide) pour acceder a cette ressource",
                request.getRequestURI()
        );
        response.getWriter().write(objectMapper.writeValueAsString(erreur));
    }
}
