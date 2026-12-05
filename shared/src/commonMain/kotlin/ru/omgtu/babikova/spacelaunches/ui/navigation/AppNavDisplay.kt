package ru.omgtu.babikova.spacelaunches.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import org.jetbrains.compose.resources.stringResource
import ru.omgtu.babikova.spacelaunches.Screen
import ru.omgtu.babikova.spacelaunches.resources.Res
import ru.omgtu.babikova.spacelaunches.resources.detail_pane_empty
import ru.omgtu.babikova.spacelaunches.ui.agency.AgencyViewModel
import ru.omgtu.babikova.spacelaunches.ui.agency.AgencyViewModelFactory
import ru.omgtu.babikova.spacelaunches.ui.components.LoadContent
import ru.omgtu.babikova.spacelaunches.ui.detail.LaunchDetailViewModel
import ru.omgtu.babikova.spacelaunches.ui.detail.LaunchDetailViewModelFactory
import ru.omgtu.babikova.spacelaunches.ui.list.LaunchListViewModel
import ru.omgtu.babikova.spacelaunches.ui.list.LaunchListViewModelFactory
import ru.omgtu.babikova.spacelaunches.ui.pad.PadViewModel
import ru.omgtu.babikova.spacelaunches.ui.pad.PadViewModelFactory
import ru.omgtu.babikova.spacelaunches.ui.screens.agency.AgencyScreen
import ru.omgtu.babikova.spacelaunches.ui.screens.detail.LaunchDetailScreen
import ru.omgtu.babikova.spacelaunches.ui.screens.list.LaunchListScreen
import ru.omgtu.babikova.spacelaunches.ui.screens.pad.PadScreen

private const val TRANSITION_MS = 300

@Composable
fun AppNavDisplay(
    navigator: Navigator,
    listViewModelFactory: LaunchListViewModelFactory,
    detailViewModelFactory: LaunchDetailViewModelFactory,
    agencyViewModelFactory: AgencyViewModelFactory,
    padViewModelFactory: PadViewModelFactory,
    modifier: Modifier = Modifier,
) {
    val backStack by navigator.navStack.collectAsStateWithLifecycle()
    val listDetailStrategy = rememberListDetailSceneStrategy<Screen>()

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { navigator.back() },
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
        sceneStrategies = listOf(listDetailStrategy),
        transitionSpec = { slide(SlideDirection.Start) },
        popTransitionSpec = { slide(SlideDirection.End) },
        predictivePopTransitionSpec = { slide(SlideDirection.End) },
        entryProvider = entryProvider {
            entry<Screen.List>(
                metadata = ListDetailSceneStrategy.listPane(
                    detailPlaceholder = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(Res.string.detail_pane_empty),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                ),
            ) {
                val viewModel: LaunchListViewModel = viewModel(factory = listViewModelFactory)
                val state by viewModel.state.collectAsStateWithLifecycle()
                LaunchListScreen(state = state, onIntent = viewModel::onIntent)
            }
            entry<Screen.Detail>(
                metadata = ListDetailSceneStrategy.detailPane(),
            ) { key ->
                val viewModel: LaunchDetailViewModel = viewModel(
                    key = "detail-${key.id}",
                    factory = detailViewModelFactory,
                    extras = LaunchDetailViewModelFactory.extrasFor(key.id),
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                LoadContent(state.launch, onRetry = viewModel::load) {
                    LaunchDetailScreen(
                        launch = it,
                        isFavorite = state.isFavorite,
                        onIntent = viewModel::onIntent,
                    )
                }
            }
            entry<Screen.Agency> { key ->
                val viewModel: AgencyViewModel = viewModel(
                    key = "agency-${key.id}",
                    factory = agencyViewModelFactory,
                    extras = AgencyViewModelFactory.extrasFor(key.id),
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                LoadContent(state, onRetry = viewModel::load) {
                    AgencyScreen(agency = it)
                }
            }
            entry<Screen.Pad> { key ->
                val viewModel: PadViewModel = viewModel(
                    key = "pad-${key.id}",
                    factory = padViewModelFactory,
                    extras = PadViewModelFactory.extrasFor(key.id),
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                LoadContent(state, onRetry = viewModel::load) {
                    PadScreen(pad = it)
                }
            }
        },
    )
}

private fun AnimatedContentTransitionScope<*>.slide(direction: SlideDirection): ContentTransform =
    (slideIntoContainer(direction, tween(TRANSITION_MS)) + fadeIn(tween(TRANSITION_MS)))
        .togetherWith(
            slideOutOfContainer(direction, tween(TRANSITION_MS)) + fadeOut(tween(TRANSITION_MS)),
        )
