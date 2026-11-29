package com.example.profildeveloppeur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.profildeveloppeur.ExperienceUI
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProfilDeveloppeurTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DeveloperScreen(
                        profil = sampleDeveloper(),
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Donnée Profil locale
data class ProfilUi(
    val name: String,
    val title: String,
    val description: String,
    val mail: String,
    val phoneNumber: String,
    val skillsList: List<String>,
    val experiencesList: List<ExperienceUI>
)

data class ExperienceUI(
    val id: Int,
    val title: String,
    val dates: String,
    val description: String,
)

fun sampleDeveloper(): ProfilUi {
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

fun sampleDeveloper2(): ProfilUi {
    return ProfilUi(
        name = "Paul NOWAK",
        title = "Développeur Full Stack",
        skillsList = sampleSkills(),
        description = "Etudiant en première année de mastère spécialisé dans l'architecture des logiciels.",
        mail = "p.nowak@myskolae.fr",
        experiencesList = sampleExperiences(),
        phoneNumber = "06 86 92 04 17",
    )
}

fun sampleExperience(): ExperienceUI {
    return ExperienceUI(
        id = 1,
        title = "Solunna Umbra (projet)",
        dates = "Depuis Juin 2025",
        description = "Développement de Tactical RPG sur Godot"
    )
}

fun sampleSkills(): List<String> {
    return listOf("C++", "Python", "HTML", "TypeScript", "Go", "Node.js", "React")
}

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
fun DeveloperScreen(profil: ProfilUi, modifier: Modifier = Modifier) {
    var showPortfolio by rememberSaveable {
        mutableStateOf(false)
    }



    DeveloperFile(
        profile = profil,
        isShown = showPortfolio,

        onPortfolioClick = {
            showPortfolio = !showPortfolio
        },
        onFileClick = {
            // Plus tard : ouvrir le détail de la fiche développeur
        },
        modifier = Modifier
    )
}

@Composable
fun DeveloperFile(
    profile: ProfilUi,
    isShown: Boolean,
    onPortfolioClick: () -> Unit,
    onFileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier
            .clickable(
                role = Role.Button,
                onClick = onFileClick
            )
            .semantics {
                contentDescription = "Ouvrir le détail de la fiche développeur."
            }
    ) {
        DeveloperFileContent(
            Profile = profile,
            isShown = isShown,
            onPortfolioClick = onPortfolioClick,
            modifier = modifier.padding(4.dp)
        )
    }
}

@Composable
fun DeveloperFileContent(
    Profile: ProfilUi,
    isShown: Boolean,
    onPortfolioClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    LazyColumn (
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        // Ajoute une marge intérieure autour du contenu de la liste

    ) {
        item {
            DeveloperHeading(
                name = Profile.name,
                title = Profile.title,
                modifier = modifier
                    .fillMaxWidth()
            )
        }
        item {
            DeveloperDescription(
                text = Profile.description,
                modifier = modifier
                    .fillMaxWidth()
            )
        }
        item {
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
            if (isShown ) {
                DeveloperPortfolio(
                    experienceList = Profile.experiencesList,
                    skillsList = Profile.skillsList,
                    modifier = modifier
                )
            }
        }

        item {
            ContactZone(
                mail = Profile.mail,
                phoneNumber = Profile.phoneNumber,
                modifier = modifier
            )
        }

    }
}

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

@Composable
fun DeveloperPortfolio(
    skillsList: List<String>,
    experienceList: List<ExperienceUI>,
    modifier: Modifier = Modifier
) {
    Column (
            modifier = modifier.fillMaxWidth(),
        ){
            DeveloperSkillsList(
                skillsList = skillsList
            )
            Spacer(Modifier.height(8.dp))
            ExperienceSectionContainer(
                experiences = experienceList,

            )

    }

}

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

@Composable
fun ExperienceSectionContainer(
    experiences: List<ExperienceUI>,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var showOnlyFinishedExperiences by rememberSaveable {
        mutableStateOf(false)
    }

    val filteredExperiences = remember(experiences, searchQuery, showOnlyFinishedExperiences) {
        experiences.filter { experience ->

            val matchesSearch =
                experience.title.contains(searchQuery, ignoreCase = true) ||
                        experience.description.contains(searchQuery, ignoreCase = true)

            val matchesDates =
                !showOnlyFinishedExperiences || !experience.dates.contains("Depuis", ignoreCase = true)

            matchesSearch && matchesDates
        }
    }
    var favoriteExperiencesIds by rememberSaveable {
        mutableStateOf(listOf<Int>())
    }
    fun toggleFavorite(experienceId: Int) {
        favoriteExperiencesIds = if (favoriteExperiencesIds.contains(experienceId)) {
            favoriteExperiencesIds - experienceId
        } else {
            favoriteExperiencesIds + experienceId
        }
    }

    ExperienceSection(
        experiences = filteredExperiences,
        searchQuery = searchQuery,
        onSearchQueryChange=  { newValue ->
            searchQuery = newValue
        },
        showOnlyFinishedExperiences = showOnlyFinishedExperiences,
        onToggleFinishedFilter =  {
            showOnlyFinishedExperiences = !showOnlyFinishedExperiences
        },
        favoriteExperiencesIds = favoriteExperiencesIds,
        onFavoriteClick = { experienceID ->
            toggleFavorite(experienceID)
        },
        modifier = modifier
    )


}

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
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = {
                Text(text = "Rechercher une expérience")
            },
            modifier = Modifier.fillMaxWidth()
        )


        Text(
            text = "${experiences.size} expérience(s) affichée(s)",
            style = MaterialTheme.typography.bodyMedium
        )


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


@Preview(showBackground = true)
@Composable
fun DeveloperScreenPreview() {
    ProfilDeveloppeurTheme {
        DeveloperScreen(profil = sampleDeveloper())
    }
}

@Preview(showBackground = true)
@Composable
fun ProductDarkModePreview() {
    ProfilDeveloppeurTheme  (darkTheme = true) {
        DeveloperFile(
            profile = sampleDeveloper2(),
            isShown = true,
            onPortfolioClick = {
                // Plus tard : afficher le portfolio du développeur
            },
            onFileClick = {
                // Plus tard : ouvrir le détail de la fiche développeur
            },
            modifier = Modifier

        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProductLightModePreview() {
    ProfilDeveloppeurTheme  (darkTheme = false) {
        DeveloperFile(
            profile = sampleDeveloper2(),
            isShown = true,
            onPortfolioClick = {
                // Plus tard : afficher le portfolio du développeur
            },
            onFileClick = {
                // Plus tard : ouvrir le détail de la fiche développeur
            },
            modifier = Modifier

        )
    }
}