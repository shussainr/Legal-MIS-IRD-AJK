package com.ajklaw.casemanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajklaw.casemanager.data.LegalCase
import com.ajklaw.casemanager.model.CourtTier
import com.ajklaw.casemanager.ui.theme.*
import com.ajklaw.casemanager.ui.viewmodel.CaseListViewModel
import java.text.SimpleDateFormat
import java.util.*

import com.ajklaw.casemanager.util.NetworkUtils
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseListScreen(
    viewModel: CaseListViewModel,
    onAddCase: () -> Unit,
    onCaseClick: (Long) -> Unit
) {
    val cases by viewModel.cases.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedTier by viewModel.selectedTier.collectAsState()
    val unsyncedCount by viewModel.unsyncedCount.collectAsState()
    val context = LocalContext.current
    val isOnline = remember { mutableStateOf(NetworkUtils.isOnline(context)) }

    // Periodically check online status (simple way for this app)
    LaunchedEffect(Unit) {
        while(true) {
            isOnline.value = NetworkUtils.isOnline(context)
            kotlinx.coroutines.delay(5000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            color = Blue600,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("AJK", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "JUSTICE PORTAL",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                },
                actions = {
                    if (unsyncedCount > 0) {
                        Box {
                            IconButton(onClick = viewModel::triggerSync) {
                                Icon(Icons.Default.Sync, contentDescription = "Sync Now", tint = Blue600)
                            }
                            Surface(
                                modifier = Modifier.size(16.dp).align(Alignment.TopEnd),
                                color = Color.Red,
                                shape = androidx.compose.foundation.shape.CircleShape
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(unsyncedCount.toString(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddCase,
                containerColor = Blue600,
                contentColor = Color.White,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("New Case Entry")
            }
        },
        containerColor = Slate50
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (!isOnline.value) {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(32.dp),
                    color = Slate700
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("OFFLINE MODE - CHANGES SAVED LOCALLY", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            // Search Bar
            Surface(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                color = Slate100,
                shape = RoundedCornerShape(12.dp)
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    placeholder = { Text("Search case title or number...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate400) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // Tier Filter (Carousel style like sidebar)
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedTier == null,
                        onClick = { viewModel.selectTier(null) },
                        label = { Text("All Courts") },
                        colors = if (selectedTier == null) 
                            FilterChipDefaults.filterChipColors(containerColor = Blue600, labelColor = Color.White)
                        else FilterChipDefaults.filterChipColors()
                    )
                }
                items(CourtTier.values()) { tier ->
                    FilterChip(
                        selected = selectedTier == tier,
                        onClick = { viewModel.selectTier(tier) },
                        label = { Text(tier.displayName, maxLines = 1) },
                        colors = if (selectedTier == tier)
                            FilterChipDefaults.filterChipColors(containerColor = Blue600, labelColor = Color.White)
                        else FilterChipDefaults.filterChipColors()
                    )
                }
            }

            Text(
                text = "${selectedTier?.displayName ?: "All Active Cases"} (${cases.size} Active)",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(cases) { legalCase ->
                    CaseItem(legalCase = legalCase, onClick = { onCaseClick(legalCase.id) })
                }
            }
        }
    }
}

@Composable
fun CaseItem(legalCase: LegalCase, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .background(Color.White)
                .drawAccentLine()
                .padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(
                    color = Blue50,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "${legalCase.caseNumber} - ${legalCase.caseType.uppercase()}",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Blue600
                    )
                }
                Text(
                    text = "Hearing: ${formatDate(legalCase.nextHearingDate)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    letterSpacing = 0.5.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = legalCase.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                    modifier = Modifier.weight(1f)
                )
                if (!legalCase.isSynced) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Not Synced",
                        modifier = Modifier.size(12.dp),
                        tint = Slate400
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Judge: ${legalCase.judgeName}",
                style = MaterialTheme.typography.bodySmall,
                color = Slate500
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = Slate400
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "Court: ${legalCase.forumTier.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    fontSize = 10.sp
                )
                Spacer(Modifier.weight(1f))
                StatusChip(status = legalCase.status)
            }
        }
    }
}

@Composable
fun StatusChip(status: com.ajklaw.casemanager.model.CaseStatus) {
    val bgColor = when (status.name) {
        "PENDING" -> Emerald100
        "RESERVED" -> Amber100
        else -> Slate200
    }
    val textColor = when (status.name) {
        "PENDING" -> Emerald700
        "RESERVED" -> Amber700
        else -> Slate700
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = status.displayName.uppercase(),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor,
            fontSize = 9.sp
        )
    }
}

fun Modifier.drawAccentLine() = this.background(
    color = Blue600,
    shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
).padding(start = 4.dp).background(Color.White)

fun formatDate(timestamp: Long?): String {
    if (timestamp == null) return "NOT SET"
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp)).uppercase()
}

private fun Modifier.size(size: androidx.compose.ui.unit.Dp) = this.width(size).height(size)
