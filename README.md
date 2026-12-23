# 🛗 Ascenseur intelligent

Simulation d'un immeuble à plusieurs ascenseurs, en **Java** et **Swing**, sans aucune dépendance à l'exécution.
Chaque cabine tourne dans son propre thread, et un algorithme prédictif choisit la meilleure cabine pour chaque passager.

![Démonstration de la simulation](docs/demo.gif)

> Chaque rond est un passager : le chiffre est sa destination (R pour le rez-de-chaussée), la couleur celle de sa cabine.

## ✨ Fonctionnalités

- **Plusieurs cabines** et trois stratégies de répartition, modifiables en direct
- **Interface animée** : contenu des cabines, sens de déplacement, portes, files d'attente
- **Appel manuel** : un clic sur l'étage de départ, un clic sur celui d'arrivée
- **Statistiques en direct** : passagers transportés, attente moyenne et maximale
- **Trois profils de trafic** : mixte, matin (tout le monde monte), soir (tout le monde descend)
- **Pause et accélération** jusqu'à ×10

## 📊 Quelle stratégie est la meilleure ?

Même trafic pour chaque stratégie : 8 étages, 3 cabines de 4 places, 5 000 passagers. Attente moyenne avant de monter :

| Stratégie | Principe | Mixte | Matin | Soir |
|---|---|---|---|---|
| Tour de rôle | Chaque cabine à son tour | 5,9 s | 6,4 s | 6,5 s |
| Plus proche | La cabine la plus près de l'appel | 4,8 s | 7,9 s | 7,4 s |
| **Prédictive** | Simule la suite de chaque trajet et choisit le moins coûteux pour tous | **3,2 s** | **3,9 s** | **4,4 s** |

La « plus proche » est la moins bonne le matin et le soir : elle ne regarde que la distance, pas si la cabine est déjà chargée.
Résultats en secondes simulées (1 s par étage ou par arrêt), reproductibles avec `--comparer`.

## ▶️ Lancer le projet

Prérequis : **JDK 17** et **Maven 3.9+**.

```bash
git clone https://github.com/seyidmedsalem/ascenseur-intelligent.git
cd ascenseur-intelligent
mvn package
java -jar target/ascenseur.jar
```

| Option | Rôle | Défaut |
|---|---|---|
| `--etages N` | Nombre d'étages (2 à 12) | 8 |
| `--cabines N` | Nombre de cabines (1 à 5) | 3 |
| `--capacite N` | Places par cabine (1 à 8) | 4 |
| `--comparer` | Compare les stratégies dans le terminal | |

## 🧵 Concurrence

| Outil Java | Rôle |
|---|---|
| Un `Thread` par cabine, un pour le trafic | Les cabines avancent indépendamment |
| `ReentrantLock` | Un seul verrou protège tout l'état partagé |
| `Condition` | Une cabine sans appel dort, sans consommer de processeur, et se réveille au prochain appel |
| `record` immuables | L'interface lit une photo cohérente de l'immeuble, sans bloquer les cabines |
| Interruption et `join` | Tous les threads s'arrêtent à la fermeture de la fenêtre |

## 🏗️ Architecture

```
com.seyid.ascenseur
├── modele/       Règles, sans thread : Cabine (algorithme LOOK), Strategie, Immeuble (état partagé)
├── simulation/   Threads, horloge accélérable, trafic, comparatif
└── ui/           Interface Swing
```

Le modèle ne connaît ni les threads ni l'interface : il se teste seul, et la stratégie prédictive peut simuler
l'avenir d'une cabine sur une simple copie.

## ✅ Tests

```bash
mvn verify
```

Ils vérifient la capacité des cabines, qu'aucun passager n'est oublié, qu'aucun appel n'est perdu quand huit threads
appellent en même temps, et que la stratégie prédictive bat les deux autres. GitHub Actions les relance à chaque push.

---

👤 **Seyid Cheikh** · [LinkedIn](https://www.linkedin.com/in/seyid-cheikh) · [GitHub](https://github.com/seyidmedsalem)
