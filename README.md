# SmartLogTrack — Entrepôt Service

Service d'entrepôt (réception, disponibilité des slots, placement physique, analytics) avec backend Spring Boot + PostgreSQL et frontend React.

## Contenu
- Architecture & fonctionnalités
- Prérequis
- Démarrage rapide (Docker ou local)
- Comptes / URLs utiles
- Scénario de démo (5 minutes)
- Développement & scripts
- Observabilité
- Dépannage

## Architecture & fonctionnalités
- Backend: Spring Boot (Java 17), JPA (PostgreSQL), Validation, Spring Security (Basic Auth), Actuator, Flyway
- Frontend: React (Create React App), thème pro, dashboard admin + pages opérateur
- Kafka: optionnel (fourni séparément via docker-compose pour zookeeper/kafka si besoin)

Fonctionnalités clés:
- Réception d'un colis (référence + taille)
- Consultation des slots disponibles par taille
- Placement physique d'un colis dans un slot
- Analytics de structure (dashboard admin)

## Prérequis
- Docker + Docker Compose
- Ou en local: Java 17 + Maven, Node.js 18 LTS + npm, PostgreSQL 16+

## Démarrage rapide

### Option A — Docker (backend + base de données)
```bash
cd D:\\entrepot-service
# construit et lance l'app + PostgreSQL
docker compose -f docker-compose.app.yml up --build -d
```
- Backend: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui/index.html
- Actuator: http://localhost:8080/actuator
- Prometheus: http://localhost:8080/actuator/prometheus

Lancer le frontend (dans un autre terminal):
```bash
cd D:\\entrepot-service\\frontend-entrepot
npm install
npm start
```
- Frontend: http://localhost:3000

### Option B — Local (sans Docker)
1) PostgreSQL local (config par défaut):
- DB: smartlogtrack_entrepot_db
- USER: postgres
- PASS: Goui3006

2) Backend:
```bash
cd D:\\entrepot-service
# lancer sans tests
./mvnw.cmd spring-boot:run -DskipTests
```

3) Frontend (Node 18 LTS recommandé):
```bash
cd D:\\entrepot-service\\frontend-entrepot
npm install
npm start
```

Variables ENV (backend) — via `application.yml`:
- DB_HOST (def: localhost)
- DB_PORT (def: 5432)
- DB_NAME (def: smartlogtrack_entrepot_db)
- DB_USER (def: postgres)
- DB_PASSWORD (def: Goui3006)

## Comptes / URLs utiles
- Auth Basic HTTP (backend):
  - admin / admin123
  - agent / agent123
- API base: `http://localhost:8080/api`
- Swagger: `http://localhost:8080/swagger-ui/index.html`
- Actuator: `http://localhost:8080/actuator`
- Frontend opérateur: `http://localhost:3000`
- Frontend admin (dashboard): `http://localhost:3000/admin`

Endpoints principaux:
- Recevoir colis: `POST /api/entrepots/{entrepotId}/reception`
- Slots disponibles: `GET /api/entrepots/slots/disponibles?size=SMALL|MEDIUM|LARGE|EXTRA_LARGE`
- Entrée/placement: `POST /api/entrepots/{entrepotId}/entree`
- Analytics: `GET /api/entrepots/{entrepotId}/structure-analytique`

## Scénario de démo (5 minutes)
1) Ouvrir Swagger et montrer les endpoints
2) Réceptionner un colis
```bash
# Auth Basic admin:admin123
curl -u admin:admin123 -H "Content-Type: application/json" \
  -d '{"reference":"COLIS-123","size":"MEDIUM"}' \
  http://localhost:8080/api/entrepots/1/reception
```
3) Voir slots disponibles
```bash
curl "http://localhost:8080/api/entrepots/slots/disponibles?size=MEDIUM"
```
4) Placer le colis (exemple de payload)
```bash
curl -u admin:admin123 -H "Content-Type: application/json" \
  -d '{"colisId":1, "slotId":3, "commentaire":"Fragile"}' \
  http://localhost:8080/api/entrepots/1/entree
```
5) Ouvrir le dashboard admin (`/admin`) → KPI + graphique disponibilité par taille

## Développement & scripts
- Build backend: `./mvnw.cmd clean package`
- Tests backend: `./mvnw.cmd test`
- Lancer backend: `./mvnw.cmd spring-boot:run`
- Lancer frontend: `npm start` (dossier `frontend-entrepot`)

Migrations DB (Flyway):
- Emplacement: `src/main/resources/db/migration`
- Baseline: `V1__baseline.sql`

## Observabilité
- Actuator: `/actuator`, `/actuator/health`, `/actuator/prometheus`
- Micrometer Prometheus déjà activé (exposition via Actuator)

## Dépannage
- Frontend « MODULE_NOT_FOUND » / incompatibilité CRA:
  - Utiliser Node.js 18 LTS (ou 20 LTS). Avec nvm-windows:
    - `nvm install 18.20.4 && nvm use 18.20.4`
  - Puis: `rmdir /s /q node_modules && del package-lock.json && npm install`
- Auth 401 sur endpoints protégés:
  - Ajouter l’auth Basic (admin/admin123) dans vos appels (Swagger permet d’entrer les creds).
- DB connexion échouée:
  - Vérifier `DB_HOST/PORT/NAME/USER/PASSWORD` ou utiliser `docker-compose.app.yml`.
- Ports en conflit:
  - Backend: 8080, Frontend: 3000, PostgreSQL: 5432 (modifiables si besoin).

## Licence
Usage académique / démo.
# SmartLogTrack-Entrepot_Sevice
