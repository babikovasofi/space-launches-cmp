package ru.omgtu.babikova.spacelaunches.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import ru.omgtu.babikova.spacelaunches.resources.Res
import ru.omgtu.babikova.spacelaunches.resources.action_favorite_add
import ru.omgtu.babikova.spacelaunches.resources.action_favorite_remove
import ru.omgtu.babikova.spacelaunches.resources.ic_star
import ru.omgtu.babikova.spacelaunches.resources.ic_star_filled

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(
                if (isFavorite) Res.drawable.ic_star_filled else Res.drawable.ic_star,
            ),
            contentDescription = stringResource(
                if (isFavorite) Res.string.action_favorite_remove else Res.string.action_favorite_add,
            ),
        )
    }
}
