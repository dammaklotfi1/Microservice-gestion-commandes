package com.ecommerce.commande.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Corps JSON renvoyé au client pour toutes les erreurs (format uniforme).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private LocalDateTime timestamp = LocalDateTime.now();
    private int status;
    private String erreur;
    private String message;
    private String chemin;
    private Map<String, String> details;

    public ErrorResponse(int status, String erreur, String message, String chemin) {
        this.status = status;
        this.erreur = erreur;
        this.message = message;
        this.chemin = chemin;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getErreur() { return erreur; }
    public String getMessage() { return message; }
    public String getChemin() { return chemin; }
    public Map<String, String> getDetails() { return details; }
    public void setDetails(Map<String, String> details) { this.details = details; }
}
