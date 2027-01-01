package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Farmer
import com.example.data.FieldOptions
import com.example.data.FieldTask
import com.example.data.FieldVisit
import com.example.data.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.VisitStatusBadge
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.SeverityHighContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VisitsScreen(
  selectedSubTab: Int,
  onSelectSubTab: (Int) -> Unit,
  visitsState: UiState<List<FieldVisit>>,
  tasksState: UiState<List<FieldTask>>,
  onLogVisit: () -> Unit,
  onEditVisit: (FieldVisit) -> Unit,
  onUpdateVisitStatus: (FieldVisit, String) -> Unit,
  onDeleteVisit: (FieldVisit) -> Unit,
  onAddTask: () -> Unit,
  onToggleTask: (FieldTask) -> Unit,
  onDeleteTask: (FieldTask) -> Unit,
  modifier: Modifier = Modifier,
) {
  var statusFilter by remember { mutableStateOf("All") }
  var pendingDeleteVisit by remember { mutableStateOf<FieldVisit?>(null) }

  val allVisits = (visitsState as? UiState.Success)?.data.orEmpty()
  val allTasks = (tasksState as? UiState.Success)?.data.orEmpty()
  val filteredVisits = remember(allVisits, statusFilter) {
    if (statusFilter == "All") allVisits else allVisits.filter { it.status == statusFilter }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
    ) {
      // Segmented toggle: Field Visits | Daily Tasks
      SingleChoiceSegmentedButtonRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        SegmentedButton(
          selected = selectedSubTab == 0,
          onClick = { onSelectSubTab(0) },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.testTag("visits_subtab_button"),
        ) {
          Text("Visits (${allVisits.size})")
        }
        SegmentedButton(
          selected = selectedSubTab == 1,
          onClick = { onSelectSubTab(1) },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.testTag("tasks_subtab_button"),
        ) {
          Text("Tasks (${allTasks.count { !it.completed }})")
        }
      }

      if (selectedSubTab == 0) {
        // Status Filter chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          (listOf("All") + FieldOptions.visitStatuses).forEach { status ->
            FilterChip(
              selected = statusFilter == status,
              onClick = { statusFilter = status },
              label = { Text(status) },
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }

        when (visitsState) {
          is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
          is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(visitsState.message) }
          is UiState.Success -> {
            if (filteredVisits.isEmpty()) {
              Box(Modifier.padding(16.dp)) {
                EmptyStateView(
                  icon = Icons.Rounded.Assignment,
                  title = stringResource(R.string.empty_visits_title),
                  hint = stringResource(R.string.empty_visits_hint),
                  actionLabel = stringResource(R.string.action_log_visit),
                  onAction = onLogVisit,
                )
              }
            } else {
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                items(filteredVisits, key = { it.id }) { visit ->
                  VisitCard(
                    visit = visit,
                    onEdit = { onEditVisit(visit) },
                    onMarkStatus = { newStatus -> onUpdateVisitStatus(visit, newStatus) },
                    onDelete = { pendingDeleteVisit = visit },
                  )
                }
                item { Spacer(modifier = Modifier.height(84.dp)) }
              }
            }
          }
        }
      } else {
        when (tasksState) {
          is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
          is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(tasksState.message) }
          is UiState.Success -> {
            if (allTasks.isEmpty()) {
              Box(Modifier.padding(16.dp)) {
                EmptyStateView(
                  icon = Icons.Rounded.CheckCircle,
                  title = stringResource(R.string.empty_tasks_title),
                  hint = stringResource(R.string.empty_tasks_hint),
                  actionLabel = stringResource(R.string.action_add_task),
                  onAction = onAddTask,
                )
              }
            } else {
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                items(allTasks, key = { it.id }) { task ->
                  TaskCard(
                    task = task,
                    onToggle = { onToggleTask(task) },
                    onDelete = { onDeleteTask(task) },
                  )
                }
                item { Spacer(modifier = Modifier.height(84.dp)) }
              }
            }
          }
        }
      }
    }
  }

  pendingDeleteVisit?.let { visit ->
    AlertDialog(
      onDismissRequest = { pendingDeleteVisit = null },
      title = { Text("Delete field visit?") },
      text = { Text("Remove the visit record for ${visit.farmerName} (${visit.visitDateLabel})?") },
      confirmButton = {
        TextButton(onClick = {
          onDeleteVisit(visit)
          pendingDeleteVisit = null
        }) {
          Text("Delete", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteVisit = null }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun VisitCard(
  visit: FieldVisit,
  onEdit: () -> Unit,
  onMarkStatus: (String) -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("visit_item_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = visit.farmerName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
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
              text = listOf(visit.village, visit.crop, visit.cropStage).filter { it.isNotBlank() }.joinToString(" · "),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        VisitStatusBadge(visit.status)
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StatusPill(
          text = visit.issueCategory,
          containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          contentColor = MaterialTheme.colorScheme.onSurface,
        )
        SeverityBadge(visit.severity)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = visit.visitDateLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (visit.observations.isNotBlank()) {
        Text(
          text = visit.observations,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      if (visit.recommendation.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Advisory: ${visit.recommendation}",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (visit.status != "Completed") {
          TextButton(onClick = { onMarkStatus("Completed") }) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Complete")
          }
        } else {
          TextButton(onClick = { onMarkStatus("Follow-Up") }) {
            Text("Reopen Follow-Up")
          }
        }
        IconButton(onClick = onEdit) {
          Icon(Icons.Rounded.Edit, contentDescription = "Edit visit")
        }
        IconButton(onClick = onDelete) {
          Icon(Icons.Rounded.Delete, contentDescription = "Delete visit", tint = MaterialTheme.colorScheme.error)
        }
      }
    }
  }
}

@Composable
private fun TaskCard(
  task: FieldTask,
  onToggle: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onToggle)
      .testTag("task_item_card"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Checkbox(
        checked = task.completed,
        onCheckedChange = { onToggle() },
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = task.title,
          style = MaterialTheme.typography.titleSmall,
          textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
          color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = listOf(task.category, task.dueDateLabel).filter { it.isNotBlank() }.joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (task.priority == "High" && !task.completed) {
            StatusPill(
              text = "High",
              containerColor = SeverityHighContainer,
              contentColor = SeverityHigh,
            )
          }
        }
      }
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Rounded.Delete,
          contentDescription = "Delete task",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitEditorSheet(
  initial: FieldVisit?,
  prefillFarmer: Farmer?,
  farmers: List<Farmer>,
  isSaving: Boolean,
  onSave: (FieldVisit) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val todayLabel = remember {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
  }

  var farmerId by remember(initial, prefillFarmer) {
    mutableStateOf(initial?.farmerId ?: prefillFarmer?.id.orEmpty())
  }
  var farmerName by remember(initial, prefillFarmer) {
    mutableStateOf(initial?.farmerName ?: prefillFarmer?.name.orEmpty())
  }
  var village by remember(initial, prefillFarmer) {
    mutableStateOf(initial?.village ?: prefillFarmer?.village.orEmpty())
  }
  var crop by remember(initial, prefillFarmer) {
    mutableStateOf(initial?.crop ?: prefillFarmer?.primaryCrop ?: "Boro Rice")
  }
  var cropStage by remember(initial) { mutableStateOf(initial?.cropStage ?: "Tillering") }
  var issueCategory by remember(initial) { mutableStateOf(initial?.issueCategory ?: "Healthy") }
  var severity by remember(initial) { mutableStateOf(initial?.severity ?: "Low") }
  var status by remember(initial) { mutableStateOf(initial?.status ?: "Completed") }
  var visitDateLabel by remember(initial) { mutableStateOf(initial?.visitDateLabel ?: todayLabel) }
  var observations by remember(initial) { mutableStateOf(initial?.observations.orEmpty()) }
  var recommendation by remember(initial) { mutableStateOf(initial?.recommendation.orEmpty()) }
  var validationError by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (initial == null) "Log Field Visit" else "Edit Field Visit",
        style = MaterialTheme.typography.headlineSmall,
      )

      if (farmers.isNotEmpty()) {
        Text("Quick Pick Registered Farmer", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          farmers.take(10).forEach { f ->
            FilterChip(
              selected = farmerId == f.id && farmerId.isNotBlank(),
              onClick = {
                farmerId = f.id
                farmerName = f.name
                village = f.village
                crop = f.primaryCrop
              },
              label = { Text(f.name) },
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }
      }

      OutlinedTextField(
        value = farmerName,
        onValueChange = { if (it.length <= 100) farmerName = it },
        label = { Text("Farmer Name *") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("visit_farmer_name_input"),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = village,
          onValueChange = { if (it.length <= 80) village = it },
          label = { Text("Village / Plot") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = visitDateLabel,
          onValueChange = { if (it.length <= 30) visitDateLabel = it },
          label = { Text("Date (YYYY-MM-DD) *") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
      }

      Text("Crop", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FieldOptions.commonCrops.forEach { c ->
          FilterChip(
            selected = crop == c,
            onClick = { crop = c },
            label = { Text(c) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }

      Text("Growth Stage", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FieldOptions.cropStages.forEach { stage ->
          FilterChip(
            selected = cropStage == stage,
            onClick = { cropStage = stage },
            label = { Text(stage) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }

      Text("Observation Category", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FieldOptions.issueCategories.forEach { cat ->
          FilterChip(
            selected = issueCategory == cat,
            onClick = { issueCategory = cat },
            label = { Text(cat) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }

      Text("Severity & Status", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FieldOptions.severities.forEach { sev ->
          FilterChip(
            selected = severity == sev,
            onClick = { severity = sev },
            label = { Text(sev) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FieldOptions.visitStatuses.forEach { st ->
          FilterChip(
            selected = status == st,
            onClick = { status = st },
            label = { Text(st) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }

      OutlinedTextField(
        value = observations,
        onValueChange = { if (it.length <= 1000) observations = it },
        label = { Text("Field Observations") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = recommendation,
        onValueChange = { if (it.length <= 1000) recommendation = it },
        label = { Text("Advisory / Recommendation") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      if (validationError != null) {
        Text(validationError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      }

      Button(
        onClick = {
          when {
            farmerName.trim().isEmpty() -> validationError = "Please enter the farmer's name."
            visitDateLabel.trim().isEmpty() -> validationError = "Please enter a valid date."
            else -> {
              validationError = null
              onSave(
                FieldVisit(
                  id = initial?.id.orEmpty(),
                  userId = initial?.userId.orEmpty(),
                  farmerId = farmerId,
                  farmerName = farmerName.trim(),
                  village = village.trim(),
                  crop = crop,
                  cropStage = cropStage,
                  issueCategory = issueCategory,
                  severity = severity,
                  status = status,
                  observations = observations.trim(),
                  recommendation = recommendation.trim(),
                  visitDateLabel = visitDateLabel.trim(),
                )
              )
            }
          }
        },
        enabled = !isSaving,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("save_visit_button"),
      ) {
        if (isSaving) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            strokeWidth = 2.dp,
          )
        } else {
          Text(if (initial == null) "Save Visit" else "Update Visit")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
  isSaving: Boolean,
  onSave: (title: String, category: String, dueDateLabel: String, priority: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Field Visit") }
  var dueDateLabel by remember { mutableStateOf("Today") }
  var priority by remember { mutableStateOf("Normal") }
  var validationError by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("Add Daily Field Task", style = MaterialTheme.typography.headlineSmall)
      OutlinedTextField(
        value = title,
        onValueChange = { if (it.length <= 140) title = it },
        label = { Text("Task Headline *") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("task_title_input"),
      )
      OutlinedTextField(
        value = dueDateLabel,
        onValueChange = { if (it.length <= 40) dueDateLabel = it },
        label = { Text("Due label (e.g., Today, Tomorrow, Friday)") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      Text("Category", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FieldOptions.taskCategories.forEach { cat ->
          FilterChip(
            selected = category == cat,
            onClick = { category = cat },
            label = { Text(cat) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
      Text("Priority", style = MaterialTheme.typography.labelLarge)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldOptions.taskPriorities.forEach { p ->
          FilterChip(
            selected = priority == p,
            onClick = { priority = p },
            label = { Text(p) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
      if (validationError != null) {
        Text(validationError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      }
      Button(
        onClick = {
          if (title.trim().isEmpty()) {
            validationError = "Please enter a task title."
          } else {
            validationError = null
            onSave(title.trim(), category, dueDateLabel.trim(), priority)
          }
        },
        enabled = !isSaving,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("save_task_button"),
      ) {
        if (isSaving) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            strokeWidth = 2.dp,
          )
        } else {
          Text("Save Task")
        }
      }
    }
  }
}
