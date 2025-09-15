# API de Réception de Colis

Cette documentation décrit l'API pour la réception de colis dans le système d'entrepôt.

## Endpoints Disponibles

### 1. Récupérer tous les slots disponibles
```http
GET /api/parcels/available-slots
```

**Réponse :**
```json
[
  {
    "id": 1,
    "positionCode": "A1",
    "supportedSize": "SMALL",
    "hallName": "Hall A",
    "floorLevel": 1,
    "rowCode": "R1",
    "warehouseName": "Entrepôt Principal"
  },
  {
    "id": 2,
    "positionCode": "B2",
    "supportedSize": "MEDIUM",
    "hallName": "Hall B",
    "floorLevel": 1,
    "rowCode": "R2",
    "warehouseName": "Entrepôt Principal"
  }
]
```

### 2. Récupérer les slots disponibles par taille
```http
GET /api/parcels/available-slots/by-size?size=MEDIUM
```

**Paramètres :**
- `size` : Taille du colis (SMALL, MEDIUM, LARGE, EXTRA_LARGE)

### 3. Vérifier la disponibilité d'un slot
```http
GET /api/parcels/slots/{slotId}/availability
```

**Réponse :**
```json
true
```

### 4. Réceptionner un colis
```http
POST /api/parcels/receive
Content-Type: application/json
```

**Corps de la requête :**
```json
{
  "reference": "COL-2024-001",
  "size": "MEDIUM",
  "slotId": 2,
  "destinataire": "Jean Dupont",
  "expediteur": "Amazon France",
  "commentaire": "Colis fragile - manipuler avec précaution"
}
```

**Réponse (201 Created) :**
```json
{
  "id": 1,
  "reference": "COL-2024-001",
  "size": "MEDIUM",
  "expediteur": "Amazon France",
  "destinataire": "Jean Dupont",
  "commentaire": "Colis fragile - manipuler avec précaution",
  "slotPosition": "B2"
}
```

### 5. Récupérer les tailles de colis disponibles
```http
GET /api/parcels/package-sizes
```

**Réponse :**
```json
["SMALL", "MEDIUM", "LARGE", "EXTRA_LARGE"]
```

## Validation et Règles Métier

### Champs Obligatoires
- `reference` : Référence unique du colis
- `size` : Taille du colis
- `slotId` : ID du slot de destination
- `destinataire` : Nom du destinataire
- `expediteur` : Nom de l'expéditeur
- `commentaire` : Optionnel

### Règles de Compatibilité des Tailles
- Un colis **SMALL** peut aller dans un slot SMALL, MEDIUM, LARGE ou EXTRA_LARGE
- Un colis **MEDIUM** peut aller dans un slot MEDIUM, LARGE ou EXTRA_LARGE
- Un colis **LARGE** peut aller dans un slot LARGE ou EXTRA_LARGE
- Un colis **EXTRA_LARGE** ne peut aller que dans un slot EXTRA_LARGE

### Codes d'Erreur

| Code | Description |
|------|-------------|
| 400 | Données de requête invalides |
| 404 | Slot non trouvé ou non disponible |
| 409 | Incompatibilité de taille colis/slot |
| 500 | Erreur serveur interne |

## Exemples d'Utilisation

### Workflow Complet de Réception

1. **Récupérer les slots disponibles pour une taille spécifique :**
```bash
curl -X GET "http://localhost:8080/api/parcels/available-slots/by-size?size=MEDIUM"
```

2. **Vérifier qu'un slot est toujours disponible :**
```bash
curl -X GET "http://localhost:8080/api/parcels/slots/2/availability"
```

3. **Réceptionner le colis :**
```bash
curl -X POST "http://localhost:8080/api/parcels/receive" \
  -H "Content-Type: application/json" \
  -d '{
    "reference": "COL-2024-001",
    "size": "MEDIUM",
    "slotId": 2,
    "destinataire": "Jean Dupont",
    "expediteur": "Amazon France",
    "commentaire": "Colis fragile"
  }'
```

### Interface Utilisateur Recommandée

1. **Saisie des informations du colis :**
   - Champ texte pour la référence
   - Menu déroulant pour la taille (récupéré via `/package-sizes`)
   - Champ texte pour le destinataire
   - Champ texte pour l'expéditeur
   - Zone de texte pour le commentaire

2. **Sélection du slot :**
   - Après sélection de la taille, charger les slots compatibles via `/available-slots/by-size`
   - Afficher un menu déroulant avec format : `{warehouseName} - {hallName} - Étage {floorLevel} - {rowCode} - {positionCode}`

3. **Validation avant envoi :**
   - Vérifier la disponibilité du slot sélectionné
   - Afficher un message de confirmation avec les détails

## Messages d'Erreur Personnalisés

- **Slot non disponible :** "Le slot avec l'ID {slotId} n'existe pas ou n'est pas disponible"
- **Incompatibilité de taille :** "La taille du colis ({packageSize}) n'est pas compatible avec le slot ({slotSize})"
- **Champ manquant :** "La référence du colis est obligatoire"
