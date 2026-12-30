# Atelier 10 — Spring AOP dans AutoLoc

Le pointcut `execution(public * tn.esprit.autoloc.service..*.*(..))` cible les méthodes publiques des services et de leurs sous-paquets. Spring Boot active les proxys AOP avec spring-aop et aspectjweaver. Les appels internes à une même instance ne traversent pas le proxy.

- `@Before` indique la méthode appelée.
- `@AfterReturning` indique que la méthode a renvoyé son résultat normalement.
- `@AfterThrowing` journalise le type de l’exception. Le gestionnaire REST conserve la responsabilité de la réponse HTTP.
- `@After` indique la fin dans les deux cas.
- `@Around` exécute la méthode une seule fois avec `proceed()`. Le bloc `finally` mesure la durée en microsecondes, y compris si la méthode échoue.

## Reproduire les traces

Depuis la racine du projet sous Windows, lancer `.\mvnw.cmd "-Dtest=AutolocApiApplicationTests#journalisationServices" test`. Le test utilise MockMvc et une base H2 temporaire.

Le premier appel liste les clients (200). Le second cherche un identifiant absent (404). Les deux images présentent les lignes du journal filtrées sur ClientServiceImpl. Le fichier Execution-AOP.txt contient les lignes complètes extraites du rapport Surefire et le bilan Maven de la suite.
