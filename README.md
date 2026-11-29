# Profil développeur interactif

## Description du projet

Dans ce devoir, on affiche la fiche profil d'un étudiant développeur afin de connaître des informations le concernant. La fiche est composée d'un en-tête avec le nom et le titre du développeur, d'une description courte, d'un bouton permettant d'afficher ou de cacher son portfolio (compétences et expériences), et d'une zone de contact avec son mail et son numéro de téléphone.

L'application est maintenant **interactive** : dans le portfolio, l'utilisateur peut :
- **rechercher** une expérience par son titre ou sa description ;
- **filtrer** pour n'afficher que les expériences **terminées** (celles dont les dates ne commencent pas par « Depuis ») ;
- **ajouter ou retirer** une expérience de ses **favoris** ;
- voir le **nombre d'expériences affichées** après recherche et filtrage.
  L'état de l'écran est géré par un **ViewModel** qui l'expose sous la forme d'un **StateFlow**.

## États gérés par l'application

Tous les états de l'écran sont regroupés dans la classe **DeveloperFileUiState** :

| État | Type | Rôle |
|---|---|---|
| `profile` | `ProfilUi` | Les informations du développeur (nom, titre, description, compétences, contact) |
| `experiences` | `List<ExperienceUI>` | La liste des expériences **affichée**, déjà filtrée |
| `skills` | `List<String>` | La liste des compétences |
| `searchQuery` | `String` | Le texte de recherche saisi par l'utilisateur |
| `showPortfolio` | `Boolean` | Indique si le portfolio est affiché ou caché |
| `showOnlyFinishedExperiences` | `Boolean` | Filtre pour n'afficher que les expériences terminées |
| `favoriteExperiencesIds` | `List<Int>` | Les identifiants des expériences favorites |

## État local

> Quel état avez-vous conservé directement dans un composable et pourquoi ?

Aucun état de l'écran n'est conservé directement dans un composable : la recherche, le filtre, les favoris et l'affichage du portfolio sont tous gérés par le **ViewModel**. Les anciens `rememberSaveable` de **DeveloperScreen** et de **ExperienceSectionContainer** ont été supprimés.

Le seul état présent dans un composable est `uiState`, dans **DeveloperFileContainer**. Il ne s'agit pas d'un état propre au composable : c'est une simple lecture du StateFlow du ViewModel, transformé en état Compose avec `collectAsState()`.

Seuls des états purement visuels restent gérés en interne par les composants Material (par exemple la position de défilement de la **LazyColumn** ou de la **LazyRow**), car ils n'ont aucun intérêt pour la logique de l'application.

## State Hoisting

> Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?

**DeveloperFileScreen** est stateless car il ne stocke aucun état : il n'utilise ni `remember`, ni `mutableStateOf`. Il reçoit toutes les données à afficher en paramètres (profil, liste d'expériences, recherche, filtre, favoris) et des **callbacks** (`onPortfolioClick`, `onSearchQueryChange`, `onToggleFinishedFilter`, `onFavoriteClick`) pour signaler les actions de l'utilisateur.

L'état a été « remonté » (*hoisted*) au-dessus de lui : il ne sait pas d'où viennent les données (ViewModel, `rememberSaveable` ou valeurs d'exemple). C'est ce qui permet de l'afficher dans les previews avec de simples données d'exemple.

Le même principe s'applique à ses enfants : **DeveloperPortfolio**, **ExperienceSection** et **ExperienceCard** sont aussi stateless.

> Les données descendent, les événements remontent.

## ViewModel

> Quel est le rôle de votre ViewModel dans cette application ?

**DeveloperFileViewModel** possède et gère l'état de l'écran. Il contient :
- les **données locales** (profil, expériences et compétences d'exemple), gardées privées ;
- l'**état de l'écran** (`DeveloperFileUiState`) ;
- les **fonctions** qui réagissent aux actions de l'utilisateur : `onPortfolioClick()`, `onSearchQueryChange()`, `onToggleFinishedFilter()` et `onFavoriteClick()` ;
- la **logique de filtrage** des expériences (`filterExperiences()`), qui combine la recherche et le filtre « expériences terminées ».
  Les composables se contentent donc d'afficher l'état, et c'est le ViewModel qui le modifie. Autre avantage : le ViewModel conserve ses données lorsque l'écran est recréé, par exemple lors d'une rotation de l'appareil.

## StateFlow

> Comment l'interface est-elle informée lorsqu'un état change ?

Le ViewModel contient un **MutableStateFlow** privé, `_uiState`, qui contient l'état actuel de l'écran. Il expose une version publique en lecture seule, `uiState`, que l'interface peut seulement observer.

Quand l'utilisateur fait une action (par exemple taper une recherche) :
1. le composable appelle la fonction correspondante du ViewModel (`onSearchQueryChange`) ;
2. le ViewModel crée un **nouvel état** avec `_uiState.update { it.copy(...) }` : il ne modifie jamais l'ancien état, il le remplace par une copie mise à jour ;
3. le StateFlow émet cette nouvelle valeur ;
4. dans **DeveloperFileContainer**, `collectAsState()` reçoit la nouvelle valeur et la transforme en état Compose ;
5. Compose **recompose** les composables qui lisent cet état, et l'écran affiche les nouvelles données.
## Organisation du code

### Rôle des principaux éléments

| Élément | Rôle |
|---|---|
| **MainActivity** | Point d'entrée de l'application : applique le thème, crée le **Scaffold** et affiche **DeveloperFileContainer** |
| **DeveloperFileUiState** | Classe de données qui regroupe tout l'état de l'écran |
| **DeveloperFileViewModel** | Possède l'état, le modifie selon les actions de l'utilisateur et filtre les expériences |
| **DeveloperFileContainer** | Passerelle entre le ViewModel et l'interface : récupère le ViewModel, observe son état et le transmet à l'écran |
| **DeveloperFileScreen** | Écran stateless qui affiche la fiche profil |
| **ProfilUi** / **ExperienceUI** | Classes de données représentant un profil et une expérience (avec des valeurs par défaut pour `ProfilUi`) |
| `sampleProfile()`, `sampleExperiences()`, `sampleSkills()` | Données locales d'exemple |
| **Theme.kt** / **Type.kt** | Apparence de l'application : couleurs, formes et typographie |

### ProfilDeveloppeurTheme

Le thème du projet s'intitule **ProfilDeveloppeurTheme** : c'est lui qui gère l'apparence générale de l'application. Il est défini dans le fichier **Theme.kt** et applique les couleurs, la typographie et les formes à tous les composants via **MaterialTheme**.

#### ColorScheme

Le **ColorScheme** est séparé en 2 familles : **LightColorScheme** et **DarkColorScheme**, qui définissent les couleurs respectivement pour les modes clair et sombre. Le thème choisit automatiquement la bonne palette selon le mode du système (`isSystemInDarkTheme()`), et les deux modes peuvent maintenant être testés grâce aux previews.

Des couleurs majoritairement **vertes** sont utilisées comme couleur principale, notamment pour souligner l'importance du **nom** du profil, ainsi que pour les boutons et les jetons **Compétences**.

Sur Android 12 et plus, le thème utilise les **couleurs dynamiques** (`dynamicColor`), calculées à partir du fond d'écran de l'appareil.

#### ProductShapes

Les **shapes** gèrent les arrondis des composants, par exemple la surface des jetons **compétences**, l'en-tête ou la zone de contact. Elles sont définies dans **ProductShapes**, avec quatre tailles d'arrondi : `small`, `medium`, `large` et `extraLarge`.

#### ProductTypography

La typographie est gérée dans le fichier **Type.kt**, avec **ProductTypography** qui définit les différents styles de texte avec des tailles et des `fontWeight` différents, que ce soit pour le nom du développeur (`headlineMedium`), les titres de section (`titleMedium`) ou les descriptions (`bodyMedium`).

### Les différents composables

L'arbre de composition suivant montre la hiérarchie des différents composables du projet :

```
DeveloperFileContainer                (relie le ViewModel à l'interface)
└── DeveloperFileScreen               (stateless)
    └── LazyColumn
        ├── item : DeveloperHeading
        │   └── Surface
        │       └── Column
        │           ├── DeveloperName
        │           │   └── Text
        │           └── DeveloperTitle
        │               └── Text
        ├── item : DeveloperDescription
        │   └── Text
        ├── item : Button
        │   └── Text
        ├── item : DeveloperPortfolio (seulement si isShown est true)
        │   └── Column
        │       ├── DeveloperSkillsList
        │       │   └── Column
        │       │       ├── Text
        │       │       ├── Spacer
        │       │       └── LazyRow
        │       │           └── items (DeveloperSkillChip)
        │       │               └── Surface
        │       │                   └── Text
        │       ├── Spacer
        │       └── ExperienceSection
        │           └── Column
        │               ├── Text
        │               ├── OutlinedTextField
        │               ├── Text (nombre d'expériences affichées)
        │               ├── Button (filtre expériences terminées)
        │               │   └── Text
        │               └── forEach (ExperienceCard)
        │                   └── Card
        │                       └── Column
        │                           ├── Text (titre)
        │                           ├── Text (dates)
        │                           ├── Text (description)
        │                           └── Button (favoris)
        │                               └── Text
        └── item : ContactZone
            └── Box
                └── Surface
                    └── Column
                        ├── Text
                        ├── DeveloperMail
                        │   └── Text
                        └── DeveloperPhoneNumber
                            └── Text
```

#### Composants retirés

- **DeveloperScreen** : remplacé par **DeveloperFileContainer**, qui récupère le ViewModel au lieu de garder un état local.
- **DeveloperFile** et **DeveloperFileContent** : fusionnés dans **DeveloperFileScreen**. La **Surface** cliquable et le callback **onFileClick**, qui n'étaient pas encore utilisés, ont été retirés.
- **ExperienceSectionContainer** : ce composable stateful gardait la recherche, le filtre et les favoris avec `rememberSaveable`. Cet état a été déplacé dans le ViewModel.
  Concernant les différents composables :

#### DeveloperFileContainer

Il s'agit du premier écran affiché par **MainActivity**. Il récupère le **DeveloperFileViewModel** avec `viewModel()`, observe son état avec `collectAsState()`, puis transmet les données et les fonctions du ViewModel à **DeveloperFileScreen**. C'est le seul composable qui connaît le ViewModel.

#### DeveloperFileScreen

Il représente la fiche de profil. Ce composable est **stateless** : il reçoit toutes les données et les callbacks en paramètres.

Il contient une **LazyColumn**, qui permet de faire défiler l'écran verticalement, avec une marge intérieure de 16 dp. Elle contient 5 éléments : **DeveloperHeading**, **DeveloperDescription**, un bouton pour montrer ou cacher le portfolio, **DeveloperPortfolio** (seulement si le booléen **isShown** est true) et **ContactZone**.

#### DeveloperHeading

Ce composant représente l'en-tête de la fiche (avec le nom et le titre du développeur) et occupe toute la largeur disponible.

Il contient une **Surface** aux coins arrondis, de la couleur `surface` du thème, puis un **Column** qui contient un **DeveloperName** et un **DeveloperTitle**.

#### DeveloperName

Comme son nom l'indique, il affiche le nom du développeur, dans la couleur principale du thème.

#### DeveloperTitle

Comme son nom l'indique, il affiche le titre du développeur, dans la couleur secondaire du thème.

#### DeveloperDescription

Ce composant affiche une présentation du développeur sous forme de texte.

#### DeveloperPortfolio

Cet élément permet de gérer tout ce qui concerne le parcours du développeur, soit ses compétences et ses expériences. Il est stateless et se contente de transmettre les données et les callbacks à ses enfants.

Son enfant est un conteneur **Column** qui contient lui-même plusieurs éléments : **DeveloperSkillsList**, un **Spacer**, et **ExperienceSection**.

#### DeveloperSkillsList

Ce composant gère la liste complète des compétences du développeur. Son enfant est un conteneur **Column** possédant plusieurs éléments à la suite :
- un **Text** ;
- un **Spacer** ;
- une **LazyRow**, qui contient comme items un groupe de composants **DeveloperSkillChip**.
#### DeveloperSkillChip

Ce composant contient une **Surface** qui contient elle-même un **Text** pour afficher une compétence en particulier.

#### ExperienceSection

Ce composant gère la liste des expériences du portfolio. Il est stateless : il affiche les données reçues et transmet les événements à son parent. Son enfant est un conteneur **Column** possédant plusieurs éléments à la suite :
- un **Text** (titre de la section) ;
- un **OutlinedTextField** pour rechercher une expérience ;
- un **Text** qui affiche le nombre d'expériences affichées ;
- un **Button** pour afficher toutes les expériences ou uniquement les expériences terminées ;
- une boucle **forEach** qui affiche une **ExperienceCard** pour chaque expérience de la liste filtrée.
  La **LazyColumn** qui affichait les expériences a été remplacée par une boucle **forEach** dans un **Column**, car une liste qui défile verticalement ne peut pas être placée dans une autre liste qui défile verticalement (la **LazyColumn** de **DeveloperFileScreen**).

#### ExperienceCard

Centré sur l'affichage d'une expérience du développeur, ce composant contient une **Card** qui contient elle-même un **Column** avec 3 **Text** pour le titre de l'expérience, ses dates et sa description, ainsi qu'un **Button** pour ajouter ou retirer l'expérience des favoris. La carte ne connaît pas la liste complète des favoris : elle reçoit seulement `isFavorite` et un callback.

#### ContactZone

Ce composant est focalisé sur les données de contact du développeur : il contient une **Box** avec une **Surface** légèrement surélevée (`tonalElevation`), qui contient un **Column** avec un **Text**, **DeveloperMail** et **DeveloperPhoneNumber**.

#### DeveloperMail

Ce composant affiche un **Text** représentant le mail de contact du développeur.

#### DeveloperPhoneNumber

Ce composant affiche un **Text** représentant le numéro de téléphone du développeur.

### Les previews

L'écran possède 3 previews :
- **DeveloperScreenPreview** : affiche **DeveloperFileContainer** avec son ViewModel, dans l'état de départ (portfolio caché) ;
- **ProductDarkModePreview** : affiche **DeveloperFileScreen** en **mode sombre**, avec le portfolio ouvert et la première expérience en favori ;
- **ProductLightModePreview** : affiche **DeveloperFileScreen** en **mode clair**, avec le portfolio ouvert et deux expériences en favoris.
  Les deux dernières previews utilisent l'écran stateless avec des données d'exemple, ce qui permet de tester l'affichage sans dépendre du ViewModel.

## Captures d'écran

![Capture de l'écran d'accueil](Images/Ecran_principal.png)

![Capture de la preview en mode sombre avec le portfolio ouvert](Images/Portfolio_ModeSombre.png)

![Capture de la preview en mode clair avec le portfolio ouvert](Images/Portfolio_ModeClair.png)

## Quelles notions avez-vous réutilisées dans cette application ?

- **Compose UI** : les **LazyColumn**, **LazyRow**, **Card**, **Surface**, **Spacer**, **Box**, **Button** et **OutlinedTextField**.
- **Thème Material 3** : palettes de couleurs claire et sombre, formes et typographie personnalisées.
- **State Hoisting** : séparation entre un composable qui relie l'état (**DeveloperFileContainer**) et des composables stateless (**DeveloperFileScreen** et ses enfants).
- **ViewModel** : centralisation de l'état et des actions de l'écran dans **DeveloperFileViewModel**.
- **StateFlow** : exposition d'un état unique (`DeveloperFileUiState`) avec `MutableStateFlow`, `asStateFlow()`, `update` et `copy`, observé dans Compose avec `collectAsState()`.
- **Filtrage de liste** avec `filter` et `contains` (recherche et filtre « expériences terminées »).
 