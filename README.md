# Location des Immobiliers - Projet POO (Java)

Application Java de gestion de location et vente immobilière (interfaces console et graphique, tests unitaires JUnit 5).

## Structure du projet

- `src/` : code source Java (`MainConsole`, `MainGui`, `model`, `service`, `repository`, `factory`, `observer`, `state`, `strategy`, `tarif`, `ui`)
- `test/` : tests unitaires JUnit (`factory`, `model`, `service`, `tarif`)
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
