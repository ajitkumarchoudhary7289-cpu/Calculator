package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.DeveloperFooterBanner
import com.example.ui.model.ToolCatalog
import com.example.ui.model.ToolGroup

@Composable
fun FinanceHubScreen(
    pinnedToolIds: Set<String>,
    onNavigate: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val groups = listOf(
        null to "All (17)",
        ToolGroup.LOANS to "Loans & EMI",
        ToolGroup.INVESTMENTS to "Investments",
        ToolGroup.TAX_BUSINESS to "Tax & Business",
        ToolGroup.UTILITY to "Everyday"
    )
    var selectedGroup by remember { mutableStateOf<ToolGroup?>(null) }

    val tools = remember(selectedGroup) {
        if (selectedGroup == null) ToolCatalog.financeTools
        else ToolCatalog.financeTools.filter { it.group == selectedGroup }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("finance_hub_screen")
    ) {
        item {
            Column {
                Text(
                    text = "Financial Calculators",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Double-precision EMI, loans, tax, investments & currency tools",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                groups.forEach { (group, label) ->
                    FilterChip(
                        selected = selectedGroup == group,
                        onClick = { selectedGroup = group },
                        label = { Text(label) }
                    )
                }
            }
        }

        items(tools, key = { it.id }) { tool ->
            ToolListRowCard(
                tool = tool,
                isPinned = tool.id in pinnedToolIds,
                onClick = { onNavigate(tool.route) },
                onTogglePin = { onTogglePin(tool.id) }
            )
        }

        item { DeveloperFooterBanner() }
    }
}
