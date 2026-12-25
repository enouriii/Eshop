package com.eshop.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GestionnaireErreurs {

    private static final Logger log = LoggerFactory.getLogger(GestionnaireErreurs.class);

    // Validation (@Valid) échouée : on liste chaque champ fautif
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> validation(MethodArgumentNotValidException ex,
                                                HttpServletRequest req) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError f : ex.getBindingResult().getFieldErrors()) {
            details.putIfAbsent(f.getField(), f.getDefaultMessage());
        }
        return reponse(HttpStatus.BAD_REQUEST, "Les données envoyées sont invalides", req, details);
    }

    // JSON mal formé, ou type incorrect ("prix": "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurApi> jsonIllisible(HttpMessageNotReadableException ex,
                                                   HttpServletRequest req) {
        return reponse(HttpStatus.BAD_REQUEST,
                "Corps de la requête illisible : JSON mal formé ou type incorrect", req, Map.of());
    }

    // /api/produits/abc : l'id n'est pas un nombre
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurApi> typeIncorrect(MethodArgumentTypeMismatchException ex,
                                                   HttpServletRequest req) {
        return reponse(HttpStatus.BAD_REQUEST,
                "Valeur invalide pour le paramètre : " + ex.getName(), req, Map.of());
    }

    // ?sort=inexistant : champ de tri inconnu
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErreurApi> triInconnu(PropertyReferenceException ex,
                                                HttpServletRequest req) {
        return reponse(HttpStatus.BAD_REQUEST,
                "Critère de tri inconnu : " + ex.getPropertyName(), req, Map.of());
    }

    // Nos propres erreurs lancées dans les services (404, 409...)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErreurApi> statut(ResponseStatusException ex, HttpServletRequest req) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        String message = ex.getReason() != null ? ex.getReason() : status.getReasonPhrase();
        return reponse(status, message, req, Map.of());
    }

    // Une adresse qui n'existe pas du tout : /api/inconnu
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErreurApi> adresseInconnue(NoResourceFoundException ex,
                                                     HttpServletRequest req) {
        return reponse(HttpStatus.NOT_FOUND, "Adresse introuvable", req, Map.of());
    }

    // Contrainte de la base violée (doublon, clé étrangère...)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurApi> contrainteBase(DataIntegrityViolationException ex,
                                                    HttpServletRequest req) {
        log.warn("Contrainte de base de données violée", ex);
        return reponse(HttpStatus.CONFLICT,
                "Opération refusée : elle viole une contrainte de la base de données", req, Map.of());
    }
    // Droits insuffisants (par exemple avec @PreAuthorize) : 401 si anonyme, 403 sinon
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurApi> accesRefuse(AccessDeniedException ex, HttpServletRequest req) {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        boolean anonyme = authentification == null
                || authentification instanceof AnonymousAuthenticationToken;
        return anonyme
                ? reponse(HttpStatus.UNAUTHORIZED, "Authentification requise", req, Map.of())
                : reponse(HttpStatus.FORBIDDEN, "Accès refusé : droits insuffisants", req, Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErreurApi> nonAuthentifie(AuthenticationException ex, HttpServletRequest req) {
        return reponse(HttpStatus.UNAUTHORIZED, "Authentification requise", req, Map.of());
    }
    // Tout le reste : bug de notre côté. On cache les détails au client.
    // Stock insuffisant ou produit indisponible : 409 avec le détail par produit
    @ExceptionHandler(StockInsuffisantException.class)
    public ResponseEntity<ErreurApi> stockInsuffisant(StockInsuffisantException ex, HttpServletRequest req) {
        return reponse(HttpStatus.CONFLICT, ex.getMessage(), req, ex.getDetails());
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurApi> erreurInterne(Exception ex, HttpServletRequest req) {
        log.error("Erreur interne sur {}", req.getRequestURI(), ex);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", req, Map.of());
    }

    private ResponseEntity<ErreurApi> reponse(HttpStatus status, String message,
                                              HttpServletRequest req, Map<String, String> details) {
        ErreurApi corps = new ErreurApi(Instant.now().toString(), status.value(),
                status.getReasonPhrase(), message, req.getRequestURI(), details);
        return ResponseEntity.status(status).body(corps);
    }
}