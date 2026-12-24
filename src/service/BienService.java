package service;

import builder.BienImmobilier;
import java.util.List;
import java.util.Map;
import model.ActionRefuseeException;
import model.Annonce;
import model.AnnonceLocation;
import model.AnnonceVente;
import model.Proprietaire;
import model.TypeBien;
import model.Utilisateur;
import repository.AnnonceRepository;
import repository.BienRepository;
import repository.ContratRepository;
import templatemethod.Contrat;
import templatemethod.ContratLocation;

/**
 * Ajouté au diagramme (point A.2 validé) : biens et annonces d'un propriétaire,
 * pour que la console et l'interface n'appellent que des services.
 */
public class BienService {

    private final BienRepository biens;
    private final AnnonceRepository annonces;
    private final ContratRepository contrats;

    public BienService(BienRepository biens, AnnonceRepository annonces, ContratRepository contrats) {
        this.biens = biens;
        this.annonces = annonces;
        this.contrats = contrats;
    }

    /** BienFactory (via Proprietaire.ajouterBien) puis BienRepository : étape 1 de la fiche (5.1). */
    public BienImmobilier ajouterBien(Utilisateur u, TypeBien type, Map<String, String> donnees) {
        Proprietaire proprietaire = ControleAcces.exigerProprietaire(u);
        BienImmobilier bien = proprietaire.ajouterBien(type, donnees);
        biens.ajouter(bien);
        return bien;
    }

    public void modifierBien(Utilisateur u, int idBien, String titre, String description, double surface) {
        Proprietaire proprietaire = ControleAcces.exigerProprietaire(u);
        proprietaire.modifierBien(trouverBien(idBien), titre, description, surface);
    }

    public void supprimerBien(Utilisateur u, int idBien) {
        Proprietaire proprietaire = ControleAcces.exigerProprietaire(u);
        BienImmobilier bien = trouverBien(idBien);
        proprietaire.verifierPossede(bien);
        if (!annonces.trouverParBien(idBien).isEmpty()) {
            throw new ActionRefuseeException("le bien n°" + idBien + " a déjà été publié : son historique doit être conservé.");
        }
        biens.supprimer(idBien);
    }

    public List<BienImmobilier> mesBiens(Utilisateur u) {
        return biens.trouverParProprietaire(ControleAcces.exigerProprietaire(u).getId());
    }

    public AnnonceLocation publierLocation(Utilisateur u, int idBien, double loyer) {
        Proprietaire proprietaire = ControleAcces.exigerProprietaire(u);
        BienImmobilier bien = trouverBien(idBien);
        proprietaire.verifierPossede(bien);                                   // RG-02
        verifierAucuneAnnonceActive(bien);                                    // RG-06
        AnnonceLocation annonce = proprietaire.publierLocation(bien, loyer);  // RG-05, RG-10
        annonces.ajouter(annonce);
        return annonce;
    }

    public AnnonceVente publierVente(Utilisateur u, int idBien, double prix) {
        Proprietaire proprietaire = ControleAcces.exigerProprietaire(u);
        BienImmobilier bien = trouverBien(idBien);
        proprietaire.verifierPossede(bien);
        verifierAucuneAnnonceActive(bien);
        verifierAucuneLocationActive(bien);                                   // RG-06, 2e partie
        AnnonceVente annonce = proprietaire.publierVente(bien, prix);
        annonces.ajouter(annonce);
        return annonce;
    }

    public Annonce retirerAnnonce(Utilisateur u, int idAnnonce) {
        Proprietaire proprietaire = ControleAcces.exigerProprietaire(u);
        Annonce annonce = trouverAnnonce(idAnnonce);
        proprietaire.retirerAnnonce(annonce);
        return annonce;
    }

    public List<Annonce> mesAnnonces(Utilisateur u) {
        return annonces.trouverParProprietaire(ControleAcces.exigerProprietaire(u).getId());
    }

    private void verifierAucuneAnnonceActive(BienImmobilier bien) {
        for (Annonce a : annonces.trouverParBien(bien.getId())) {
            if (a.estActive()) {
                throw new ActionRefuseeException("le bien n°" + bien.getId() + " a déjà une annonce active (annonce n°"
                        + a.getId() + " : " + a.getNomEtat() + ").");
            }
        }
    }

    private void verifierAucuneLocationActive(BienImmobilier bien) {
        for (Contrat c : contrats.trouverParBien(bien.getId())) {
            if (c instanceof ContratLocation location && location.estActif()) {
                throw new ActionRefuseeException("le bien n°" + bien.getId() + " est loué (contrat de location n°"
                        + c.getId() + " actif) : il ne peut pas être mis en vente.");
            }
        }
    }

    private BienImmobilier trouverBien(int id) {
        BienImmobilier bien = biens.trouverParId(id);
        if (bien == null) {
            throw new ActionRefuseeException("le bien n°" + id + " n'existe pas.");
        }
        return bien;
    }

    private Annonce trouverAnnonce(int id) {
        Annonce annonce = annonces.trouverParId(id);
        if (annonce == null) {
            throw new ActionRefuseeException("l'annonce n°" + id + " n'existe pas.");
        }
        return annonce;
    }
}
