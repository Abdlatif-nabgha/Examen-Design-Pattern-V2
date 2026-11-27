# Examen Design Pattern V2 — Rapport de conception

## 1. Objectif et périmètre

Le prototype modélise un réseau de neurones Java composé de couches, de neurones et de connexions pondérées. Il met en œuvre les patterns Strategy, Adapter, State, Observer et Decorator, ainsi que la journalisation et le contrôle d'accès avec Spring AOP.

Le diagramme UML correspondant est fourni dans [`diagramme-classes.puml`](diagramme-classes.puml).

**Limite fonctionnelle importante :** `fit(Runnable)` orchestre le cycle d'état et exécute le traitement fourni, mais le projet ne contient pas encore d'algorithme d'apprentissage (descente de gradient, rétropropagation ou mise à jour des poids). Les poids des connexions restent donc fixes.

## 2. Architecture et conception

### Organisation des packages

| Package | Responsabilité |
|---|---|
| `com.bank.activation` | Stratégies d'activation et adaptation de l'ancienne interface |
| `com.bank.model` | Réseau, neurones, connexions et interface d'opérations |
| `com.bank.model.layer` | Couches et décorateur de couche |
| `com.bank.model.state` | États et comportements autorisés du réseau |
| `com.bank.observer` | Contrat des observateurs de transitions |
| `com.bank.aop` | Proxy Spring AOP, journalisation et autorisation |
| `com.bank.security` | Rôles, contexte de sécurité et erreur d'accès refusé |

### Modèle du calcul

Une connexion relie un neurone source à un neurone destination et valide un poids fini dans l'intervalle `[0.0, 1.0]`. Pour chaque neurone d'une couche non-entrée, le calcul est :

```text
S = biais + somme(poids_i * sortie_source_i)
sortie = fonctionActivation(S)
```

Le premier élément du réseau doit être une `InputLayer` et le réseau doit contenir au moins une couche supplémentaire. Les connexions entre neurones sont explicites : elles ne sont pas créées automatiquement par le constructeur du réseau.

### Patterns demandés

| Exigence | Pattern / mécanisme | Mise en œuvre |
|---|---|---|
| a. Fonctions d'activation interchangeables | Strategy | `ActivationFunction`, `IdentityActivation`, `SigmoidActivation`; une stratégie peut être remplacée sur un neurone. |
| b. Ancienne fonction incompatible | Adapter | `LegacyActivationAdapter` adapte `LegacyActivationFunction.calculate` à `ActivationFunction.activate`. |
| c. États du réseau | State | `ConstructionState`, `TrainingState`, `TrainedState` contrôlent `train`, `fit` et `predict`. |
| d. Notification des changements d'état | Observer | `NeuralNetwork` notifie les `StateObserver` lors d'une transition effective. |
| e. Fonctionnalité ajoutée à une couche | Decorator | `LoggingLayerDecorator` enveloppe un `Layer` et journalise les sorties sans changer le résultat. |
| f. Journalisation transversale | Spring AOP | `LoggingAspect` intercepte les appels via le proxy, journalise entrée/sortie et exceptions sans exposer les données d'entrée. |
| g. Sécurité transversale | Spring AOP + rôles | `SecurityAspect` vérifie `@RequiresRole`; `TRAINER` est requis pour `train`/`fit`, `PREDICTOR` pour `predict`. |

### Transitions d'état

```text
Construction --train() ou début de fit()--> Training
Training --fin réussie de fit()-----------> Trained
Training --exception pendant fit()--------> état précédent
Trained --train() ou début de fit()-------> Training
```

La prédiction est interdite tant que l'état n'est pas `Trained`, y compris pendant un entraînement. `train()` démarre uniquement la transition d'état; `fit(Runnable)` exécute le traitement fourni et termine le cycle. La notification est déclenchée pour les transitions effectives.

### Sécurité et journalisation AOP

Créer un proxy avec `NeuralNetworkAopProxy.create(network, logger)` retourne `NeuralNetworkOperations`, auquel les aspects sont appliqués. L'application doit utiliser cette interface proxy comme point d'entrée ; appeler directement l'objet `NeuralNetwork` contourne les interceptors AOP. Le `SecurityContext` fournit les rôles du thread courant avec un scope `AutoCloseable`, ce qui permet leur restauration même en cas d'exception.

Exemple d'utilisation :

```java
NeuralNetworkOperations operations =
    NeuralNetworkAopProxy.create(network, System.out::println);

try (SecurityContext.Scope ignored = SecurityContext.withRoles("TRAINER")) {
    operations.fit(() -> {
        // Fournir ici l'algorithme d'apprentissage.
    });
}

try (SecurityContext.Scope ignored = SecurityContext.withRoles("PREDICTOR")) {
    double[] result = operations.predict(input);
}
```

Le proxy logue les méthodes exposées par `NeuralNetworkOperations`. Les opérations sensibles sont annotées sur cette interface. Il s'agit d'un mécanisme pédagogique de contrôle d'accès en mémoire, et non d'un système d'authentification de production.

### Améliorations possibles

Un `Builder` pourrait simplifier la construction des couches et connexions; une factory pourrait créer des couches ou fonctions d'activation. Ces extensions ne sont pas incluses dans le périmètre implémenté.

## 3. Tests

Les tests automatisés couvrent :

- le calcul pondéré et l'application/remplacement de stratégies d'activation;
- l'adaptateur legacy et la validation des poids;
- les états initiaux, la prédiction interdite avant entraînement, les transitions et la restauration après échec;
- les notifications des observateurs;
- le maintien du résultat et le journal de `LoggingLayerDecorator`;
- les rôles AOP autorisés/refusés et les journaux d'entrée, de sortie et d'erreur.

Résultat de `mvn test` : **11 tests exécutés, 0 échec, 0 erreur**.

Ces tests vérifient le modèle et les mécanismes de patterns; ils ne démontrent pas la convergence d'un entraînement, puisqu'aucun algorithme d'apprentissage n'est encore fourni.
