package com.universite.gestion.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    // 400 : un champ ne respecte pas la validation (@NotBlank, @Email, @Positive...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().isEmpty()
                ? "Données invalides"
                : ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return erreur(HttpStatus.BAD_REQUEST, message);
    }

    // 400 : le JSON envoyé est mal écrit ou illisible
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonInvalide(HttpMessageNotReadableException ex) {
        return erreur(HttpStatus.BAD_REQUEST, "Le corps de la requête est invalide");
    }

    // 400 : un paramètre a un mauvais type (ex : statut=INCONNU ou id=abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> typeInvalide(MethodArgumentTypeMismatchException ex) {
        return erreur(HttpStatus.BAD_REQUEST, "Valeur invalide pour le paramètre : " + ex.getName());
    }

    // 400 : un paramètre obligatoire manque (ex : PATCH statut sans ?statut=)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> parametreManquant(MissingServletRequestParameterException ex) {
        return erreur(HttpStatus.BAD_REQUEST, "Paramètre obligatoire manquant : " + ex.getParameterName());
    }

    // 409 : contrainte de la base (email ou titre déjà utilisé, suppression d'un élément lié à des inscriptions)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflit(DataIntegrityViolationException ex) {
        String cause = String.valueOf(ex.getMostSpecificCause().getMessage()).toLowerCase();
        String message;
        if (cause.contains("email")) {
            message = "Cet email est déjà utilisé";
        } else if (cause.contains("titre")) {
            message = "Ce titre de formation existe déjà";
        } else {
            message = "Opération impossible : cet élément est lié à d'autres données (inscriptions)";
        }
        return erreur(HttpStatus.CONFLICT, message);
    }

    private ResponseEntity<Map<String, String>> erreur(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}