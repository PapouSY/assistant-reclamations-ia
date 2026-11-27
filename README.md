# Assistant réclamations IA

> Démonstration · **Java 21 · Spring Boot 3 · Angular 18 · agent IA Claude (Anthropic)** — par [Sidy SY](https://sidysy.com)

Un gestionnaire colle la réclamation d'un assuré : un **agent IA** la lit, **consulte le contrat**, **calcule les délais réglementaires** (recommandation ACPR 2022-R-01 : accusé de réception sous 10 jours ouvrables, réponse sous 2 mois), **vérifie l'historique du client**, puis propose une **catégorie**, une **gravité**, une **action** et un **brouillon de réponse** que le gestionnaire valide.

![Capture de l'application](docs/capture.png)

## Ce que le projet montre

| | |
|---|---|
| **Agent IA avec outils métier** | Claude appelle lui-même des outils Java (`RechercherContrat`, `CalculerDelaisReglementaires`, `ConsulterHistoriqueClient`) puis enregistre son analyse via l'outil `EnregistrerAnalyse` : sortie structurée, validée côté Java. La boucle est gérée par le `BetaToolRunner` du SDK officiel `anthropic-java`. |
| **Robustesse** | Sans clé d'API, ou si l'IA est indisponible (réseau, quota, refus), un **moteur de règles** prend le relais avec un résultat de même forme : l'application ne tombe jamais. |
| **Java 21** | `record`, `sealed interface`, `switch` expressions, **threads virtuels** pour les appels longs à l'IA. |
| **Spring Boot 3** | API REST validée (Bean Validation), JPA + H2, tests JUnit 5 / MockMvc / AssertJ. |
| **Angular 18** | Composants autonomes, **signals**, nouveau contrôle de flux `@if` / `@for`. |
| **Industrialisation** | Docker multi-étapes, `docker compose`, intégration continue GitHub Actions. |
| **Sécurité** | Aucune clé dans le code : elle est lue dans la variable `ANTHROPIC_API_KEY`. Données entièrement fictives. |

## Architecture

```mermaid
flowchart LR
  UI[Angular 18] -->|/api| API[Spring Boot 3 · REST]
  API --> A{Analyseur}
  A -->|clé d'API| C[Agent Claude]
  A -->|sans clé / secours| R[Moteur de règles]
  C -->|outils| T1[RechercherContrat]
  C --> T2[CalculerDelaisReglementaires]
  C --> T3[ConsulterHistoriqueClient]
  C --> T4[EnregistrerAnalyse]
  API --> DB[(H2 · JPA)]
```

## Lancer le projet

**Avec Docker** (le plus simple) :

```bash
docker compose up --build          # moteur de règles, sans clé
# ou, avec l'agent Claude :
ANTHROPIC_API_KEY=sk-ant-... docker compose up --build
```

Puis ouvrir http://localhost:8093.

**En développement** :

```bash
cd backend && mvn spring-boot:run          # API sur http://localhost:8080
cd frontend && npm install && npm start    # interface sur http://localhost:4200
```

Tests : `cd backend && mvn test`.

Le modèle utilisé se règle dans `backend/src/main/resources/application.properties` (`assistant.ia.modele`, par défaut `claude-opus-5-5`). Chaque analyse avec l'agent consomme des jetons de l'API Anthropic (facturés).

## Limites assumées

Démonstration : données fictives en mémoire, pas d'authentification, jours fériés non pris en compte dans les délais. **Les réponses proposées sont des brouillons, toujours relus et validés par un gestionnaire.**

---

**English summary** — An insurance complaint triage assistant: a Claude agent uses Java tools (policy lookup, regulatory deadlines, customer history) and records a structured analysis (category, severity, sentiment, next action, draft reply). Falls back to a rule engine without an API key. Java 21 · Spring Boot 3 · Angular 18 · Docker · GitHub Actions. MIT licence.
