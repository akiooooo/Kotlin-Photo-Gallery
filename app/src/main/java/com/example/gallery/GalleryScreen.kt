package com.example.gallery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent

@Composable
fun GalleryScreen(state: GalleryState, loadPage: () -> Unit, onPhotoClick: (Int) -> Unit) {
    val margin = dimensionResource(R.dimen.gallery_margin)

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        if (state.photos.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    state.loading -> CircularProgressIndicator()
                    state.error -> RetryMessage(stringResource(R.string.load_error), loadPage)
                    else -> Text(stringResource(R.string.empty_list))
                }
            }
        } else {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.padding(margin),
                style = MaterialTheme.typography.headlineSmall
            )
            PhotoGrid(state, loadPage, onPhotoClick)
        }
    }
}

@Composable
private fun PhotoGrid(state: GalleryState, loadPage: () -> Unit, onPhotoClick: (Int) -> Unit) {
    val margin = dimensionResource(R.dimen.gallery_margin)
    val gap = dimensionResource(R.dimen.card_gap)
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(integerResource(R.integer.column_count)),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = margin, end = margin, bottom = margin),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalItemSpacing = gap
    ) {
        itemsIndexed(state.photos, key = { _, photo -> photo.id }) { index, photo ->
            PhotoCard(photo, index + 1, onPhotoClick)
        }
        if (!state.endReached) {
            item(key = "footer", span = StaggeredGridItemSpan.FullLine) {
                Box(Modifier.fillMaxWidth().padding(margin), contentAlignment = Alignment.Center) {
                    if (state.error) {
                        RetryMessage(stringResource(R.string.load_error), loadPage)
                    } else {
                        // подгружаем фото в конце списка
                        LaunchedEffect(state.photos.size) { loadPage() }
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoCard(photo: Photo, number: Int, onPhotoClick: (Int) -> Unit) {
    var attempt by remember(photo.id) { mutableIntStateOf(0) }
    Surface(
        modifier = Modifier.fillMaxWidth().aspectRatio(photo.aspectRatio),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_radius)),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        // при повторе загружаем только эту картинку
        key(attempt) {
            SubcomposeAsyncImage(
                model = photo.imageUrl,
                contentDescription = stringResource(R.string.photo_number, number),
                contentScale = ContentScale.Fit,
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.small_progress)))
                    }
                },
                error = { RetryMessage(stringResource(R.string.photo_error)) { attempt++ } },
                success = {
                    SubcomposeAsyncImageContent(Modifier.fillMaxSize().clickable { onPhotoClick(number) })
                }
            )
        }
    }
}

@Composable
private fun RetryMessage(message: String, retry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(message)
        TextButton(onClick = retry) { Text(stringResource(R.string.retry)) }
    }
}
