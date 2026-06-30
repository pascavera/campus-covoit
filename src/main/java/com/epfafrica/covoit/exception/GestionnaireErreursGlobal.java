package com.epfafrica.covoit.exception;

import com.epfafrica.covoit.dto.ErreurDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Gestionnaire global des erreurs : garantit un format JSON homogene
 * pour toutes les erreurs de l'API, avec le bon code HTTP (400/401/403/404/409).
 */
@RestControllerAdvice
public class GestionnaireErreursGlobal {

    // 404 - ressource inexistante
    @ExceptionHandler(RessourceNonTrouveeException.class)
    public ResponseEntity<ErreurDTO> gererRessourceNonTrouvee(RessourceNonTrouveeException ex, HttpServletRequest req) {
        return construireReponse(HttpStatus.NOT_FOUND, "Ressource non trouvee", ex.getMessage(), req);
    }

    // 409 - conflit metier (trajet complet, double reservation, etc.)
    @ExceptionHandler(ConflitMetierException.class)
    public ResponseEntity<ErreurDTO> gererConflitMetier(ConflitMetierException ex, HttpServletRequest req) {
        return construireReponse(HttpStatus.CONFLICT, "Conflit metier", ex.getMessage(), req);
    }

    // 403 - connecte mais sans le droit (ownership)
    @ExceptionHandler(AccesRefuseException.class)
    public ResponseEntity<ErreurDTO> gererAccesRefuse(AccesRefuseException ex, HttpServletRequest req) {
        return construireReponse(HttpStatus.FORBIDDEN, "Acces refuse", ex.getMessage(), req);
    }

    // 403 - leve par Spring Security (@PreAuthorize, etc.)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurDTO> gererAccessDenied(AccessDeniedException ex, HttpServletRequest req) {
        return construireReponse(HttpStatus.FORBIDDEN, "Acces refuse", "Vous n'avez pas les droits pour cette action", req);
    }

    // 401 - identifiants invalides au login
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErreurDTO> gererBadCredentials(BadCredentialsException ex, HttpServletRequest req) {
        return construireReponse(HttpStatus.UNAUTHORIZED, "Non authentifie", "Identifiants invalides", req);
    }

    // 400 - requete metier mal formee (ex: compte deja existant)
    @ExceptionHandler(RequeteInvalideException.class)
    public ResponseEntity<ErreurDTO> gererRequeteInvalide(RequeteInvalideException ex, HttpServletRequest req) {
        return construireReponse(HttpStatus.BAD_REQUEST, "Requete invalide", ex.getMessage(), req);
    }

    // 400 - erreurs de validation Bean Validation (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> gererValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + " : " + err.getDefaultMessage())
                .toList();
        ErreurDTO erreur = new ErreurDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Erreur de validation",
                "Un ou plusieurs champs sont invalides",
                req.getRequestURI(),
                details
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erreur);
    }

    // 500 - filet de securite pour tout le reste
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurDTO> gererExceptionGenerique(Exception ex, HttpServletRequest req) {
        return construireReponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne", ex.getMessage(), req);
    }

    private ResponseEntity<ErreurDTO> construireReponse(HttpStatus statut, String erreur, String message, HttpServletRequest req) {
        ErreurDTO body = new ErreurDTO(statut.value(), erreur, message, req.getRequestURI());
        return ResponseEntity.status(statut).body(body);
    }
}
