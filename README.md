# Gestion des foyers universitaires : architecture microservices

Projet du DS **Architecture des composants** (GL5, FST) : le cahier des charges du foyer (universités, foyers, blocs,
chambres, étudiants, réservations) découpé en microservices **Spring Cloud**, rendus résilients avec **Resilience4j**,
surveillés avec **Micrometer, Prometheus, Grafana et Zipkin**, et des réservations en **CQRS avec Axon**.

| Exigence de l'énoncé | Où la trouver |
|---|---|
| Config Server | `config-server`, configurations dans `config-repo/` |
| Eureka Server | `eureka-server` (http://localhost:8761) |
| Microservices métier, une base par service | `universite-service`, `foyer-service`, `chambre-service`, `etudiant-service`, `reservation-service` |
| API Gateway (routage et sécurité) | `api-gateway` : routes `lb://`, HTTP Basic avec rôles USER / ADMIN |
| Communication synchrone `@FeignClient` | `*/client/*Client.java` |
| Resilience4j dans `product-service.yml` | `config-repo/reservation-service.yml` (Retry, Rate Limiter, Circuit Breaker) |
| Méthode Fallback | `reservation-service/.../client/ServicesDistants.java` |
| Micrometer, Prometheus, Grafana | `/actuator/prometheus`, `monitoring/`, tableau « Foyer microservices » |
| Zipkin (traçabilité) | Micrometer Tracing, http://localhost:9411 |
| 5 types de défaillances | [section 7](#7-résilience-resilience4j) |
| Équilibrage de charge | Spring Cloud LoadBalancer, 2 instances de `chambre-service` |
| CQRS + Axon + MySQL, Axon Server dans Docker | `reservation-service` (`coreapi`, `command`, `query`) |
| Swagger, Postman | `/swagger-ui.html`, `postman/` |
| Git / Jira | `jira/jira-import.csv`, historique Git en branches |

## 1. Architecture

```mermaid
flowchart LR
    client(["Postman / Swagger"]) -->|"HTTP Basic"| gw["API Gateway :8222"]
    gw -->|"lb://"| univ["universite-service :8091"]
    gw -->|"lb://"| foyer["foyer-service :8092"]
    gw -->|"lb://"| ch1["chambre-service :8093"]
    gw -->|"lb://"| ch2["chambre-service :8094"]
    gw -->|"lb://"| etu["etudiant-service :8095"]
    gw -->|"lb://"| resa["reservation-service :8096"]
    univ -.->|"Feign"| foyer
    ch1 -.->|"Feign"| foyer
    resa -.->|"Feign + Resilience4j"| ch1
    resa -.->|"Feign + Resilience4j"| ch2
    resa -.->|"Feign + Resilience4j"| etu
    resa <-->|"commandes, événements, requêtes"| axon[("Axon Server :8124")]
    univ --- db1[("universite_db")]
    foyer --- db2[("foyer_db")]
    ch1 --- db3[("chambre_db")]
    etu --- db4[("etudiant_db")]
    resa --- db5[("reservation_db : vue de lecture")]
```

Tous les services lisent leur configuration dans le **Config Server** (:8888) au démarrage et s'enregistrent dans
**Eureka** (:8761) ; la passerelle et les clients Feign trouvent les instances par leur nom.

| Module | Port | Rôle | Base MySQL |
|---|---|---|---|
| config-server | 8888 | Configuration centralisée (`config-repo/`) | - |
| eureka-server | 8761 | Annuaire des services | - |
| api-gateway | 8222 | Point d'entrée unique, routage `lb://`, sécurité, Swagger regroupé | - |
| universite-service | 8091 | Universités, affectation d'un foyer (vérifié par Feign) | universite_db |
| foyer-service | 8092 | Foyers et blocs, capacités | foyer_db |
| chambre-service | 8093, 8094 | Chambres d'un bloc (bloc vérifié par Feign), pannes simulées | chambre_db |
| etudiant-service | 8095 | Étudiants, recherche par CIN | etudiant_db |
| reservation-service | 8096 | Réservations en CQRS (Axon), appels résilients | reservation_db |

Dépendances (Docker) : MySQL (3307), Axon Server (8024 interface, 8124 gRPC), Zipkin (9411), Prometheus (9091),
Grafana (3001).

Versions : Java 17, Spring Boot 3.5.16, Spring Cloud 2025.0.3, Resilience4j 2.2.0, Axon Framework 4.13.2,
Axon Server 2026.1.9.

## 2. Démarrer

Prérequis : JDK 17 ou plus, Maven 3.9, Docker Desktop.

```powershell
mvn -DskipTests package          # construit les 8 jars (sans -DskipTests : lance aussi les 14 tests)
.\scripts\start-local.ps1        # Docker (MySQL, Axon Server, Zipkin, Prometheus, Grafana) puis les 9 instances
```

Si PowerShell bloque les scripts : `powershell -ExecutionPolicy Bypass -File .\scripts\start-local.ps1`.
Le script lance les applications dans l'ordre (Config Server, Eureka, services, passerelle), attend que chacune soit
`UP` et écrit les journaux dans `logs\`. Arrêt : `.\scripts\stop-local.ps1` (ajouter `-AvecDocker` pour les conteneurs).

Depuis IntelliJ : `docker compose up -d`, puis lancer les applications dans le même ordre. Pour la 2e instance de
chambre-service, dupliquer sa configuration de lancement avec l'argument `--server.port=8094`.

| Outil | Adresse |
|---|---|
| API (passerelle) | http://localhost:8222/api/... comptes `admin / admin123` (ADMIN) et `etudiant / user123` (USER) |
| Swagger regroupé | http://localhost:8222/swagger-ui.html |
| Eureka | http://localhost:8761 |
| Axon Server | http://localhost:8024 |
| Zipkin | http://localhost:9411 |
| Prometheus | http://localhost:9091/targets |
| Grafana | http://localhost:3001 (tableau « Foyer microservices », consultation sans compte) |

Option « tout dans Docker » : `$env:PROMETHEUS_CONFIG="prometheus-docker.yml"; docker compose --profile apps up -d --build`
(après `mvn -DskipTests package`) ; Prometheus découvre alors les instances dans Eureka.

## 3. API des services

Toutes les routes passent par la passerelle (`http://localhost:8222`). Lecture : USER ou ADMIN ; écriture : ADMIN.

| Service | Routes |
|---|---|
| universite | `GET/POST /api/universites`, `GET/PUT/DELETE /api/universites/{id}`, `GET /{id}/details`, `PUT /{id}/foyer/{idFoyer}`, `DELETE /{id}/foyer` |
| foyer | `GET/POST /api/foyers`, `GET/PUT/DELETE /api/foyers/{id}`, `GET/POST /api/foyers/{id}/blocs`, `GET /api/blocs`, `GET/PUT/DELETE /api/blocs/{id}` |
| chambre | `GET /api/chambres?idBloc=&type=`, `POST /api/chambres`, `GET/PUT/DELETE /api/chambres/{id}` |
| etudiant | `GET/POST /api/etudiants`, `GET/PUT/DELETE /api/etudiants/{id}`, `GET /api/etudiants/cin/{cin}` |
| reservation (commandes) | `POST /api/reservations` `{idChambre, cinEtudiant, anneeUniversitaire?}`, `DELETE /api/reservations/{id}/etudiants/{cin}` |
| reservation (requêtes) | `GET /api/reservations?cin=&annee=&idChambre=`, `GET /{id}`, `GET /{id}/evenements`, `GET /chambres/{idChambre}/disponibilite`, `POST /projections/rejouer` |

Règles métier : capacité d'un foyer partagée entre ses blocs ; places des chambres limitées par la capacité du bloc ;
une chambre SIMPLE, DOUBLE ou TRIPLE a 1, 2 ou 3 places ; un étudiant a une seule place par année universitaire ;
un foyer n'appartient qu'à une université. Les erreurs sont renvoyées au format standard ProblemDetail (404, 409, 429, 503).

## 4. Configuration centralisée

Chaque service ne contient que son nom et l'adresse du Config Server (`src/main/resources/application.yml`) :

```yaml
spring:
  config:
    import: "configserver:${CONFIG_SERVER_URL:http://localhost:8888}"
  cloud:
    config:
      fail-fast: true   # pas de démarrage sans configuration...
      retry: ...        # ...mais on attend que le Config Server soit prêt
```

Le Config Server (profil `native`) sert `config-repo/application.yml` (commun : Eureka, actuator, traces, base de
données) fusionné avec `config-repo/<nom-du-service>.yml`. Pour lire directement le dossier (sans recompiler) :
`CONFIG_REPO_LOCATION=file:../config-repo/` (déjà fait par `start-local.ps1`), puis `POST /actuator/refresh` sur le
service pour recharger les valeurs rafraîchissables. Le fichier `product-service.yml` de l'énoncé correspond ici à
`config-repo/reservation-service.yml`.

## 5. Communication et équilibrage de charge

Les appels synchrones utilisent **OpenFeign** : une interface annotée `@FeignClient(name = "chambre-service")`,
dont Spring génère l'implémentation. Le nom est résolu par **Eureka** et l'instance choisie par
**Spring Cloud LoadBalancer** (round robin). Ribbon, cité dans l'énoncé, n'existe plus dans Spring Cloud depuis 2020.

`chambre-service` tourne en 2 instances (8093 et 8094) et chaque chambre renvoyée indique l'instance qui a répondu :

- par la passerelle : `GET /api/chambres/{id}` (champ `instance`) ;
- par Feign : `GET /api/reservations/chambres/{id}/disponibilite` (champ `servieParInstance`).

Des appels successifs alternent 8093, 8094, 8093... Détail : Eureka mélange l'ordre des instances à chaque
rafraîchissement, `reservation-service` trie donc la liste (`InstancesTrieesConfiguration`) pour que deux tentatives
successives d'un `@Retry` aillent toujours sur deux instances différentes.

## 6. Sécurité

La passerelle est le seul point d'entrée prévu : HTTP Basic, mots de passe chiffrés (bcrypt) au démarrage et fournis
par variables d'environnement (`GATEWAY_ADMIN_PASSWORD`, `GATEWAY_USER_PASSWORD`, valeurs de développement par
défaut). `GET /api/**` : USER ou ADMIN ; écriture : ADMIN ; 401 sans identifiants, 403 avec un rôle insuffisant.
En développement, les services restent joignables sur leur port (Swagger, actuator, API `/api/chaos`) ;
en production ils seraient dans un réseau privé, seule la passerelle étant exposée.

## 7. Résilience (Resilience4j)

Configuration dans `config-repo/reservation-service.yml`, appliquée par annotations dans `ServicesDistants` :

```java
@Retry(name = "chambreService", fallbackMethod = "chambreDeRepli")
@CircuitBreaker(name = "chambreService")
public ChambreDto chambre(Long idChambre) { ... }
```

| Mécanisme | Réglage | Effet |
|---|---|---|
| Retry | `max-attempts: 3`, `wait-duration: 500ms` | 3 tentatives au total (le 1er appel compte), 500 ms d'écart ; pas de réessai pour un 404 ni un circuit ouvert |
| Circuit Breaker | fenêtre de 10 appels, dès 5 appels, 50 % d'échecs (ou d'appels de plus de 3 s) | OPEN : appels refusés pendant 10 s ; puis HALF_OPEN : 3 appels d'essai ; CLOSED s'ils réussissent |
| Rate Limiter | `limit-for-period: 5`, `limit-refresh-period: 1s`, `timeout-duration: 0s` | 6e requête de la seconde refusée tout de suite : HTTP 429 |
| Délais Feign | connexion 2 s, lecture 5 s | une latence de plus de 5 s devient une erreur |
| Fallback | `chambreDeRepli`, `etudiantDeRepli` | dernière donnée valide (cache local, champ `source`) ou HTTP 503 explicite |

Ordre des aspects : `Retry( CircuitBreaker( appel ) )`. Le repli est déclaré sur `@Retry`, la couche extérieure, pour
n'intervenir qu'après les réessais. Une 2e méthode de repli, typée `RessourceIntrouvableException`, laisse passer le
404 : une chambre inexistante est une réponse métier, pas une panne.

Les 5 défaillances de l'énoncé, et comment les montrer (l'API `/api/chaos` agit sur une seule instance) :

| Défaillance | Comment la provoquer | Ce que fait le système |
|---|---|---|
| Disponibilité (service arrêté) | arrêter chambre-service 8094, ou `PUT :8093/api/chaos?erreurServeur=true` et de même sur 8094 | connexion refusée ou 500 : réessais, repli sur le cache, circuit OPEN puis retour à CLOSED |
| Temps de réponse (> 5 s) | `PUT http://localhost:8093/api/chaos?latenceMs=7000` | délai de lecture de 5 s dépassé : le réessai passe sur 8094 (réponse en environ 5,6 s) |
| Réponses incorrectes | `PUT http://localhost:8093/api/chaos?reponsesCorrompues=true` | chambre incohérente (type absent, capacité -1) rejetée comme une panne, réessai sur 8094 |
| Erreur réseau (URL mal configurée) | lancer universite-service avec `--spring.cloud.openfeign.client.config.foyerClient.url=http://localhost:9999` | connexion refusée : réessais, repli (détails en mode dégradé, affectation refusée en 503) |
| Dépendance externe (base inaccessible) | `docker stop foyer-mysql` | HTTP 503 « Base de données indisponible » en 3 s, santé DOWN ; tout repart seul après `docker start foyer-mysql` |

`DELETE /api/chaos` remet une instance en état normal ; `POST http://localhost:8096/actuator/circuitbreakers/chambreService`
avec `{"updateState":"CLOSE"}` referme le circuit entre deux démonstrations. Suivi :
`/actuator/circuitbreakers`, `/actuator/circuitbreakerevents`, `/actuator/retries`, Grafana.

## 8. CQRS avec Axon

```mermaid
sequenceDiagram
    participant C as Client
    participant R as reservation-service
    participant CH as chambre / etudiant-service
    participant A as Axon Server
    participant P as Projection
    participant DB as reservation_db
    C->>R: POST /api/reservations
    R->>CH: vérifier chambre et étudiant (Feign + Resilience4j)
    R->>A: ReserverPlaceCommand (CommandGateway)
    A->>R: agrégat ReservationAggregate : règles, puis événements
    R->>A: ReservationCreeeEvent, EtudiantAjouteEvent (event store)
    A->>P: événements (@EventHandler)
    P->>DB: mise à jour de la vue
    C->>R: GET /api/reservations/{id}
    R->>A: TrouverReservationQuery (QueryGateway)
    A->>P: @QueryHandler
    P->>DB: lecture de la vue
```

- **Côté commande** (`command`) : `ReservationAggregate` (une chambre pour une année, identifiant `idChambre-année`).
  `@CommandHandler` vérifie les règles (chambre complète : code `CHAMBRE_COMPLETE` ; étudiant déjà présent :
  `DEJA_RESERVEE` ; annulation d'un absent : `ETUDIANT_ABSENT`) puis publie un événement avec `apply(...)`. L'état ne
  change que dans les `@EventSourcingHandler` : au chargement, Axon rejoue les événements (event sourcing).
- **Messages** (`coreapi`) : commandes `ReserverPlaceCommand`, `AnnulerPlaceCommand` ; événements
  `ReservationCreeeEvent`, `EtudiantAjouteEvent`, `EtudiantRetireEvent` ; requêtes `TrouverReservationQuery`,
  `TrouverReservationsQuery`. Records Java immuables, sérialisés en JSON.
- **Côté requête** (`query`) : `ReservationProjection` met à jour la table `reservation_vue` (`@EventHandler`) et
  répond aux requêtes (`@QueryHandler`). Axon mémorise la position du dernier événement traité (`token_entry`).
- **Event store** : Axon Server (Docker). `GET /api/reservations/{id}/evenements` affiche l'historique ;
  `POST /api/reservations/projections/rejouer` vide la vue puis la reconstruit à partir des événements.
- **Règle sur plusieurs agrégats** : « une place par étudiant et par année » est vérifiée dans la vue de lecture
  avant d'envoyer la commande (cohérence à terme).

## 9. Observabilité

- **Métriques** : chaque application expose `/actuator/prometheus` (Micrometer), avec le tag `application`.
  Prometheus relève les 9 instances toutes les 5 s.
- **Grafana** (provisionné automatiquement) : instances UP/DOWN, requêtes/s, latence p95, erreurs 4xx/5xx, état des
  circuit breakers (FERMÉ / SEMI-OUVERT / OUVERT), taux d'échec, retry, rate limiter et réponses 429, appels entre
  services, mémoire JVM.
- **Traces** : Micrometer Tracing (Brave) envoie 100 % des traces à Zipkin. Une réservation donne une trace :
  passerelle, puis reservation-service, puis chambre-service et etudiant-service (l'identifiant de trace voyage dans
  les en-têtes des appels Feign). Chaque ligne de log contient `[service,traceId,spanId]`.

## 10. Tests

`mvn package` lance 14 tests :

- `ReservationAggregateTest` (7) : l'agrégat avec `AggregateTestFixture`, sans Spring ni Axon Server
  (given événements, when commande, expect événements ou exception avec son code) ;
- `ServicesDistantsTest` (4) : rejet des réponses incohérentes ;
- `ConfigServerApplicationTests` (2) : le Config Server sert bien la configuration de résilience ;
- `EurekaServerApplicationTests` (1).

Le scénario complet (41 requêtes avec leurs vérifications) est dans `postman/foyer-microservices.postman_collection.json`.

## 11. Scénario de démonstration (environ 10 minutes)

1. `.\scripts\start-local.ps1`, puis montrer Eureka (9 instances dont 2 chambre-service) et Axon Server.
2. Postman, dossier « 1. Données de départ » : foyer, bloc, chambre double, université, 3 étudiants
   (montrer un 409 « capacité dépassée » et un 404 « bloc inexistant » transmis par Feign).
3. Dossier « 2. Réservations » : étudiants 1 et 2 réservés, étudiant 3 refusé (`CHAMBRE_COMPLETE`) ;
   montrer la vue, puis l'historique des événements, puis la reconstruction de la vue.
4. Dossier « 4. Équilibrage » : envoyer plusieurs fois la même requête, l'instance alterne.
5. Dossier « 5. Pannes » : latence de 7 s sur 8093 (réponse en environ 5,6 s par 8094), puis erreurs sur les 2
   instances (repli sur le cache, circuit OPEN dans Grafana), fin de panne : HALF_OPEN puis CLOSED.
6. `.\scripts\demo-rate-limiter.ps1 -IdChambre <id>` : 5 réponses 200, 5 réponses 429.
7. `docker stop foyer-mysql` : 503 clair, santé DOWN ; `docker start foyer-mysql` : tout repart seul.
8. Zipkin : la trace d'une réservation à travers 4 services ; Grafana : le tableau de bord.

## 12. Questions de cours possibles

- **Pourquoi un Config Server ?** Une seule source de configuration, modifiable sans recompiler ; les services ne
  gardent que leur nom.
- **Rôle d'Eureka ?** Annuaire : chaque instance s'enregistre et envoie un battement de cœur (ici toutes les 5 s) ;
  les clients demandent les instances par nom. L'auto-préservation est coupée en développement pour retirer vite une
  instance arrêtée.
- **Passerelle ou load balancer ?** La passerelle est le point d'entrée (routage, sécurité) ; le load balancer
  choisit une instance, dans la passerelle (`lb://`) comme dans chaque client Feign.
- **`max-attempts: 3` = combien de réessais ?** 2 : le premier appel compte. Pour 3 réessais : `max-attempts: 4`.
- **États du circuit breaker ?** CLOSED (normal, échecs comptés), OPEN (refus immédiat, repli), HALF_OPEN (quelques
  appels d'essai). Il protège le service appelé et évite d'attendre un service en panne.
- **Pourquoi `timeout-duration: 0s` ?** Sinon la requête en trop attend une permission (5 s par défaut) au lieu
  d'être refusée.
- **Pourquoi le repli sur `@Retry` et pas sur `@CircuitBreaker` ?** Le circuit breaker est à l'intérieur du Retry :
  un repli à cet endroit rendrait un succès apparent et le Retry ne réessaierait jamais.
- **CQRS ?** Modèles séparés pour l'écriture (commandes, agrégat, règles) et la lecture (vue optimisée, requêtes) ;
  chacun évolue et se dimensionne séparément.
- **Event sourcing ?** On stocke les événements, pas l'état : l'état se reconstruit en les rejouant ; on garde
  l'historique complet et on peut reconstruire une vue.
- **`@EventSourcingHandler` ou `@EventHandler` ?** Le premier reconstruit l'état de l'agrégat (côté commande) ; le
  second met à jour une vue de lecture (côté requête).
- **Cohérence à terme ?** La vue est mise à jour juste après l'événement, pas dans la même transaction : une lecture
  immédiate peut voir l'état d'avant.
- **Une base par service : avantages et limites ?** Services indépendants (schéma, déploiement, panne) ; mais pas de
  jointure ni de transaction entre services : on passe par des identifiants et des appels REST.
- **Comment Prometheus obtient-il les métriques ?** Il vient les lire (pull) sur `/actuator/prometheus` ; Grafana
  interroge Prometheus.
- **Comment une trace traverse-t-elle les services ?** `traceId` et `spanId` passent dans les en-têtes HTTP
  (traceparent) ; chaque service envoie ses spans à Zipkin, qui les assemble.

## 13. Jira et Git

Import Jira (Jira Cloud, espace Scrum géré par l'équipe ; procédure vérifiée) :

1. Créer un espace **Scrum** vide avec la clé **FMS**, sans tickets d'exemple. L'importeur crée les lignes dans l'ordre
   du fichier (les 7 epics d'abord) : les tickets deviennent FMS-1 à FMS-38, comme dans les commits.
2. Créer les sprints dans le backlog (FMS Sprint 1 à 3) et relever leurs ID dans
   `https://<site>.atlassian.net/rest/agile/1.0/board/<id du tableau>/sprint`. L'importeur n'accepte que l'ID d'un
   sprint existant (avec un nom, le champ reste vide) : remplacer « Sprint 1 », « Sprint 2 » et « Sprint 3 » de la
   colonne Sprint par ces ID. Les epics ne sont dans aucun sprint.
3. Filtres, Rechercher des tickets, menu « ••• », « Importer des tickets depuis un fichier CSV » : encodage UTF-8,
   délimiteur virgule.
4. Associer les colonnes : Issue Id vers ID de ticket, Parent vers Parent, Issue Type vers Type de ticket (valeur Task
   vers Tâche), Summary vers Résumé, Description, Labels vers Étiquettes, Story Points vers Story point estimate,
   Sprint vers Sprint ; ne pas associer Epic Name. Dans un espace géré par l'équipe, cet importeur ne propose ni
   Priority ni Status : les tickets arrivent « À faire » dans leur sprint. Cliquer sur Valider avant d'importer.
5. Dérouler chaque sprint : le démarrer, passer ses tickets à Terminé, le terminer (rapport de sprint, vélocité) ;
   passer enfin les epics à Terminé.
6. Pour lier les commits aux tickets : installer « GitHub for Jira » et connecter le dépôt ; les clés FMS-xx des
   messages de commit apparaissent dans l'onglet Développement des tickets.

Git : une branche `develop`, une branche par epic (`feature/FMS-1-...`) fusionnée avec `--no-ff`, chaque commit
préfixé par ses tickets, version `v1.0.0` sur `main`.

## 14. Choix techniques et limites

- `axonserver-connector-java` est fixé à 2026.0.0 dans le `pom.xml` parent : le BOM d'Axon 4.13.2 indique 2025.2.1
  alors qu'Axon 4.13.2 est compilé avec 2026.0.0 (sinon l'envoi d'une commande échoue).
- Une seule instance MySQL avec une base par service (suffisant pour le DS ; en production, un serveur par service).
- Mots de passe de développement par défaut (`root`, `admin123`, `user123`) : à remplacer par des variables
  d'environnement ou un coffre de secrets.
- L'API `/api/chaos` n'existe que si `chaos.enabled=true` (développement).
- Le cache de repli est en mémoire (perdu au redémarrage) : il illustre la dégradation progressive.
