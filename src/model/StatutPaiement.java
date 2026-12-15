package model;

/**
 * Énumération et non State : trois valeurs sans comportement propre,
 * la validation dépend du mode de paiement (Strategy). Voir fiche 4.1.
 */
public enum StatutPaiement {
    EN_ATTENTE,
    CONFIRME,
    ECHOUE
}
