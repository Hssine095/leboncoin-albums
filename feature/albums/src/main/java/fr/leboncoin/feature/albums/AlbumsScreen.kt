package fr.leboncoin.feature.albums
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adevinta.spark.SparkTheme
import com.adevinta.spark.components.buttons.ButtonFilled
import com.adevinta.spark.components.progress.Spinner
import com.adevinta.spark.components.scaffold.Scaffold
import fr.leboncoin.data.model.Album

@Composable
fun AlbumsScreen(
    onItemSelected: (Album) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlbumsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(modifier = modifier) { padding ->
        when (val state = uiState) {
            AlbumsUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Spinner()
            }

            AlbumsUiState.Error -> Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.albums_error))
                ButtonFilled(
                    onClick = viewModel::refresh,
                    text = stringResource(R.string.retry),
                )
            }

            is AlbumsUiState.Success -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = padding,
            ) {
                if (state.isOffline) {
                    item {
                        Text(
                            text = stringResource(R.string.albums_offline),
                            style = SparkTheme.typography.caption,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
                items(
                    items = state.albums,
                    key = { album -> album.id },
                ) { album ->
                    AlbumItem(
                        album = album,
                        onItemSelected = onItemSelected,
                        onFavoriteClick = viewModel::toggleFavorite,
                    )
                }
            }
        }
    }
}