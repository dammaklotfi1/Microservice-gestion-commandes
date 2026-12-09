# Gestion des Commandes — Architecture microservices (Spring Boot / Spring Cloud)

Projet du module « Développement des applications réparties ».
Domaine : boutique en ligne de matériel informatique — un **catalogue de produits** avec stock et des **commandes clients**.

## 1. Architecture

```
                         Client (navigateur, Postman, Swagger UI)
                                          │
                                          ▼
                         ┌──────────────────────────────────┐
                         │  proxy-service (API Gateway) 8083│  point d'entrée unique
                         └───────────────┬──────────────────┘
                     lb://produit-service│ lb://commande-service
              ┌──────────────────────────┴─────────────────────────┐
              ▼                                                    ▼
┌───────────────────────────┐        OpenFeign         ┌───────────────────────────┐
│ produit-service     8081  │ ◄──────────────────────── │ commande-service    8082  │
│ catalogue + stock         │ ─────────────────────────►│ commandes clients         │
│ MongoDB  (produitDB)      │        OpenFeign         │ MySQL   (commandeDB)      │
└───────────────────────────┘                          └───────────────────────────┘
              │  s'enregistrent / cherchent les autres services   │
              ▼                                                    ▼
┌───────────────────────────┐                          ┌───────────────────────────┐
│ discovery-service   8761  │                          │ config-service      8888  │
│ Eureka Server             │                          │ Config Server (dépôt Git  │
│                           │                          │ MyConfig)                 │
└───────────────────────────┘                          └───────────────────────────┘
       Tous les services lisent leur configuration dans config-service au démarrage.
```

| Microservice        | Rôle                                   | Port | Base de données      |
|---------------------|----------------------------------------|------|----------------------|
| `config-service`    | Config Server (configuration centralisée) | 8888 | —                 |
| `discovery-service` | Eureka Server (enregistrement / découverte) | 8761 | —               |
| `proxy-service`     | API Gateway (routage, point d'entrée unique) | 8083 | —              |
| `produit-service`   | Métier : catalogue des produits, stock | 8081 | **MongoDB** `produitDB` |
| `commande-service`  | Métier : commandes des clients          | 8082 | **MySQL** `commandeDB`  |

> Le port 8080 n'est pas utilisé : sur ce PC il est déjà occupé par Oracle (`tnslsnr`).

Versions : Java 17+, Spring Boot 3.5.16, Spring Cloud 2025.0.3, SpringDoc 2.8.17.

## 2. Démarrage

### Prérequis
* JDK 17 ou plus (testé avec JDK 21). Maven n'est pas nécessaire : le projet contient le wrapper `mvnw`.
* MongoDB et MySQL : le plus simple est Docker Desktop :
  ```powershell
  docker compose up -d
  ```
  Si vous utilisez MySQL de **XAMPP** (root sans mot de passe), démarrez-le depuis XAMPP et lancez seulement MongoDB : `docker compose up -d mongodb`.
  La base `commandeDB` est créée automatiquement (`createDatabaseIfNotExist=true`).

### Ordre de démarrage (important)
1. `config-service` — les autres services lisent leur configuration au démarrage
2. `discovery-service`
3. `produit-service`, `commande-service`
4. `proxy-service`

Depuis IntelliJ : lancer les classes `*Application` dans cet ordre.
Depuis VS Code (extensions « Extension Pack for Java » et « Spring Boot Extension Pack ») : ouvrir le dossier `gestion-commandes`,
onglet **Run and Debug**, choisir `1 - config-service`, `2 - discovery-service`… (fichier `.vscode/launch.json`) et cliquer ▶ pour chacun, dans l'ordre.
Ou en une commande (une fenêtre par service) :
```powershell
.\demarrer-tout.ps1
```

Après le démarrage, il faut attendre **~30 secondes** avant que la Gateway et OpenFeign « voient » un service
(Eureka et le cache du LoadBalancer se rafraîchissent toutes les 30 s). Pendant ce délai, une réponse 503 est normale.

### Données de démonstration
Les deux bases sont alimentées automatiquement au premier démarrage (classes `config/DataInitializer`, uniquement si la base est vide) :
* MongoDB : 10 produits `P001` … `P010` (`P005` et `P008` ont un stock faible, `P010` est en rupture de stock)
* MySQL : 12 commandes de 6 clients (statuts `LIVREE`, `EN_COURS`, `ANNULEE`) qui font référence à ces produits

Pour repartir de zéro : `docker compose down -v` puis `docker compose up -d` (les données seront réinsérées au démarrage des services).

## 3. URLs de la démonstration

| Quoi | URL |
|------|-----|
| Tableau de bord Eureka | http://localhost:8761 |
| Configuration servie par le Config Server | http://localhost:8888/produit-service/default , http://localhost:8888/commande-service/default |
| Swagger agrégé (via la Gateway, liste déroulante en haut à droite) | http://localhost:8083/swagger-ui.html |
| Swagger de chaque service | http://localhost:8081/swagger-ui.html , http://localhost:8082/swagger-ui.html |
| Routes de la Gateway | http://localhost:8083/actuator/gateway/routes |

Le fichier [demo.http](demo.http) contient toutes les requêtes de la démonstration (exécutables dans IntelliJ ou VS Code avec l'extension REST Client).

## 4. API REST

### produit-service (`/produits`)
| Méthode | Chemin | Description |
|---|---|---|
| GET | `/produits` | tous les produits |
| GET | `/produits/{id}` | un produit (404 `ProduitNotFoundException`) |
| GET | `/produits/categorie/{categorie}` | par catégorie |
| GET | `/produits/recherche?nom=...` | recherche par mot-clé |
| GET | `/produits/prix?min=..&max=..` | par tranche de prix |
| GET | `/produits/stock-faible` | stock ≤ seuil (seuil lu dans le Config Server) |
| GET | `/produits/{id}/commandes` | **OpenFeign** → produit + ses commandes + statistiques de vente |
| POST | `/produits` | ajouter (id généré `P011`, …) |
| PUT | `/produits/{id}` | modifier |
| DELETE | `/produits/{id}` | **OpenFeign** → refusé si le produit est dans des commandes (409 `ProduitDejaCommandeException`) |
| PUT | `/produits/{id}/stock/diminuer?quantite=` | appelé par commande-service (409 `StockInsuffisantException`) |
| PUT | `/produits/{id}/stock/augmenter?quantite=` | réapprovisionnement / annulation de commande |
| GET | `/produits/infos` | valeurs `global` et `me` lues depuis le Config Server |

### commande-service (`/commandes`)
| Méthode | Chemin | Description |
|---|---|---|
| GET | `/commandes` | toutes les commandes |
| GET | `/commandes/{id}` | une commande (404 `CommandeNotFoundException`) |
| GET | `/commandes/{id}/details` | **OpenFeign** → commande + détails complets du produit |
| GET | `/commandes/produit/{produitId}` | commandes d'un produit (utilisé par produit-service via Feign) |
| GET | `/commandes/client/{nomClient}` | commandes d'un client |
| GET | `/commandes/statut/{statut}` | `EN_COURS`, `LIVREE`, `ANNULEE` |
| POST | `/commandes` | **OpenFeign** → passer une commande (vérifie produit + stock, diminue le stock) |
| PUT | `/commandes/{id}/annuler` | **OpenFeign** → annule et remet la quantité en stock |
| PUT | `/commandes/{id}/livrer` | marque la commande livrée |
| DELETE | `/commandes/{id}` | supprime (refusé si `EN_COURS`) |
| GET | `/commandes/infos` | valeurs lues depuis le Config Server |

Exemple de corps pour `POST /commandes` :
```json
{ "produitId": "P006", "nomClient": "Ahmed Ben Ali", "quantite": 3 }
```

## 5. Communication OpenFeign — scénarios

**Scénario 1 : passer une commande** (`POST /commandes`, commande-service → produit-service)
1. `ProduitClient.getProduit(id)` → `GET produit-service/produits/{id}` (404 → `ProduitIntrouvableException`)
2. contrôle du stock (insuffisant → `StockInsuffisantException`)
3. `ProduitClient.diminuerStock(id, quantite)` → le stock baisse dans MongoDB
4. la commande est enregistrée dans MySQL avec le prix du moment ; la réponse contient le produit mis à jour

**Scénario 2 : détails d'une commande** (`GET /commandes/{id}/details`) — la commande (MySQL) est enrichie avec le produit (MongoDB).

**Scénario 3 : annuler une commande** (`PUT /commandes/{id}/annuler`) — `ProduitClient.augmenterStock` remet la quantité en stock.

**Scénario 4 : statistiques d'un produit** (`GET /produits/{id}/commandes`, produit-service → commande-service) — nombre de commandes, quantité vendue, chiffre d'affaires.

**Scénario 5 : suppression protégée** (`DELETE /produits/{id}`) — produit-service demande à commande-service si le produit a été commandé.

Comment ça marche : `@EnableFeignClients` + une interface `@FeignClient(name = "produit-service")`.
Le nom est celui enregistré dans Eureka : Feign demande l'adresse réelle à Eureka (Spring Cloud LoadBalancer), aucune URL n'est écrite en dur.

## 6. Gestion des exceptions

Chaque service a un `GlobalExceptionHandler` annoté `@RestControllerAdvice` (= `@ControllerAdvice` + `@ResponseBody`) avec des méthodes `@ExceptionHandler`.
Toutes les erreurs renvoient le même format JSON :
```json
{ "status": 409, "erreur": "Conflict", "message": "Stock insuffisant pour le produit 'Disque SSD Kingston 1 To' : disponible = 0, demandé = 1",
  "chemin": "/commandes", "timestamp": "2026-12-09T09:05:36" }
```

| Service | Exception personnalisée | HTTP | Exemple pour la démo |
|---|---|---|---|
| produit | `ProduitNotFoundException` | 404 | `GET /produits/P999` |
| produit | `StockInsuffisantException` | 409 | `PUT /produits/P010/stock/diminuer?quantite=1` |
| produit | `ProduitDejaCommandeException` | 409 | `DELETE /produits/P001` |
| commande | `CommandeNotFoundException` | 404 | `GET /commandes/999` |
| commande | `ProduitIntrouvableException` | 404 | `POST /commandes` avec `"produitId":"P999"` |
| commande | `StockInsuffisantException` | 409 | `POST /commandes` avec `"produitId":"P010"` |
| commande | `CommandeStatutInvalideException` | 409 | `PUT /commandes/1/annuler` (commande déjà livrée) |
| commande | `ServiceIndisponibleException` | 503 | arrêter produit-service puis `POST /commandes` |

Les erreurs de validation (`@Valid`, ex. quantité négative) renvoient 400 avec la liste des champs invalides.

**Erreurs à travers OpenFeign** : quand produit-service répond 404 ou 409, Feign appelle `ProduitFeignErrorDecoder`
(déclaré dans `ProduitClientConfig`), qui lit le message JSON et lève l'exception personnalisée correspondante dans commande-service.
Si produit-service est arrêté, la réponse est 503 au lieu d'une erreur 500.

## 7. Config Server

* Le dépôt de configuration est `config-service/src/main/resources/MyConfig` (un **dépôt Git**, branche `master`) :
  * `application.properties` : propriétés communes (Eureka, `global`, Actuator)
  * `<nom-du-service>.properties` : propriétés propres à chaque service (port, base de données, routes de la Gateway…)
* Chaque service ne garde localement que `spring.application.name` et `spring.config.import=configserver:http://localhost:8888`.
  L'import n'est **pas** `optional:` : si le Config Server est arrêté, le service refuse de démarrer au lieu de démarrer
  avec une configuration incomplète (mauvais port, pas de base de données).
* **Après une modification dans MyConfig il faut faire un commit**, sinon le Config Server ne la voit pas :
  ```powershell
  cd config-service/src/main/resources/MyConfig; git add .; git commit -m "maj config"
  ```
* Démo de rechargement à chaud : modifier `me=` dans `produit-service.properties`, faire un commit, puis
  `POST http://localhost:8081/actuator/refresh` → `GET /produits/infos` affiche la nouvelle valeur sans redémarrer (`@RefreshScope`).

> Si vous mettez tout le projet sur GitHub, le dossier `MyConfig` (qui est lui-même un dépôt Git) ne sera pas envoyé avec le reste.
> Partagez plutôt le projet en .zip (le dossier caché `.git` de MyConfig est alors inclus), ou supprimez `MyConfig/.git`
> avant de pousser, puis refaites `git init -b master`, `git add .` et `git commit` dans MyConfig après le clonage.

## 8. API Gateway

Deux façons de router, toutes deux définies dans `MyConfig/proxy-service.properties` :
* **Routes explicites** : `http://localhost:8083/produits/**` → `lb://produit-service`, `http://localhost:8083/commandes/**` → `lb://commande-service`
* **Discovery locator** (comme dans le TP) : `http://localhost:8083/produit-service/produits` (le nom Eureka du service sert de préfixe)

`lb://` signifie que la Gateway demande à Eureka l'adresse du service et répartit la charge s'il y a plusieurs instances.
