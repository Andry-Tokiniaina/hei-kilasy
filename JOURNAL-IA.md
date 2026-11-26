# Journal IA — Bibliothèque

Outil utilisé : ChatGPT, dans IntelliJ IDEA Community Edition

# L'objectif de C2 était d'ajouter l'envoi d'un SMS à l'étudiant lorsqu'un enseignant publie une note :

L'étudiant reçoit toujours l'email comme auparavant.

Un SMS simulé est envoyé au numéro enregistré sur son profil.

Une panne lors de l'envoi du SMS ne doit pas empêcher la publication de la note.

Le fournisseur SMS doit pouvoir être remplacé sans modifier le code de notation.

## Utilisation de l'IA
### Échange 1 

L'IA a proposé de séparer l'envoi des SMS du contrôleur à l'aide d'une interface SmsService et d'une implémentation LogSmsService. J'ai accepté cette architecture afin de séparer la logique de notation de celle de notification et de pouvoir remplacer facilement le fournisseur SMS à l'avenir, sans modifier le contrôleur.


## Bilan
- Fichiers modifiés: SubmissionController.java
  - Fichiers créés: LogSmsServie.java, SmsService