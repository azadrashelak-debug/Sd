package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Farmer
import com.example.data.FieldOptions
import com.example.data.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill
import java.util.Locale

@Composable
fun FarmersScreen(
  farmersState: UiState<List<Farmer>>,
  onAddFarmer: () -> Unit,
  onEditFarmer: (Farmer) -> Unit,
  onDeleteFarmer: (Farmer) -> Unit,
  onLogVisitForFarmer: (Farmer) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCrop by remember { mutableStateOf("All") }
  var pendingDelete by remember { mutableStateOf<Farmer?>(null) }

  val allFarmers = (farmersState as? UiState.Success)?.data.orEmpty()
  val filterCrops = remember(allFarmers) {
    listOf("All") + allFarmers.map { it.primaryCrop }.distinct().sorted()
  }
  val filtered = remember(allFarmers, searchQuery, selectedCrop) {
    allFarmers.filter { farmer ->
      val matchesCrop = selectedCrop == "All" || farmer.primaryCrop == selectedCrop
      val q = searchQuery.trim().lowercase()
      val matchesQuery = q.isEmpty() ||
        farmer.name.lowercase().contains(q) ||
        farmer.village.lowercase().contains(q) ||
        farmer.primaryCrop.lowercase().contains(q) ||
        farmer.blockName.lowercase().contains(q)
      matchesCrop && matchesQuery
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
    ) {
      // Search & Filter header
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search farmer, village, or crop...") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("farmer_search_input"),
        )

        if (filterCrops.size > 1) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            filterCrops.forEach { crop ->
              FilterChip(
                selected = selectedCrop == crop,
                onClick = { selectedCrop = crop },
                label = { Text(crop) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
        }
      }

      when (farmersState) {
        is UiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
        is UiState.Error -> {
          Box(modifier = Modifier.padding(16.dp)) {
            ErrorBanner(farmersState.message)
          }
        }
        is UiState.Success -> {
          if (allFarmers.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
              EmptyStateView(
                icon = Icons.Rounded.People,
                title = stringResource(R.string.empty_farmers_title),
                hint = stringResource(R.string.empty_farmers_hint),
                actionLabel = stringResource(R.string.action_add_farmer),
                onAction = onAddFarmer,
              )
            }
          } else if (filtered.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
              EmptyStateView(
                icon = Icons.Rounded.Search,
                title = "No matching farmers",
                hint = "Try clearing the search query or switching the crop filter.",
                actionLabel = "Reset Filters",
                onAction = {
                  searchQuery = ""
                  selectedCrop = "All"
                },
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(filtered, key = { it.id }) { farmer ->
                FarmerCard(
                  farmer = farmer,
                  onEdit = { onEditFarmer(farmer) },
                  onDelete = { pendingDelete = farmer },
                  onLogVisit = { onLogVisitForFarmer(farmer) },
                )
              }
              item { Spacer(modifier = Modifier.height(84.dp)) }
            }
          }
        }
      }
    }
  }

  pendingDelete?.let { farmer ->
    AlertDialog(
      onDismissRequest = { pendingDelete = null },
      title = { Text("Remove farmer profile?") },
      text = {
        Text("This permanently removes ${farmer.name} from your farmer directory.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteFarmer(farmer)
            pendingDelete = null
          }
        ) {
          Text("Delete", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDelete = null }) {
          Text("Cancel")
        }
      },
    )
  }
}

@Composable
private fun FarmerCard(
  farmer: Farmer,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onLogVisit: () -> Unit,
) {
  val initials = farmer.name.trim().split(" ")
    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
    .take(2)
    .joinToString("")
    .ifEmpty { "F" }
  val acres = farmer.landAreaDecimals / 100.0

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("farmer_item_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = farmer.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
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
              text = listOf(farmer.village, farmer.blockName).filter { it.isNotBlank() }.joinToString(", "),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        StatusPill(
          text = farmer.primaryCrop,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${String.format(Locale.US, "%.1f", farmer.landAreaDecimals)} dec (${String.format(Locale.US, "%.2f", acres)} ac)",
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "Soil: ${farmer.soilType}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (farmer.phone.isNotBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Phone,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = farmer.phone,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      if (farmer.notes.isNotBlank()) {
        Text(
          text = farmer.notes,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(onClick = onLogVisit) {
          Icon(Icons.Rounded.NoteAdd, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Log Visit")
        }
        IconButton(onClick = onEdit) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = "Edit ${farmer.name}",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Rounded.Delete,
            contentDescription = "Delete ${farmer.name}",
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerEditorSheet(
  initial: Farmer?,
  isSaving: Boolean,
  onSave: (Farmer) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
  var phone by remember(initial) { mutableStateOf(initial?.phone.orEmpty()) }
  var village by remember(initial) { mutableStateOf(initial?.village.orEmpty()) }
  var blockName by remember(initial) { mutableStateOf(initial?.blockName.orEmpty()) }
  var primaryCrop by remember(initial) { mutableStateOf(initial?.primaryCrop ?: "Boro Rice") }
  var areaText by remember(initial) {
    mutableStateOf(
      if (initial != null && initial.landAreaDecimals > 0) {
        initial.landAreaDecimals.toString().removeSuffix(".0")
      } else {
        "33"
      }
    )
  }
  var soilType by remember(initial) { mutableStateOf(initial?.soilType ?: "Loamy") }
  var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
  var validationError by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (initial == null) "Register New Farmer" else "Edit Farmer Profile",
        style = MaterialTheme.typography.headlineSmall,
      )
      OutlinedTextField(
        value = name,
        onValueChange = { if (it.length <= 100) name = it },
        label = { Text("Farmer Name *") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("farmer_name_input"),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = village,
          onValueChange = { if (it.length <= 80) village = it },
          label = { Text("Village / Mouza *") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = blockName,
          onValueChange = { if (it.length <= 80) blockName = it },
          label = { Text("Block") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = areaText,
          onValueChange = { areaText = it },
          label = { Text("Area (Decimals) *") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { if (it.length <= 25) phone = it },
          label = { Text("Phone") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        )
      }

      Text("Primary Crop", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FieldOptions.commonCrops.forEach { crop ->
          FilterChip(
            selected = primaryCrop == crop,
            onClick = { primaryCrop = crop },
            label = { Text(crop) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }

      Text("Soil Type", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FieldOptions.soilTypes.forEach { soil ->
          FilterChip(
            selected = soilType == soil,
            onClick = { soilType = soil },
            label = { Text(soil) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }

      OutlinedTextField(
        value = notes,
        onValueChange = { if (it.length <= 500) notes = it },
        label = { Text("Field notes") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      if (validationError != null) {
        Text(
          text = validationError.orEmpty(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Button(
        onClick = {
          val parsedArea = areaText.trim().toDoubleOrNull()
          when {
            name.trim().isEmpty() -> validationError = "Please enter the farmer's name."
            village.trim().isEmpty() -> validationError = "Please enter the village or mouza."
            parsedArea == null || parsedArea <= 0.0 || parsedArea > 100000.0 ->
              validationError = "Enter a valid land area in decimals (> 0)."
            else -> {
              validationError = null
              onSave(
                Farmer(
                  id = initial?.id.orEmpty(),
                  userId = initial?.userId.orEmpty(),
                  name = name.trim(),
                  phone = phone.trim(),
                  village = village.trim(),
                  blockName = blockName.trim(),
                  primaryCrop = primaryCrop,
                  landAreaDecimals = parsedArea,
                  soilType = soilType,
                  notes = notes.trim(),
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
          .testTag("save_farmer_button"),
      ) {
        if (isSaving) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            strokeWidth = 2.dp,
          )
        } else {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (initial == null) "Save Farmer" else "Update Farmer")
        }
      }
    }
  }
}
