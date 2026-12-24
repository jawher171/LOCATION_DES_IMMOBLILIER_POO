# Location des Immobiliers - Projet POO (Java)

Application Java de gestion de location et vente immobilière (interfaces console et graphique, tests unitaires JUnit 5).

## Structure du projet

- `src/` : code source Java, avec un dossier par pattern :
  - `builder` : Builder (`BienImmobilier.Builder`) et la hiérarchie des biens
  - `staticfactory` : fabrique statique `BienFactory` (ce n'est pas le Factory Method du GoF)
  - `factorymethod` : Factory Method (`Demande.creerContrat()`), `DemandeLocation`, `OffreAchat`
  - `templatemethod` : Template Method (`Contrat.payer()`), `ContratLocation`, `ContratVente`
  - `observer` : Observer (`ObservateurDemande`, `EvenementDemande`, notifications)
  - `state` : State (annonces, demandes, contrats)
  - `strategy` : Strategy (modes de paiement)
  - `decorator` : Decorator (tarif et options)
  - `repository` : Repository (accès aux données, en mémoire)
  - `model` : autres classes du domaine (utilisateurs, annonces, paiement, énumérations)
  - `service` : services appelés par les deux interfaces
  - `ui` : interface graphique Swing
  - `MainConsole` et `MainGui` : points d'entrée
- `test/` : tests unitaires JUnit (`builder`, `decorator`, `model`, `observer`, `service`, `staticfactory`)
- `lib/` : dépendance `junit-platform-console-standalone-1.11.4.jar`
- `compiler.bat` : compile les sources dans `out\main` et les tests dans `out\test`
- `lancer-console.bat` : lance l'application en mode console (`MainConsole`)
- `lancer-gui.bat` : lance l'interface graphique (`MainGui`)
- `lancer-tests.bat` : exécute les tests JUnit

## Utilisation (Windows)

```bat
compiler.bat
lancer-tests.bat
lancer-console.bat
lancer-gui.bat
```
