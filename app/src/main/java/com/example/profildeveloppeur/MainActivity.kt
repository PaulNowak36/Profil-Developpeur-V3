package com.example.profildeveloppeur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

// Point d’entrée visuel principal de l’application.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProfilDeveloppeurTheme {
                // Définit l'apparence originale d el'application
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DeveloperFileContainer(
                        // Représente le premier écran de l'application
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

data class DeveloperFileUiState(
    val profile: ProfilUi = ProfilUi(),
    val experiences: List<ExperienceUI> = emptyList(),
    val skills: List<String> = emptyList(),
    val searchQuery: String = "",
    val showPortfolio: Boolean = false,
    val showOnlyFinishedExperiences: Boolean = false,
    val favoriteProductIds: List<Int> = emptyList()
)

// Composant contenant l'état de l'écran développeur lors d'une mise à jour de l'interface
class DeveloperFileViewModel : ViewModel() {

    // Donnée représentant le profil
    val profile: ProfilUi = sampleProfile()

    // Données représentant la liste locale des expériences
    private val allExperiences: List<ExperienceUI> = sampleExperiences()

    // Données représentant la liste locale des compétences
    val skills: List<String> = sampleSkills()

    // Etat montrant si le portolio est affiché ou non
    var showPortfolio by mutableStateOf(false)
        private set

    // Met à jour la valeur de showPortfolio
    fun onPortfolioClick() {
        showPortfolio = !showPortfolio
    }

    // Etat pour garder en mémoire la recherche
    var searchQuery by mutableStateOf("")
        private set

    // Mise à jour de la recherche
    fun onSearchQueryChange(newValue: String) {
        searchQuery = newValue
    }

    // Etat pour rechercher uniquement les expériences achevées
    var showOnlyFinishedExperiences by mutableStateOf(false)
        private set

    // Met à jour la valeur de showOnlyFinishedExperiences
    fun onToggleFinishedFilter() {
        showOnlyFinishedExperiences = !showOnlyFinishedExperiences
    }

    // Etat local pour les expériences favorites
    var favoriteExperiencesIds by mutableStateOf(listOf<Int>())
        private set

    // Stocke les expériences favorites dans une liste d'identifiants
    fun onFavoriteClick(experienceId: Int) {
        favoriteExperiencesIds = if (favoriteExperiencesIds.contains(experienceId)) {
            favoriteExperiencesIds - experienceId
        } else {
            favoriteExperiencesIds + experienceId
        }
    }

    // Calcul des expériences filtrées selon la recherche utilisateur et le booléen showOnlyFinishedExperiences
    val filteredExperiences: List<ExperienceUI>
        get() = allExperiences.filter { experience ->
            val matchesSearch =
                experience.title.contains(searchQuery, ignoreCase = true) ||
                        experience.description.contains(searchQuery, ignoreCase = true)
            val matchesDates =
                !showOnlyFinishedExperiences || !experience.dates.contains(
                    "Depuis",
                    ignoreCase = true
                )
            matchesSearch && matchesDates
        }


}

// Donnée Profil locale
data class ProfilUi(
    val name: String = "",
    val title: String = "",
    val description: String = "",
    val mail: String = "",
    val phoneNumber: String = "",
    val skillsList: List<String> = emptyList(),
    val experiencesList: List<ExperienceUI> = emptyList()
)

// Donnée Expérience locale
data class ExperienceUI(
    val id: Int,
    val title: String,
    val dates: String,
    val description: String,
)

// Profil d'exemple
fun sampleProfile(): ProfilUi {
    return ProfilUi(
        name = "Paul NOWAK",
        title = "Concepteur Développeur",
        description = "Etudiant en première année de mastère spécialisé dans l'architecture des logiciels.",
        skillsList = sampleSkills(),
        experiencesList = sampleExperiences(),
        mail = "p.nowak@myskolae.fr",
        phoneNumber = "06 86 92 04 17",
    )
}

// Expérience d'exemple
fun sampleExperience(): ExperienceUI {
    return ExperienceUI(
        id = 1,
        title = "Solunna Umbra (projet)",
        dates = "Depuis Juin 2025",
        description = "Développement de Tactical RPG sur Godot"
    )
}

// Exemples de liste de compétences
fun sampleSkills(): List<String> {
    return listOf("C++", "Python", "HTML", "TypeScript", "Go", "Node.js", "React")
}

// Liste d'exemples d'expériences
fun sampleExperiences(): List<ExperienceUI> {
    return listOf(
        sampleExperience(),
        ExperienceUI(
            id = 2,
            title = "Développeur Full Stack (Stage)",
            dates = "Novembre 2025 - Mars 2026",
            description = "Réalisation de prototypes d'applications web"
        ),
        ExperienceUI(
            id = 3,
            title = "Informatique embarqué (Stage)",
            dates = "Mars 2021 - Juin 2021",
            description = "Prototype de porte automatique pour poulailler"
        ),
        ExperienceUI(
            id = 4,
            title = "Installation de logiciel (Stage)",
            dates = "Mars 2021 - Juin 2021",
            description = "Choix et installation du CRM"
        )
    )
}



// L'écran du profil développeur
@Composable
fun DeveloperFileContainer(
    viewModel: DeveloperFileViewModel = viewModel(),
    modifier: Modifier = Modifier) {


    DeveloperFileScreen(
        profile = viewModel.profile,
        experiences = viewModel.filteredExperiences,
        isShown = viewModel.showPortfolio,
        onPortfolioClick = viewModel::onPortfolioClick,
        searchQuery = viewModel.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        showOnlyFinishedExperiences = viewModel.showOnlyFinishedExperiences,
        onToggleFinishedFilter = viewModel::onToggleFinishedFilter,
        favoriteExperiencesIds = viewModel.favoriteExperiencesIds,
        onFavoriteClick = viewModel::onFavoriteClick,
        modifier = modifier
    )
}

// Composant représentant la fiche profile du développeur
@Composable
fun DeveloperFileScreen(
    profile: ProfilUi,
    experiences: List<ExperienceUI>,
    isShown: Boolean,
    onPortfolioClick: () -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFinishedExperiences: Boolean,
    onToggleFinishedFilter: () -> Unit,
    favoriteExperiencesIds: List<Int>,
    onFavoriteClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    // Met en place uen liste pour contenir les composants de DeveloperFile et permettre de scroller verticalement
    LazyColumn (
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        // Ajoute une marge intérieure autour du contenu de la liste

    ) {
        item {
            DeveloperHeading(
                name = profile.name,
                title = profile.title,
                modifier = modifier
                    .fillMaxWidth()
            )
        }
        item {
            DeveloperDescription(
                text = profile.description,
                modifier = modifier
                    .fillMaxWidth()
            )
        }
        item {
            // Bouton qui permet de montrer/cacher le portfolio du profil
            Button(
                onClick = onPortfolioClick,
                modifier = Modifier
            ) {
                Text(
                    text = if (isShown) {
                        "Cacher le portfolio ▲"
                    } else {
                        "Montrer le portfolio ▼"
                    },
                )
            }
        }

        item {
            // Affiche le porfolio si la valeur isShown (mise à jour par le bouton ci-dessus) est true
            if (isShown ) {
                DeveloperPortfolio(
                    skillsList = profile.skillsList,
                    experiences = experiences,          // la liste filtrée
                    searchQuery = searchQuery,
                    onSearchQueryChange = onSearchQueryChange,
                    showOnlyFinishedExperiences = showOnlyFinishedExperiences,
                    onToggleFinishedFilter = onToggleFinishedFilter,
                    favoriteExperiencesIds = favoriteExperiencesIds,
                    onFavoriteClick = onFavoriteClick
                )
            }
        }

        item {
            ContactZone(
                mail = profile.mail,
                phoneNumber = profile.phoneNumber,
                modifier = modifier
            )
        }

    }
}

// En-tête de la fiche développeur contenant son nom et son titre
@Composable
fun DeveloperHeading(
    name: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium
    ) {
        Column {
            DeveloperName(
                name = name,
                modifier = modifier
            )
            DeveloperTitle(
                title = title,
                modifier = modifier
            )

        }
    }
}

// Le nom du développeur
@Composable
fun DeveloperName(
    name: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = name,
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier,
        color = MaterialTheme.colorScheme.primary
    )
}

// Le titre du développeur
@Composable
fun DeveloperTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.secondary,
        modifier = modifier
    )
}

// Représentation courte du profil sous forme de texte
@Composable
fun DeveloperDescription(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}

// Contient le portfolio du développeur avec son parcours, soit ses compétences et ses expériences
@Composable
fun DeveloperPortfolio(
    skillsList: List<String>,
    experiences: List<ExperienceUI>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFinishedExperiences: Boolean,
    onToggleFinishedFilter: () -> Unit,
    favoriteExperiencesIds: List<Int>,
    onFavoriteClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column (
            modifier = modifier.fillMaxWidth(),
        ){
            DeveloperSkillsList(
                skillsList = skillsList
            )
            Spacer(Modifier.height(8.dp))
            ExperienceSection(
                experiences = experiences,
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                showOnlyFinishedExperiences = showOnlyFinishedExperiences,
                onToggleFinishedFilter = onToggleFinishedFilter,
                favoriteExperiencesIds = favoriteExperiencesIds,
                onFavoriteClick = onFavoriteClick

            )

    }

}

// Composant contenant la liste complète des compétences du développeur
@Composable
fun DeveloperSkillsList(
    skillsList: List<String>,
) {
    Column(
        modifier = Modifier,

    ) {
        Text(
            text = "Mes compétences :",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))
        // Affiche une liste horizontale pour chaque skill du développeur
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(skillsList) { skill ->
                DeveloperSkillChip(
                    label = skill,
                )
            }
        }
    }

}

// Composant affichant la section des expériences du profil
// Affiche les données et transmet les évènements à son parent
@Composable
fun ExperienceSection(
    experiences: List<ExperienceUI>,
    searchQuery : String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFinishedExperiences: Boolean,
    onToggleFinishedFilter: () -> Unit,
    favoriteExperiencesIds: List<Int>,
    onFavoriteClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = Modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
        // Ajoute un espace vertical entre les éléments de la liste.
    ) {
        Text(
            text = "Mes expériences :",
            style = MaterialTheme.typography.titleMedium,
        )
        // Champ de recherche pour expériences
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = {
                Text(text = "Rechercher une expérience")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Affiche le nombre de résultats
        Text(
            text = "${experiences.size} expérience(s) affichée(s)",
            style = MaterialTheme.typography.bodyMedium
        )

        // Bouton pour filtrer les expériences finies
        Button(
            onClick = onToggleFinishedFilter
        ) {
            Text(
                text = if (showOnlyFinishedExperiences) {
                    "Afficher toutes les expériences"
                } else {
                    "Afficher uniquement les expériences finies"
                }
            )
        }

        // Affiche chaque carte d'expérience
        experiences.forEach { experience ->
                ExperienceCard(
                    experience = experience,
                    isFavorite = favoriteExperiencesIds.contains(experience.id),
                    onFavoriteClick = {
                        onFavoriteClick(experience.id)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
        }

    }

}

// Carte d'expérience avec son titre, ses dates, et sa description
@Composable
fun ExperienceCard(
    experience: ExperienceUI,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = experience.title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = experience.dates,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = experience.description,
                style = MaterialTheme.typography.bodyMedium
            )

            // Bouton pour ajouter/retirer cette expérience des favorites
            Button(onClick = onFavoriteClick) {
                Text(
                    text = if (isFavorite) {
                        "Retirer des favoris"
                    } else {
                        "Ajouter aux favoris"
                    }
                )
            }
        }
    }
}

// Composant affichant une compétence avec un aspect de petit bloc visuel
@Composable
fun DeveloperSkillChip(
    label : String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primary

    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }

}

// Composant affichant les données de contact du profil
@Composable
fun ContactZone(
    mail: String,
    phoneNumber: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(10.dp)
            ) {
                Text(
                    text = "Me contacter",
                    style = MaterialTheme.typography.titleMedium
                )
                DeveloperMail(
                    mail = mail,
                )
                DeveloperPhoneNumber(
                    phoneNumber = phoneNumber,
                )
            }
        }
    }
}

// Composant affichant le mail du profil
@Composable
fun DeveloperMail(
    mail : String,
    modifier: Modifier = Modifier
) {

    Text(
        text = "Mail:  $mail",
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}

// Composant affichant le numéro de téléphone du profil
@Composable
fun DeveloperPhoneNumber(
    phoneNumber : String,
    modifier: Modifier = Modifier
) {

    Text(
        text = "Numéro:  $phoneNumber",
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}

// Preview par défaut pour afficher l'écran avec le portfolio fermé
@Preview(showBackground = true)
@Composable
fun DeveloperScreenPreview() {
    ProfilDeveloppeurTheme {
        DeveloperFileContainer()
    }
}

// Préview en mode sombre avec le portfolio ouvert
@Preview(showBackground = true)
@Composable
fun ProductDarkModePreview() {
    ProfilDeveloppeurTheme  (darkTheme = true) {
        DeveloperFileScreen(
            profile = sampleProfile(),
            experiences = sampleExperiences(),
            isShown = true,
            onPortfolioClick = {},
            searchQuery = "",
            onSearchQueryChange = {},
            showOnlyFinishedExperiences = false,
            onToggleFinishedFilter = {},
            favoriteExperiencesIds = listOf(1),
            onFavoriteClick = {}

        )
    }
}

// Préview en mode clair avec le portfolio ouvert
@Preview(showBackground = true)
@Composable
fun ProductLightModePreview() {
    ProfilDeveloppeurTheme  (darkTheme = false) {
        DeveloperFileScreen(
            profile = sampleProfile(),
            experiences = sampleExperiences(),
            isShown = true,
            onPortfolioClick = {},
            searchQuery = "",
            onSearchQueryChange = {},
            showOnlyFinishedExperiences = false,
            onToggleFinishedFilter = {},
            favoriteExperiencesIds = listOf(2, 3),
            onFavoriteClick = {}

        )
    }
}