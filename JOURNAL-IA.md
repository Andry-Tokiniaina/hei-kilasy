# Journal IA — Bibliothèque

Outil utilisé : ChatGPT, dans IntelliJ IDEA Community Edition

# C3 — Exercices chronométrés

L'objectif de C3 était d'ajouter la possibilité de limiter le temps dont dispose un étudiant pour réaliser un exercice :

- Un enseignant peut définir une durée en minutes pour un exercice.
- Le chronomètre démarre lorsque l'étudiant ouvre l'exercice, via un nouvel endpoint `POST /exercises/{id}/start`.
- Une soumission effectuée après expiration du temps imparti doit être refusée avec une erreur HTTP 422.
- Les exercices sans durée doivent continuer à fonctionner comme auparavant.
- Un exercice peut avoir une durée, une deadline ou les deux.
- Lorsque les deux paramètres sont présents, le malus de retard de C1 doit continuer à s'appliquer si la deadline est dépassée, tant que le temps imparti n'est pas écoulé.
- Le relevé de notes doit afficher le temps utilisé par l'étudiant pour chaque exercice chronométré.

### Utilisation de l'IA

L'assistant IA a principalement été utilisé pour l'implémentation des fonctionnalités demandées.

Il a également permis de repérer des oublis d'ajustement dans C1, notamment concernant le passage de `LocalDate` à `LocalDateTime`.

Enfin, il a fourni les données et les requêtes nécessaires aux tests, tout en me rappelant certains scénarios que j'avais oublié de vérifier.


## Bilan
- Fichiers modifiés: Exercise.java, ExerciseController.java, GradeReport.java, SubmissionController.java, schema.sql
  - Fichiers créés: C3.sql