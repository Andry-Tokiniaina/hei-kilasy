# Journal IA — Bibliothèque

Outil utilisé : ChatGPT, dans IntelliJ IDEA Community Edition

# L'objectif de C1 était d'appliquer une pénalité aux soumissions rendues en retard :
- 10 % de pénalité par jour commencé.
- Une pénalité maximale de 50 %.
- Aucune pénalité pour les soumissions rendues à temps.
- Une note finale qui ne peut jamais être négative.
  La note pénalisée devait être identique dans la correction, le bulletin de l'étudiant et l'export CSV.

## Utilisation de l'IA
### Échange 1 — Mise en contexte

**Objectif :** Présenter à l'IA le projet Kilasy, son code existant ainsi que les consignes de l'exercice C1.

**Utilisation de l'IA :** J'ai transmis l'archive du projet et l'énoncé de l'exercice afin que l'IA puisse comprendre la structure existante et identifier les éléments concernés par la correction.

**Résultat :** L'IA disposait du contexte nécessaire pour m'accompagner dans les modifications sans repartir de zéro ni proposer une nouvelle architecture.

### Échange 2 — Premières remarques sur la gestion des dates

**Utilisation de l'IA :** L'IA a relevé que les échéances étaient représentées par le type SQL `DATE` et le type Java `LocalDate`. Nous avons confronté ce choix à l'énoncé de C1, qui donne notamment l'exemple d'une soumission rendue avec deux heures de retard.

**Décision :** Nous avons constaté que `LocalDate` ne permet pas de représenter une heure précise. Nous avons donc décidé de remplacer `DATE` par `TIMESTAMP` côté SQL et `LocalDate` par `LocalDateTime` côté Java, afin de pouvoir calculer correctement les retards en tenant compte des heures.

### Échange 3 — Calcul de la pénalité

**Proposition de l'IA :** L'IA a proposé un algorithme de vérification du retard qui calculait précisément le temps écoulé entre l'échéance et la soumission, jusqu'au niveau des secondes, afin de déterminer le nombre de jours de retard.

**Décision :** Cette proposition n'a pas été retenue. J'ai estimé qu'il n'était pas nécessaire de calculer le retard avec une telle précision, puisque la règle impose une pénalité de 10 % par jour commencé. J'ai proposé de vérifier directement dans la méthode de notation si la soumission était en retard (`late`), puis d'appliquer un minimum d'un jour de pénalité lorsque c'est le cas.

**Solution retenue :** Le calcul de la pénalité n'est effectué que si la soumission est effectivement en retard. La méthode calcule ensuite le nombre de jours commencés à partir du temps écoulé, applique 10 % par jour et plafonne le résultat à 50 %.

### Échange 4 — Modification de la base de données

**Proposition de l'IA :** L'IA a proposé d'ajouter deux colonnes à la table `submission` afin de conserver le pourcentage de pénalité appliqué et la note finale après pénalité.

**Décision :** J'ai retenu cette proposition afin de conserver séparément la note attribuée initialement par l'enseignant, le malus appliqué et le résultat final.

**Solution retenue :**
- `raw_points` conserve les points attribués par l'enseignant.
- `penalty_percent` enregistre le pourcentage de pénalité.
- `final_grade` conserve la note finale sur 20 après application du malus.

### Échange 5 — Mise à jour des fichiers concernés

**Proposition de l'IA :** L'IA a identifié les fichiers et méthodes qui devaient être mis à jour à la suite des modifications de la notation.

**Solution retenue :** L'IA a proposé les correctifs nécessaires pour adapter la méthode de correction, le bulletin de notes et l'export CSV. J'ai relu les modifications avant de les intégrer.

### Échange 6 — Mise à jour du schéma de la base de données

**Proposition de l'IA :** L'IA a proposé un script SQL utilisant `ALTER TABLE` pour ajouter les colonnes `penalty_percent` et `final_grade` à la table `submission`, ainsi que pour modifier le type de `deadline` dans la table `exercise`.

**Solution retenue :** Le script a été utilisé pour mettre à jour la structure de la base de données locale sans supprimer les données existantes.

## Bilan
- Fichiers modifiés: CsvExport.java, GradeReport.java, SubmissionController.java, schema.sql