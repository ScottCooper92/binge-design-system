package com.binge.designsystem.tv.template

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.binge.designsystem.component.HeroItem
import kotlinx.coroutines.launch

/**
 * The hub as the moved tests call it: items already are [TvHubItem]s, so the adapter is the identity. A fixture only; no test
 * asserts anything about the adapter. A row click defaults to reporting the title's number, as the hub did before it was generic.
 * The loaders keep the old shape for the tests: the fixture is the cache an app would own, filled as the hub asks for a title.
 */
@Composable
fun TvExpandingRowsHub(
    rows: List<TvHubRow<TvHubItem>>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onRowVisible: (key: String) -> Unit = {},
    onItemTapped: (key: String, index: Int) -> Unit = { _, _ -> },
    titleExtras: suspend (TvHubItem) -> TvTitleExtras? = { null },
    heroExtras: suspend (HeroItem) -> TvTitleExtras? = { null },
    rowPages: @Composable (rowKey: String) -> TvRowPages<TvHubItem>? = { null },
    heroItems: List<HeroItem> = emptyList(),
    onVisitEnded: (deepestIndex: Int?) -> Unit = {},
    loading: Boolean = false,
    takeFocusOnEntry: Boolean = false,
    onRowItemClick: (rowKey: String, item: TvHubItem) -> Unit = { _, item -> onItemClick(item.key.removePrefix("movie_").toInt()) },
    overlayOpen: Boolean = false,
    heroPaused: Boolean = false,
    initialFocusedKey: String? = null,
    initialExtras: Map<String, TvTitleExtras> = emptyMap(),
) {
    val scope = rememberCoroutineScope()
    val loaded = remember { mutableStateMapOf<String, TvTitleExtras>().apply { putAll(initialExtras) } }
    val asked = remember { mutableSetOf<String>() }
    TvExpandingRowsHub(
        rows = rows,
        item = { it },
        onItemClick = onItemClick,
        onRowItemClick = onRowItemClick,
        modifier = modifier,
        onRowVisible = onRowVisible,
        onItemTapped = onItemTapped,
        extras = { loaded[it] },
        onNeedExtras = { key ->
            if (key !in loaded && asked.add(key)) {
                scope.launch {
                    val hero = heroItems.firstOrNull { "hero_${it.id}" == key }
                    val title = rows.firstNotNullOfOrNull { row -> row.items.firstOrNull { it.key == key } }
                    val extras = if (hero != null) heroExtras(hero) else title?.let { titleExtras(it) }
                    if (extras != null) loaded[key] = extras
                    asked.remove(key)
                }
            }
        },
        rowPages = rowPages,
        heroItems = heroItems,
        onVisitEnded = onVisitEnded,
        loading = loading,
        takeFocusOnEntry = takeFocusOnEntry,
        overlayOpen = overlayOpen,
        heroPaused = heroPaused,
        initialFocusedKey = initialFocusedKey,
    )
}
