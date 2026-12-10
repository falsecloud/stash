package com.example.stash.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.stash.R
import com.example.stash.data.Categories
import com.example.stash.data.Save
import com.example.stash.data.Status
import com.example.stash.ui.theme.Clay
import com.example.stash.ui.theme.Ink
import com.example.stash.ui.theme.Line
import com.example.stash.ui.theme.Muted
import com.example.stash.ui.theme.Panel
import com.example.stash.ui.theme.Paper
import com.example.stash.ui.theme.Sand
import com.example.stash.util.Platform
import com.example.stash.util.openLink
import com.example.stash.util.shortLink
import java.util.concurrent.TimeUnit

@Composable
fun HomeScreen(
    vm: StashViewModel,
    scrollToResurface: Boolean,
    onOpenSettings: () -> Unit
) {
    val saves by vm.saves.collectAsState()
    val resurface by vm.resurface.collectAsState()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val filter = vm.filter

    val visible = remember(saves, filter) {
        if (filter == null) saves else saves.filter { it.category == filter }
    }

    // A reminder notification lands here, at the Resurface cards.
    LaunchedEffect(scrollToResurface, saves.size) {
        if (scrollToResurface && saves.isNotEmpty()) listState.animateScrollToItem(0)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Header(
            newCount = saves.count { it.status == Status.NEW },
            onOpenSettings = onOpenSettings
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (resurface.isNotEmpty()) {
                item(key = "resurface") {
                    ResurfaceSection(resurface) { save ->
                        openLink(context, save.url)
                        vm.open(save)
                    }
                }
            }

            item(key = "chips") {
                Column(Modifier.padding(top = 4.dp, bottom = 8.dp)) {
                    CategoryChips(selected = filter, onSelect = vm::selectCategory)
                }
            }

            if (visible.isEmpty()) {
                item(key = "empty") { EmptyState(hasSaves = saves.isNotEmpty()) }
            } else {
                items(visible, key = { it.id }) { save ->
                    SaveRow(
                        save = save,
                        onOpen = {
                            openLink(context, save.url)
                            vm.open(save)
                        },
                        onDone = { vm.markDone(save) },
                        onCategory = { vm.changeCategory(save, it) },
                        onDelete = { vm.delete(save) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 86.dp, end = 20.dp),
                        thickness = 0.5.dp,
                        color = Line.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(newCount: Int, onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 10.dp, top = 20.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Stash",
                style = MaterialTheme.typography.displaySmall,
                color = Paper
            )
            Text(
                text = when {
                    newCount == 0 -> "the things you meant to come back to"
                    newCount == 1 -> "1 unopened save"
                    else -> "$newCount unopened saves"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
        }
        IconButton(onClick = onOpenSettings) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                modifier = Modifier.size(19.dp),
                tint = Muted
            )
        }
    }
}

@Composable
private fun ResurfaceSection(saves: List<Save>, onOpen: (Save) -> Unit) {
    Column(Modifier.padding(top = 20.dp, bottom = 18.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Resurface",
                style = MaterialTheme.typography.titleMedium,
                color = Paper
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "older saves",
                style = MaterialTheme.typography.labelSmall,
                color = Muted
            )
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(saves, key = { it.id }) { save ->
                ResurfaceCard(save, onOpen)
            }
        }
    }
}

@Composable
private fun ResurfaceCard(save: Save, onOpen: (Save) -> Unit) {
    Surface(
        modifier = Modifier
            .width(208.dp)
            .clickable { onOpen(save) },
        shape = RoundedCornerShape(16.dp),
        color = Panel,
        border = BorderStroke(1.dp, Line)
    ) {
        Column(Modifier.padding(14.dp).height(104.dp)) {
            Text(
                text = Categories.label(save.category).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Sand
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = save.caption.ifBlank { shortLink(save.url) },
                style = MaterialTheme.typography.bodySmall,
                color = Paper,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Open",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp).padding(start = 2.dp),
                    tint = Muted
                )
            }
        }
    }
}

@Composable
private fun CategoryChips(selected: String?, onSelect: (String?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        item(key = "all") {
            LabelChip(label = "All", active = selected == null) { onSelect(null) }
        }
        items(Categories.ALL) { key ->
            LabelChip(
                label = Categories.label(key),
                active = selected == key
            ) {
                onSelect(if (selected == key) null else key)
            }
        }
    }
}

@Composable
private fun SaveRow(
    save: Save,
    onOpen: () -> Unit,
    onDone: () -> Unit,
    onCategory: (String) -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(start = 20.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Thumbnail(save, 54.dp)

        Column(
            Modifier
                .weight(1f)
                .padding(start = 12.dp, top = 2.dp)
        ) {
            Text(
                text = save.caption.ifBlank { shortLink(save.url) },
                style = MaterialTheme.typography.bodyMedium,
                color = if (save.status == Status.DONE) Muted else Paper,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryPill(save.category, onCategory)
                Text(
                    text = buildString {
                        append("·  ").append(Platform.of(save.url).label)
                        append("  ·  ").append(age(save.createdAt))
                        if (save.status == Status.DONE) append("  ·  done")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }

        Box {
            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More actions",
                    modifier = Modifier.size(18.dp),
                    tint = Muted
                )
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                offset = DpOffset(x = (-10).dp, y = 0.dp)
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (save.status == Status.DONE) "Mark as new" else "Mark as done",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    onClick = {
                        menuOpen = false
                        onDone()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Delete",
                            style = MaterialTheme.typography.bodySmall,
                            color = Clay
                        )
                    },
                    onClick = {
                        menuOpen = false
                        onDelete()
                    }
                )
            }
        }
    }
}

@Composable
private fun CategoryPill(category: String, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { open = true }
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = Categories.label(category).lowercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Sand
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Change category",
                modifier = Modifier.size(14.dp),
                tint = Sand
            )
        }

        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Categories.ALL.forEach { key ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = Categories.label(key),
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    leadingIcon = {
                        if (key == category) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = Paper
                            )
                        } else {
                            Spacer(Modifier.size(15.dp))
                        }
                    },
                    onClick = {
                        open = false
                        onPick(key)
                    }
                )
            }
        }
    }
}

@Composable
private fun Thumbnail(save: Save, size: Dp) {
    Surface(
        modifier = Modifier.size(size),
        shape = RoundedCornerShape(size * 0.26f),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        if (save.thumbnailUrl.isNullOrBlank()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_stat_stash),
                    contentDescription = null,
                    modifier = Modifier.size(size * 0.4f),
                    tint = Muted.copy(alpha = 0.55f)
                )
            }
        } else {
            AsyncImage(
                model = save.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun EmptyState(hasSaves: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 34.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (hasSaves) "Nothing in this category." else "Nothing saved yet.",
            style = MaterialTheme.typography.titleMedium,
            color = Paper,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (hasSaves) {
                "Try another filter, or share something new."
            } else {
                "Open Instagram, YouTube, TikTok or any other app, tap Share, and pick Stash. It saves itself and sends you back."
            },
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            textAlign = TextAlign.Center
        )
    }
}

/** Short, human age labels: today, yesterday, 3 days ago, 2w ago. */
private fun age(createdAt: Long): String {
    val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - createdAt)
    return when {
        days <= 0 -> "today"
        days == 1L -> "yesterday"
        days < 7 -> "$days days ago"
        days < 30 -> "${days / 7}w ago"
        else -> "${days / 30}mo ago"
    }
}
