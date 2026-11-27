# 🛗 Ascenseur intelligent – Simulation multithread en Java

Simulation d'un ascenseur qui dessert un immeuble de **5 étages** (0 à 4). Des passagers apparaissent en continu, attendent à leur étage et sont transportés vers leur destination, le tout affiché en temps réel dans une interface **Swing**.

Le cœur du projet est la **programmation concurrente** : l'ascenseur, la génération des passagers et l'interface tournent chacun dans leur propre thread et partagent les mêmes données de façon synchronisée.

## ✨ Fonctionnalités

| Fonction | Description |
|---|---|
| Génération de passagers | Un nouveau passager toutes les 1,5 s, avec un étage de départ et une destination aléatoires (toujours différents) |
| Files d'attente par étage | Chaque étage a sa propre file (FIFO), protégée par synchronisation |
| Déplacement de l'ascenseur | Balayage haut / bas entre le rez-de-chaussée et le 4e étage, 1 s par étage |
| Embarquement intelligent | Seuls les passagers qui vont dans le sens de la marche montent à bord |
| Capacité limitée | 4 passagers maximum dans la cabine, gérés par un sémaphore |
| Interface temps réel | Fenêtre Swing rafraîchie toutes les 0,5 s : nombre de personnes en attente par étage et position de l'ascenseur |

## 🧵 Concepts de concurrence utilisés

| Concept Java | Rôle dans le projet |
|---|---|
| `Thread` / `Runnable` | L'ascenseur et le générateur de passagers tournent en parallèle |
| `ExecutorService` (pool de 10 threads) | Chaque passager est une tâche qui rejoint la file de son étage |
| `synchronized` + `notifyAll()` | Accès sûr aux files d'attente partagées entre threads |
| `Semaphore(4)` | Limite la capacité de la cabine : `tryAcquire()` à l'entrée, `release()` à la sortie |
| `SwingUtilities.invokeLater` + `javax.swing.Timer` | Création et mise à jour de l'interface dans le thread graphique |

## 🏗️ Architecture

| Classe | Responsabilité |
|---|---|
| `Main` | Point d'entrée : crée l'immeuble, lance l'ascenseur, le générateur de passagers et l'interface |
| `Immeuble` | Contient les 5 étages |
| `Etage` | Numéro de l'étage et file d'attente des passagers |
| `Personne` | Passager (id, étage de départ, destination) ; s'ajoute à la file de son étage |
| `Ascenseur` | Boucle principale : dépose les passagers arrivés, embarque ceux qui vont dans le bon sens, change d'étage |
| `GUI` | Fenêtre Swing qui affiche l'état de chaque étage et la position de l'ascenseur |

## ▶️ Lancer le projet

Prérequis : **Java 8 ou plus récent**.

```bash
git clone https://github.com/seyidmedsalem/ascenseur-intelligent.git
cd ascenseur-intelligent
javac *.java
java Main
```

Le projet peut aussi être ouvert directement dans **IntelliJ IDEA**.

## 🚀 Pistes d'amélioration

- Afficher le contenu de la cabine et le sens de déplacement dans l'interface
- Gérer plusieurs ascenseurs avec un algorithme de répartition des appels
- Ajouter des statistiques : temps d'attente moyen, nombre de passagers transportés
- Arrêter proprement les threads à la fermeture de la fenêtre

---

👤 **Seyid Cheikh** · [LinkedIn](https://www.linkedin.com/in/seyid-cheikh) · [GitHub](https://github.com/seyidmedsalem)
