package model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe abstraite commune aux trois rôles (héritage : Client, Proprietaire, Administrateur).
 * Encapsulation : tous les attributs sont privés et le mot de passe n'est jamais
 * stocké en clair, seulement son empreinte SHA-256.
 */
public abstract class Utilisateur implements Identifiable {

    private static int compteur = 0;

    private final int id;
    private String nom;
    private String prenom;
    private final String email;
    private final String motDePasseHache;
    private final Role role;
    private StatutCompte statut;
    /** Boîte de réception des notifications (alimentée par l'Observer). */
    private final List<String> notifications = new ArrayList<>();

    protected Utilisateur(String nom, String prenom, String email, String motDePasse, Role role) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new ActionRefuseeException("le nom et le prénom sont obligatoires.");
        }
        if (email == null || !email.contains("@")) {
            throw new ActionRefuseeException("adresse e-mail invalide.");
        }
        if (motDePasse == null || motDePasse.length() < 4) {
            throw new ActionRefuseeException("le mot de passe doit contenir au moins 4 caractères.");
        }
        this.id = ++compteur;
        this.nom = nom.trim();
        this.prenom = prenom.trim();
        this.email = email.trim().toLowerCase();
        this.motDePasseHache = hacher(motDePasse);
        this.role = role;
        this.statut = StatutCompte.ACTIF;
    }

    /** Empreinte SHA-256 en hexadécimal (classe MessageDigest du JDK, aucune bibliothèque externe). */
    public static String hacher(String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] octets = md.digest(motDePasse.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : octets) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }

    /** Vrai si l'e-mail et le mot de passe correspondent (on compare les empreintes, jamais le texte clair). */
    public boolean seConnecter(String email, String motDePasse) {
        return email != null && motDePasse != null
                && this.email.equalsIgnoreCase(email.trim())
                && motDePasseHache.equals(hacher(motDePasse));
    }

    public void seDeconnecter() {
        // La session (utilisateur courant) est gérée par AuthService : rien à mémoriser ici.
    }

    public void modifierProfil(String nom, String prenom) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new ActionRefuseeException("le nom et le prénom sont obligatoires.");
        }
        this.nom = nom.trim();
        this.prenom = prenom.trim();
    }

    public boolean estActif() {
        return statut == StatutCompte.ACTIF;
    }

    public void setStatut(StatutCompte statut) {
        this.statut = statut;
    }

    public void recevoirNotification(String message) {
        notifications.add(message);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    @Override
    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasseHache() {
        return motDePasseHache;
    }

    public Role getRole() {
        return role;
    }

    public StatutCompte getStatut() {
        return statut;
    }

    @Override
    public String toString() {
        return prenom + " " + nom;
    }
}
