package com.example.reviewr.ui.mylist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reviewr.data.EntryStatus
import com.example.reviewr.data.MediaType
import com.example.reviewr.ui.components.EntryCard

// My List page
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyListScreen(
    onAddClick: (MediaType) -> Unit,
    onEntryClick: (Int) -> Unit,
    viewModel: MyListViewModel = viewModel(factory = MyListViewModel.Factory)
) {
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()
    val entries by viewModel.entries.collectAsStateWithLifecycle()

    Scaffold(
        // Heading
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "ReviewR", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TypeSwitcher(
                        selectedType = selectedType,
                        onTypeSelected = viewModel::selectType
                    )
                }
            )
        },

        // Add button
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddClick(selectedType) }) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Add")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {

            // Status tabs
            StatusTabs(
                selectedType = selectedType,
                selectedStatus = selectedStatus,
                onStatusSelected = viewModel::selectStatus
            )

            // Entry count
            Text(
                text = if (entries.size == 1) "1 entry" else "${entries.size} entries",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            // List
            if (entries.isEmpty()) {
                EmptyMessage(selectedType = selectedType, selectedStatus = selectedStatus)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        EntryCard(
                            entry = entry,
                            onClick = { onEntryClick(entry.id) },
                            onAddOne = { viewModel.addOne(entry) }
                        )
                    }
                }
            }
        }
    }
}

// Type switcher (Anime / Games / Movies)
@Composable
private fun TypeSwitcher(
    selectedType: MediaType,
    onTypeSelected: (MediaType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        TextButton(onClick = { expanded = true }) {
            Text(text = "${selectedType.label} ▾")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            MediaType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.label) },
                    onClick = {
                        onTypeSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Status tabs (All, Watching, Completed...)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusTabs(
    selectedType: MediaType,
    selectedStatus: EntryStatus?,
    onStatusSelected: (EntryStatus?) -> Unit
) {
    // "null" stands for the All tab
    val options: List<EntryStatus?> = listOf(null) + EntryStatus.optionsFor(selectedType)
    val selectedIndex = options.indexOf(selectedStatus).coerceAtLeast(0)

    PrimaryScrollableTabRow(selectedTabIndex = selectedIndex, edgePadding = 8.dp) {
        options.forEachIndexed { index, status ->
            Tab(
                selected = index == selectedIndex,
                onClick = { onStatusSelected(status) },
                text = { Text(status?.label(selectedType) ?: "All") }
            )
        }
    }
}

// Empty message
@Composable
private fun EmptyMessage(selectedType: MediaType, selectedStatus: EntryStatus?) {
    val typeName = selectedType.label.lowercase()
    val message = if (selectedStatus == null) {
        "No $typeName yet, tap + to add one"
    } else {
        "No $typeName marked as ${selectedStatus.label(selectedType)}"
    }

    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
