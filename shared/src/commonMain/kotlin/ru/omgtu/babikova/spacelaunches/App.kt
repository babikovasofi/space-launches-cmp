package ru.omgtu.babikova.spacelaunches

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import ru.omgtu.babikova.spacelaunches.ui.agency.AgencyViewModelFactory
import ru.omgtu.babikova.spacelaunches.data.FavoritesStore
import ru.omgtu.babikova.spacelaunches.data.LaunchCache
import ru.omgtu.babikova.spacelaunches.data.LaunchRepositoryImpl
import ru.omgtu.babikova.spacelaunches.data.ThemeStore
import ru.omgtu.babikova.spacelaunches.data.createApiClient
import ru.omgtu.babikova.spacelaunches.ui.detail.LaunchDetailViewModelFactory
import ru.omgtu.babikova.spacelaunches.domain.LaunchRepository
import ru.omgtu.babikova.spacelaunches.platform.currentPagePath
import ru.omgtu.babikova.spacelaunches.platform.replacePagePath
import ru.omgtu.babikova.spacelaunches.ui.list.LaunchListViewModelFactory
import ru.omgtu.babikova.spacelaunches.ui.pad.PadViewModelFactory
import ru.omgtu.babikova.spacelaunches.resources.Res
import ru.omgtu.babikova.spacelaunches.resources.action_toggle_theme
import ru.omgtu.babikova.spacelaunches.resources.ic_theme
import ru.omgtu.babikova.spacelaunches.store.createKeyValueStore
import ru.omgtu.babikova.spacelaunches.ui.AppTheme
import ru.omgtu.babikova.spacelaunches.ui.components.AppScaffold
import ru.omgtu.babikova.spacelaunches.ui.navigation.AppNavDisplay
import ru.omgtu.babikova.spacelaunches.ui.navigation.Navigator
import ru.omgtu.babikova.spacelaunches.ui.navigation.initialScreens
import ru.omgtu.babikova.spacelaunches.ui.navigation.path

@Composable
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context).diskCache(null).build()
    }

    val store = remember { createKeyValueStore() }
    val themeStore = remember { ThemeStore(store) }
    val favorites = remember { FavoritesStore(store) }
    var darkTheme by remember { mutableStateOf(themeStore.dark) }

    val client = remember { createApiClient() }
    DisposableEffect(client) {
        onDispose { client.close() }
    }
    val cache = remember { LaunchCache(store, Json { ignoreUnknownKeys = true }) }
    val repository: LaunchRepository = remember { LaunchRepositoryImpl(client, cache) }

    AppTheme(darkTheme = darkTheme) {
        val navigator = remember { Navigator(initialScreens(currentPagePath())) }
        val listViewModelFactory = remember {
            LaunchListViewModelFactory(repository, favorites, navigator)
        }
        val detailViewModelFactory = remember {
            LaunchDetailViewModelFactory(repository, favorites, navigator)
        }
        val agencyViewModelFactory = remember { AgencyViewModelFactory(repository) }
        val padViewModelFactory = remember { PadViewModelFactory(repository) }

        val navStack by navigator.navStack.collectAsStateWithLifecycle()
        val canGoBack by remember { derivedStateOf { navStack.size > 1 } }

        LaunchedEffect(navStack.last()) {
            replacePagePath(navStack.last().path())
        }

        AppScaffold(
            onBack = navigator::back.takeIf { canGoBack },
            actions = {
                IconButton(
                    onClick = {
                        darkTheme = !darkTheme
                        themeStore.dark = darkTheme
                    },
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_theme),
                        contentDescription = stringResource(Res.string.action_toggle_theme),
                    )
                }
            },
        ) { modifier ->
            AppNavDisplay(
                navigator = navigator,
                listViewModelFactory = listViewModelFactory,
                detailViewModelFactory = detailViewModelFactory,
                agencyViewModelFactory = agencyViewModelFactory,
                padViewModelFactory = padViewModelFactory,
                modifier = modifier,
            )
        }
    }
}
