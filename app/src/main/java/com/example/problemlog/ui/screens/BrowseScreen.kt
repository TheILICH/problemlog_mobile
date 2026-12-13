@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.problemlog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.problemlog.data.CodeforcesProblem
import com.example.problemlog.logic.BROWSE_TAGS
import com.example.problemlog.logic.RatingBucket
import com.example.problemlog.ui.BrowseResult
import com.example.problemlog.ui.ProblemsViewModel
import com.example.problemlog.ui.components.EmptyState
import com.example.problemlog.ui.components.RatingText

@Composable
fun BrowseRoute(
    viewModel: ProblemsViewModel,
    onOpenProblem: (String) -> Unit
) {
    val tag by viewModel.browseTag.collectAsStateWithLifecycle()
    val bucket by viewModel.browseBucket.collectAsStateWithLifecycle()
    val result by viewModel.browseResult.collectAsStateWithLifecycle()
    val myIds by viewModel.myProblemIds.collectAsStateWithLifecycle()

    // first time the tab opens -> load. after rotation the data is already in viewmodel
    LaunchedEffect(Unit) { viewModel.openBrowse() }

    BrowseScreen(
        tag = tag,
        bucket = bucket,
        result = result,
        myIds = myIds,
        onTagClick = viewModel::selectBrowseTag,
        onBucketClick = viewModel::selectBrowseBucket,
        onRetry = viewModel::retryBrowse,
        onAdd = viewModel::addFromCodeforces,
        onOpenProblem = onOpenProblem
    )
}

@Composable
fun BrowseScreen(
    tag: String,
    bucket: RatingBucket,
    result: BrowseResult,
    myIds: Set<String>,
    onTagClick: (String) -> Unit,
    onBucketClick: (RatingBucket) -> Unit,
    onRetry: () -> Unit,
    onAdd: (CodeforcesProblem) -> Unit,
    onOpenProblem: (String) -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Browse Codeforces") }) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            ChipsRow(items = BROWSE_TAGS, selected = tag, label = { it }, onClick = onTagClick)
            ChipsRow(items = RatingBucket.entries, selected = bucket, label = { it.label }, onClick = onBucketClick)

            when (result) {
                BrowseResult.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text("Loading $tag problems from Codeforces...")
                    }
                }
                is BrowseResult.Error -> EmptyState(
                    title = "Could not load problems",
                    subtitle = result.message,
                    action = { Button(onClick = onRetry) { Text("Retry") } }
                )
                is BrowseResult.Success -> if (result.problems.isEmpty()) {
                    EmptyState(
                        title = "No problems here",
                        subtitle = "Try another rating range or tag"
                    )
                } else {
                    Text(
                        "${result.problems.size} problems, most solved first",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(result.problems, key = { it.id }) { problem ->
                            val inLog = problem.id in myIds
                            BrowseCard(
                                problem = problem,
                                inLog = inLog,
                                onAdd = { onAdd(problem) },
                                onOpen = { onOpenProblem(problem.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// one horizontal line of chips, only one can be selected
@Composable
private fun <T> ChipsRow(items: List<T>, selected: T, label: (T) -> String, onClick: (T) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items) { item ->
            FilterChip(
                selected = item == selected,
                onClick = { onClick(item) },
                label = { Text(label(item)) }
            )
        }
    }
}

@Composable
private fun BrowseCard(
    problem: CodeforcesProblem,
    inLog: Boolean,
    onAdd: () -> Unit,
    onOpen: () -> Unit
) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(problem.id, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        problem.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RatingText(problem.rating)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "solved by ${problem.solvedCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    problem.tags.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            // already saved -> open it, otherwise add it
            if (inLog) {
                TextButton(onClick = onOpen) { Text("In log") }
            } else {
                FilledTonalButton(onClick = onAdd) { Text("Add") }
            }
        }
    }
}
