package com.anton.englishclass.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.anton.englishclass.R
import com.anton.englishclass.ui.screens.AiSettingsScreen
import com.anton.englishclass.ui.screens.ConversationScreen
import com.anton.englishclass.ui.screens.DailyTenseScreen
import com.anton.englishclass.ui.screens.ExpressionDetailScreen
import com.anton.englishclass.ui.screens.ExpressionsScreen
import com.anton.englishclass.ui.screens.GrammarDetailScreen
import com.anton.englishclass.ui.screens.HomeScreen
import com.anton.englishclass.ui.screens.LessonDetailScreen
import com.anton.englishclass.ui.screens.LessonsScreen
import com.anton.englishclass.ui.screens.ListeningDetailScreen
import com.anton.englishclass.ui.screens.ListeningScreen
import com.anton.englishclass.ui.screens.PracticeScreen
import com.anton.englishclass.ui.screens.PronunciationScreen
import com.anton.englishclass.ui.screens.ProgressScreen
import com.anton.englishclass.ui.screens.ReviewScreen
import com.anton.englishclass.ui.screens.SettingsScreen
import com.anton.englishclass.ui.screens.TenseDashboardScreen
import com.anton.englishclass.ui.screens.TenseLessonScreen
import com.anton.englishclass.ui.screens.VocabularyScreen
import com.anton.englishclass.ui.screens.WritingScreen

object Routes {
    const val HOME = "home"
    const val LESSONS = "lessons"
    const val VOCABULARY = "vocabulary"
    const val PRACTICE = "practice"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"

    const val LESSON_DETAIL = "lesson/{lessonId}"
    const val GRAMMAR_DETAIL = "grammar/{topicId}"
    const val EXPRESSIONS = "expressions"
    const val EXPRESSION_DETAIL = "expression/{expressionId}"
    const val REVIEW = "review"
    const val CONVERSATION = "conversation"
    const val WRITING = "writing"
    const val LISTENING = "listening"
    const val LISTENING_DETAIL = "listening/{exerciseId}"
    const val PRONUNCIATION = "pronunciation"
    const val AI_SETTINGS = "settings/ai"
    const val TENSES = "tenses"
    const val TENSE_LESSON = "tense_lesson/{moduleId}"
    const val DAILY_TENSES = "daily_tenses"

    fun lesson(id: String) = "lesson/$id"
    fun grammar(topicId: String) = "grammar/$topicId"
    fun expression(id: String) = "expression/$id"
    fun listening(id: String) = "listening/$id"
    fun tenseLesson(moduleId: String) = "tense_lesson/$moduleId"
}

data class TopDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
)

val topDestinations = listOf(
    TopDestination(Routes.HOME, R.string.nav_home, Icons.Rounded.Home),
    TopDestination(Routes.LESSONS, R.string.nav_lessons, Icons.Rounded.MenuBook),
    TopDestination(Routes.VOCABULARY, R.string.nav_vocabulary, Icons.Rounded.Style),
    TopDestination(Routes.PRACTICE, R.string.nav_practice, Icons.Rounded.RecordVoiceOver),
    TopDestination(Routes.PROGRESS, R.string.nav_progress, Icons.Rounded.Insights),
    TopDestination(Routes.SETTINGS, R.string.settings, Icons.Rounded.Settings),
)

@Composable
fun EnglishClassApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val bottomDestinations = topDestinations.dropLast(1)
    val showNavigation = currentRoute in bottomDestinations.map { it.route }

    val navigateTop: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 720.dp
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                NavigationRail {
                    topDestinations.dropLast(1).forEach { destination ->
                        NavigationRailItem(
                            selected = currentRoute == destination.route,
                            onClick = { navigateTop(destination.route) },
                            icon = {
                                Icon(destination.icon, contentDescription = stringResource(destination.labelRes))
                            },
                            label = { Text(stringResource(destination.labelRes)) },
                        )
                    }
                    NavigationRailItem(
                        selected = currentRoute == Routes.SETTINGS,
                        onClick = { navigateTop(Routes.SETTINGS) },
                        icon = {
                            Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.settings))
                        },
                        label = { Text(stringResource(R.string.settings)) },
                    )
                }
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                ) {
                    appGraph(navController, navigateTop)
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        appGraph(navController, navigateTop)
                    }
                }
                if (showNavigation) {
                    NavigationBar {
                        bottomDestinations.forEach { destination ->
                            NavigationBarItem(
                                selected = currentRoute == destination.route,
                                onClick = { navigateTop(destination.route) },
                                icon = {
                                    Icon(
                                        destination.icon,
                                        contentDescription = stringResource(destination.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(destination.labelRes),
                                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.navigation.NavGraphBuilder.appGraph(
    navController: androidx.navigation.NavHostController,
    navigateTop: (String) -> Unit,
) {
    composable(Routes.HOME) {
        HomeScreen(
            onOpenLesson = { navController.navigate(Routes.lesson(it)) },
            onOpenReview = { navController.navigate(Routes.REVIEW) },
            onOpenConversation = { navController.navigate(Routes.CONVERSATION) },
            onOpenWriting = { navController.navigate(Routes.WRITING) },
            onOpenTenses = { navController.navigate(Routes.TENSES) },
            onOpenProgress = { navigateTop(Routes.PROGRESS) },
            onOpenSettings = { navigateTop(Routes.SETTINGS) },
            onOpenGrammarTopic = { navController.navigate(Routes.grammar(it)) },
        )
    }
    composable(Routes.LESSONS) {
        LessonsScreen(
            onOpenLesson = { navController.navigate(Routes.lesson(it)) },
            onOpenGrammarTopic = { navController.navigate(Routes.grammar(it)) },
            onOpenExpression = { navController.navigate(Routes.expression(it)) },
            onOpenSettings = { navigateTop(Routes.SETTINGS) },
            onOpenAiSettings = { navController.navigate(Routes.AI_SETTINGS) },
        )
    }
    composable(
        Routes.LESSON_DETAIL,
        arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
    ) {
        LessonDetailScreen(
            onBack = { navController.popBackStack() },
            onOpenGrammarTopic = { navController.navigate(Routes.grammar(it)) },
            onBackToLessons = { navigateTop(Routes.LESSONS) },
        )
    }
    composable(
        Routes.GRAMMAR_DETAIL,
        arguments = listOf(navArgument("topicId") { type = NavType.StringType }),
    ) {
        GrammarDetailScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.VOCABULARY) {
        VocabularyScreen(
            onOpenReview = { navController.navigate(Routes.REVIEW) },
            onOpenSettings = { navigateTop(Routes.SETTINGS) },
        )
    }
    composable(Routes.REVIEW) {
        ReviewScreen(
            onBack = { navController.popBackStack() },
            onGoVocabulary = { navigateTop(Routes.VOCABULARY) },
        )
    }
    composable(Routes.PRACTICE) {
        PracticeScreen(
            onOpenConversation = { navController.navigate(Routes.CONVERSATION) },
            onOpenWriting = { navController.navigate(Routes.WRITING) },
            onOpenListening = { navController.navigate(Routes.LISTENING) },
            onOpenPronunciation = { navController.navigate(Routes.PRONUNCIATION) },
            onOpenExpressions = { navController.navigate(Routes.EXPRESSIONS) },
            onOpenReview = { navController.navigate(Routes.REVIEW) },
            onOpenTenses = { navController.navigate(Routes.TENSES) },
            onOpenSettings = { navigateTop(Routes.SETTINGS) },
            onOpenAiSettings = { navController.navigate(Routes.AI_SETTINGS) },
        )
    }
    composable(Routes.CONVERSATION) {
        ConversationScreen(
            onBack = { navController.popBackStack() },
            onOpenAiSettings = { navController.navigate(Routes.AI_SETTINGS) },
        )
    }
    composable(Routes.WRITING) {
        WritingScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.LISTENING) {
        ListeningScreen(
            onBack = { navController.popBackStack() },
            onOpenExercise = { navController.navigate(Routes.listening(it)) },
        )
    }
    composable(
        Routes.LISTENING_DETAIL,
        arguments = listOf(navArgument("exerciseId") { type = NavType.StringType }),
    ) {
        ListeningDetailScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.PRONUNCIATION) {
        PronunciationScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.EXPRESSIONS) {
        ExpressionsScreen(
            onBack = { navController.popBackStack() },
            onOpenExpression = { navController.navigate(Routes.expression(it)) },
        )
    }
    composable(
        Routes.EXPRESSION_DETAIL,
        arguments = listOf(navArgument("expressionId") { type = NavType.StringType }),
    ) {
        ExpressionDetailScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.TENSES) {
        TenseDashboardScreen(
            onBack = { navController.popBackStack() },
            onOpenDaily = { navController.navigate(Routes.DAILY_TENSES) },
            onOpenModule = { navController.navigate(Routes.tenseLesson(it)) },
        )
    }
    composable(
        Routes.TENSE_LESSON,
        arguments = listOf(navArgument("moduleId") { type = NavType.StringType }),
    ) {
        TenseLessonScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.DAILY_TENSES) {
        DailyTenseScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.PROGRESS) {
        ProgressScreen(
            onOpenSettings = { navigateTop(Routes.SETTINGS) },
            onOpenLesson = { navController.navigate(Routes.lesson(it)) },
            onOpenGrammarTopic = { navController.navigate(Routes.grammar(it)) },
        )
    }
    composable(Routes.SETTINGS) {
        SettingsScreen(
            onBack = {
                if (!navController.popBackStack()) {
                    navigateTop(Routes.HOME)
                }
            },
            onOpenAiSettings = { navController.navigate(Routes.AI_SETTINGS) },
        )
    }
    composable(Routes.AI_SETTINGS) {
        AiSettingsScreen(onBack = { navController.popBackStack() })
    }
}
