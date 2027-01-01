package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FieldTask
import com.example.data.FieldVisit
import com.example.data.UiState
import com.example.ui.BlockSummary
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TaskProgressRing
import com.example.ui.components.VisitStatusBadge
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.SeverityHighContainer
import java.util.Locale

@Composable
fun DashboardScreen(
  officerName: String,
  summary: BlockSummary,
  visitsState: UiState<List<FieldVisit>>,
  tasksState: UiState<List<FieldTask>>,
  onAddFarmer: () -> Unit,
  onLogVisit: () -> Unit,
  onOpenCalculator: () -> Unit,
  onAddTask: () -> Unit,
  onOpenFarmersTab: () -> Unit,
  onOpenVisitsTab: () -> Unit,
  onOpenTasksTab: () -> Unit,
  onToggleTask: (FieldTask) -> Unit,
  modifier: Modifier = Modifier,
) {
  val visits = (visitsState as? UiState.Success)?.data.orEmpty().take(3)
  val tasks = (tasksState as? UiState.Success)?.data.orEmpty().take(3)
  val heroPreview = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_hero_paddy_1798618926981)
  } else {
    null
  }
  val firstName = officerName.trim().split(" ").firstOrNull().takeUnless { it.isNullOrBlank() } ?: "Officer"

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Banner with sunlit paddy photograph
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(24.dp)),
        ) {
          AsyncImage(
            model = R.drawable.img_hero_paddy_1798618926981,
            contentDescription = "Sunlit rice paddy fields",
            placeholder = heroPreview,
            error = heroPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    Color.Black.copy(alpha = 0.08f),
                    Color.Black.copy(alpha = 0.72f),
                  )
                )
              )
          )
          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            StatusPill(
              text = "LIVE BLOCK OVERVIEW",
              containerColor = Color.White.copy(alpha = 0.22f),
              contentColor = Color.White,
            )
            Text(
              text = "Good field day, $firstName",
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
            )
            Text(
              text = "${summary.totalFarmers} farmers · ${String.format(Locale.US, "%.2f", summary.totalAcres)} acres under watch",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.90f),
            )
          }
        }
      }

      // Quick Actions Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QuickActionTile(
            icon = Icons.Rounded.PersonAdd,
            label = "Add Farmer",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            onClick = onAddFarmer,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_add_farmer"),
          )
          QuickActionTile(
            icon = Icons.Rounded.NoteAdd,
            label = "Log Visit",
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            onClick = onLogVisit,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_log_visit"),
          )
          QuickActionTile(
            icon = Icons.Rounded.Science,
            label = "Fertilizer",
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            onClick = onOpenCalculator,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_calc_fertilizer"),
          )
          QuickActionTile(
            icon = Icons.Rounded.AddTask,
            label = "Add Task",
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            onClick = onAddTask,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_add_task"),
          )
        }
      }

      // KPI Metric Grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetricCard(
              title = "Farmers",
              value = "${summary.totalFarmers}",
              subtitle = "Registered profiles",
              icon = Icons.Rounded.People,
              accentColor = MaterialTheme.colorScheme.primary,
              onClick = onOpenFarmersTab,
              modifier = Modifier.weight(1f),
            )
            MetricCard(
              title = "Area Covered",
              value = String.format(Locale.US, "%.1f", summary.totalAcres),
              subtitle = "Total acres",
              icon = Icons.Rounded.Landscape,
              accentColor = MaterialTheme.colorScheme.tertiary,
              onClick = onOpenFarmersTab,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetricCard(
              title = "Field Visits",
              value = "${summary.totalVisits}",
              subtitle = "${summary.followUpVisits} follow-up",
              icon = Icons.Rounded.Assignment,
              accentColor = MaterialTheme.colorScheme.secondary,
              onClick = onOpenVisitsTab,
              modifier = Modifier.weight(1f),
            )
            MetricCard(
              title = "High Alerts",
              value = "${summary.highSeverityAlerts}",
              subtitle = "Open severe issues",
              icon = Icons.Rounded.Warning,
              accentColor = if (summary.highSeverityAlerts > 0) SeverityHigh else MaterialTheme.colorScheme.primary,
              onClick = onOpenVisitsTab,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Tasks Progress Summary Card
      item {
        val totalTasks = summary.pendingTasks + summary.completedTasks
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLowest,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenTasksTab),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            TaskProgressRing(completed = summary.completedTasks, total = totalTasks)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "Daily Block Checklist",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = if (totalTasks == 0) {
                  "Add field inspections or reports to stay on schedule."
                } else {
                  "${summary.completedTasks} of $totalTasks tasks done · ${summary.pendingTasks} remaining"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Upcoming Tasks Preview
      item {
        SectionHeader(
          title = "Upcoming Tasks",
          actionLabel = if (tasks.isNotEmpty()) "View all" else "Add",
          onAction = if (tasks.isNotEmpty()) onOpenTasksTab else onAddTask,
        )
      }
      if (tasksState is UiState.Error) {
        item {
          ErrorBanner(tasksState.message)
        }
      } else if (tasks.isEmpty()) {
        item {
          EmptyStateView(
            icon = Icons.Rounded.CheckCircle,
            title = "No pending tasks",
            hint = "Plan plot visits, trainings, or seasonal reporting deadlines here.",
            actionLabel = "Add Task",
            onAction = onAddTask,
          )
        }
      } else {
        items(tasks, key = { "dash_task_${it.id}" }) { task ->
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onToggleTask(task) },
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Checkbox(
                checked = task.completed,
                onCheckedChange = { onToggleTask(task) },
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = task.title,
                  style = MaterialTheme.typography.bodyLarge,
                  textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                  color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = listOf(task.category, task.dueDateLabel).filter { it.isNotBlank() }.joinToString(" · "),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (task.priority == "High" && !task.completed) {
                StatusPill(
                  text = "High",
                  containerColor = SeverityHighContainer,
                  contentColor = SeverityHigh,
                  modifier = Modifier.padding(end = 8.dp),
                )
              }
            }
          }
        }
      }

      // Recent Field Visits
      item {
        SectionHeader(
          title = "Recent Field Visits",
          actionLabel = if (visits.isNotEmpty()) "View all" else "Log visit",
          onAction = if (visits.isNotEmpty()) onOpenVisitsTab else onLogVisit,
        )
      }
      if (visitsState is UiState.Error) {
        item {
          ErrorBanner(visitsState.message)
        }
      } else if (visits.isEmpty()) {
        item {
          EmptyStateView(
            icon = Icons.Rounded.Assignment,
            title = "No field visits yet",
            hint = "Record crop condition, pest findings, and recommendations right from the field.",
            actionLabel = "Log Visit",
            onAction = onLogVisit,
          )
        }
      } else {
        items(visits, key = { "dash_visit_${it.id}" }) { visit ->
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
              .fillMaxWidth()
              .clickable(onClick = onOpenVisitsTab),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = visit.farmerName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.LocationOn,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = "${visit.village.ifBlank { "Block plot" }} · ${visit.crop} · ${visit.visitDateLabel}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
                VisitStatusBadge(visit.status)
              }
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                  text = visit.issueCategory,
                  containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                  contentColor = MaterialTheme.colorScheme.onSurface,
                )
                SeverityBadge(visit.severity)
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(72.dp)) }
    }
  }
}

@Composable
private fun QuickActionTile(
  icon: ImageVector,
  label: String,
  containerColor: Color,
  contentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    modifier = modifier.heightIn(min = 78.dp),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = contentColor,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun MetricCard(
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.errorContainer,
    modifier = modifier.fillMaxWidth(),
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onErrorContainer,
      modifier = Modifier.padding(14.dp),
    )
  }
}
