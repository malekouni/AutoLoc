# Atelier 10 - Spring AOP - Endpoints de Test

## 🎯 Objectif
Mettre en place trois aspects transversaux avec Spring AOP :
1. **LoggingAspect** - Journalisation des appels de méthodes
2. **PerformanceAspect** - Mesure du temps d'exécution
3. **ExceptionHandlingAspect** - Gestion des exceptions

---

## 📋 Endpoints de Test

### 1️⃣ Test de Journalisation (LoggingAspect)

**GET** `http://localhost:8080/api/vehicules/1`

**Description :**  
Appelle la méthode `findById(Long id)` du service `VehiculeServiceImpl`.

**Vérifications dans les logs :**
```
Appel de findById avec les paramètres : [1]
Temps d'exécution de findById : 45 ms
Fin d'exécution de findById
```

**Éléments à observer :**
- ✅ Le nom de la méthode appelée (`findById`)
- ✅ La valeur du paramètre (`[1]`)
- ✅ Le message de fin d'exécution

---

### 2️⃣ Test de Performance (PerformanceAspect)

**GET** `http://localhost:8080/api/vehicules/test-performance`

**Description :**  
Exécute une méthode temporaire qui fait une boucle pendant environ **1,5 seconde** pour dépasser le seuil de 1000 ms.

**Réponse attendue :**
```json
"Test terminé. Nombre d'itérations : 150000000"
```

**Vérifications dans les logs :**
```
Appel de testerPerformanceAOP avec les paramètres : []
Temps d'exécution de testerPerformanceAOP : 1523 ms
ALERTE PERFORMANCE : testerPerformanceAOP a dépassé 1000 ms
Fin d'exécution de testerPerformanceAOP
```

**Éléments à observer :**
- ✅ Le temps d'exécution est **supérieur à 1000 ms**
- ✅ Le message **`ALERTE PERFORMANCE`** apparaît en **WARN**
- ✅ LoggingAspect s'exécute également (avant/après)

---

### 3️⃣ Test de Gestion des Exceptions (ExceptionHandlingAspect)

**GET** `http://localhost:8080/api/agences/test-exception`

**Description :**  
Déclenche volontairement une `IllegalStateException` dans le service `AgenceServiceImpl`.

**Réponse attendue :**
```json
{
  "timestamp": "2026-12-09T16:30:15.123Z",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Exception volontaire pour tester ExceptionHandlingAspect",
  "path": "/api/agences/test-exception"
}
```

**Vérifications dans les logs :**
```
Appel de testerExceptionAOP avec les paramètres : []
Temps d'exécution de testerExceptionAOP : 2 ms
Exception dans la méthode testerExceptionAOP : Exception volontaire pour tester ExceptionHandlingAspect
Fin d'exécution de testerExceptionAOP
```

**Éléments à observer :**
- ✅ Le nom de la méthode (`testerExceptionAOP`)
- ✅ Le message de l'exception en **ERROR**
- ✅ La stack trace complète de l'exception
- ✅ LoggingAspect et PerformanceAspect s'exécutent également

---

## 🔍 Comment fonctionnent les Aspects ?

### **LoggingAspect**
- **@Before** : S'exécute **avant** chaque méthode de service
- **@After** : S'exécute **après** chaque méthode de service (succès ou échec)

### **PerformanceAspect**
- **@Around** : Entoure l'exécution de la méthode
- Mesure le temps avec `System.currentTimeMillis()`
- Alerte si le temps > 1000 ms

### **ExceptionHandlingAspect**
- **@AfterThrowing** : S'exécute **seulement si** une exception est levée
- Capture l'exception et l'affiche dans les logs
- N'empêche pas l'exception de remonter au contrôleur

---

## 📊 Ordre d'Exécution des Aspects

Pour une méthode normale (sans exception) :
```
1. LoggingAspect @Before  → "Appel de..."
2. PerformanceAspect @Around (début) → Chronomètre démarre
3. ► Méthode métier s'exécute
4. PerformanceAspect @Around (fin) → "Temps d'exécution..."
5. LoggingAspect @After → "Fin d'exécution de..."
```

Pour une méthode qui lève une exception :
```
1. LoggingAspect @Before  → "Appel de..."
2. PerformanceAspect @Around (début) → Chronomètre démarre
3. ► Méthode métier s'exécute
4. ► Exception levée !
5. ExceptionHandlingAspect @AfterThrowing → "Exception dans la méthode..."
6. PerformanceAspect @Around (finally) → "Temps d'exécution..."
7. LoggingAspect @After → "Fin d'exécution de..."
8. ► Exception remonte au GlobalExceptionHandler
```

---

## 🧪 Scénarios de Test Complets

### **Scénario 1 : Méthode normale**
```bash
GET http://localhost:8080/api/vehicules/1
```
✅ Les 3 aspects s'exécutent sauf ExceptionHandlingAspect  
✅ Temps < 1000 ms donc pas d'alerte performance

### **Scénario 2 : Méthode lente**
```bash
GET http://localhost:8080/api/vehicules/test-performance
```
✅ Les 3 aspects s'exécutent sauf ExceptionHandlingAspect  
✅ Temps > 1000 ms donc **ALERTE PERFORMANCE**

### **Scénario 3 : Méthode avec exception**
```bash
GET http://localhost:8080/api/agences/test-exception
```
✅ **Tous les 3 aspects s'exécutent**  
✅ ExceptionHandlingAspect intercepte l'exception  
✅ Le client reçoit une erreur 500

---

## ⚠️ Points d'Attention

### **1. Pointcut Expression**
```java
execution(* tn.esprit.tpautoloc.service..*(..))
```
- `*` = n'importe quel type de retour
- `tn.esprit.tpautoloc.service..` = package service et sous-packages
- `*(..)` = n'importe quelle méthode avec n'importe quels paramètres

### **2. Les aspects ne s'appliquent QUE aux services**
❌ Les aspects ne s'exécutent **PAS** sur les contrôleurs  
✅ Les aspects s'exécutent sur `@Service` classes

### **3. Les méthodes de test sont temporaires**
⚠️ **À supprimer après les tests :**
- `VehiculeServiceImpl.testerPerformanceAOP()`
- `VehiculeController.testerPerformanceAOP()`
- `AgenceServiceImpl.testerExceptionAOP()`
- `AgenceController.testerExceptionAOP()`

---

## 🧹 Nettoyage après les Tests

**À supprimer :**
```java
// Dans IVehiculeService
long testerPerformanceAOP();

// Dans VehiculeServiceImpl
@Override
public long testerPerformanceAOP() { ... }

// Dans VehiculeController
@GetMapping("/test-performance")
public ResponseEntity<String> testerPerformanceAOP() { ... }

// Dans IAgenceService
void testerExceptionAOP();

// Dans AgenceServiceImpl
@Override
public void testerExceptionAOP() { ... }

// Dans AgenceController
@GetMapping("/test-exception")
public ResponseEntity<Void> testerExceptionAOP() { ... }
```

**À conserver :**
- ✅ `LoggingAspect`
- ✅ `PerformanceAspect`
- ✅ `ExceptionHandlingAspect`

---

## 📦 Livrables Attendus

✅ 3 classes d'aspect : `LoggingAspect`, `PerformanceAspect`, `ExceptionHandlingAspect`  
✅ Collection Postman avec les 3 requêtes de test  
✅ Captures d'écran Postman des 3 tests  
✅ Extraits des logs montrant :
- La journalisation des appels
- Le dépassement du seuil de performance
- L'interception de l'exception

---

## 📝 Exemple de Logs Complets

```log
2026-12-09 16:30:12.456  INFO --- Appel de findById avec les paramètres : [1]
2026-12-09 16:30:12.502  INFO --- Temps d'exécution de findById : 46 ms
2026-12-09 16:30:12.503  INFO --- Fin d'exécution de findById

2026-12-09 16:30:25.123  INFO --- Appel de testerPerformanceAOP avec les paramètres : []
2026-12-09 16:30:26.645  INFO --- Temps d'exécution de testerPerformanceAOP : 1522 ms
2026-12-09 16:30:26.646  WARN --- ALERTE PERFORMANCE : testerPerformanceAOP a dépassé 1000 ms
2026-12-09 16:30:26.647  INFO --- Fin d'exécution de testerPerformanceAOP

2026-12-09 16:30:35.789  INFO --- Appel de testerExceptionAOP avec les paramètres : []
2026-12-09 16:30:35.792  INFO --- Temps d'exécution de testerExceptionAOP : 3 ms
2026-12-09 16:30:35.793  ERROR --- Exception dans la méthode testerExceptionAOP : Exception volontaire pour tester ExceptionHandlingAspect
java.lang.IllegalStateException: Exception volontaire pour tester ExceptionHandlingAspect
	at tn.esprit.tpautoloc.service.impl.AgenceServiceImpl.testerExceptionAOP(AgenceServiceImpl.java:95)
	...
2026-12-09 16:30:35.795  INFO --- Fin d'exécution de testerExceptionAOP
```
