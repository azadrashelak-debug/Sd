package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AgronomyCatalog
import com.example.data.AreaUnit
import com.example.data.PestAdvisoryItem
import com.example.data.SoilFertility
import com.example.ui.components.FertilizerBreakdownChart
import com.example.ui.components.StatusPill
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.SeverityHighContainer
import com.example.ui.theme.SeverityMedium
import com.example.ui.theme.SeverityMediumContainer
import java.util.Locale

@Composable
fun ToolsScreen(
  selectedToolTab: Int,
  onSelectToolTab: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
    ) {
      SingleChoiceSegmentedButtonRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        SegmentedButton(
          selected = selectedToolTab == 0,
          onClick = { onSelectToolTab(0) },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.testTag("tools_calc_tab"),
        ) {
          Text("Fertilizer Calc")
        }
        SegmentedButton(
          selected = selectedToolTab == 1,
          onClick = { onSelectToolTab(1) },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.testTag("tools_ipm_tab"),
        ) {
          Text("Pest & IPM Guide")
        }
      }

      if (selectedToolTab == 0) {
        FertilizerCalculatorPane()
      } else {
        PestAdvisoryPane()
      }
    }
  }
}

@Composable
private fun FertilizerCalculatorPane() {
  var selectedCropIndex by remember { mutableStateOf(0) }
  var areaInput by remember { mutableStateOf("33") }
  var selectedUnit by remember { mutableStateOf(AreaUnit.DECIMAL) }
  var selectedFertility by remember { mutableStateOf(SoilFertility.MEDIUM) }

  val profile = AgronomyCatalog.fertilizerProfiles[selectedCropIndex]
  val parsedArea = areaInput.trim().toDoubleOrNull() ?: 0.0
  val dose = remember(profile, parsedArea, selectedUnit, selectedFertility) {
    AgronomyCatalog.calculate(profile, parsedArea, selectedUnit, selectedFertility)
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Inputs Card
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Balanced Fertilizer Dose",
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = "BARC baseline guidance — offline ready for field plots.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Text("Select Crop", style = MaterialTheme.typography.labelLarge)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AgronomyCatalog.fertilizerProfiles.forEachIndexed { idx, p ->
              FilterChip(
                selected = selectedCropIndex == idx,
                onClick = { selectedCropIndex = idx },
                label = { Text(p.cropName) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = areaInput,
              onValueChange = { areaInput = it },
              label = { Text("Land Area") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("fertilizer_area_input"),
            )
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = String.format(Locale.US, "%.1f dec", dose.areaDecimals),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = String.format(Locale.US, "%.3f ha", dose.areaHectares),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Text("Unit", style = MaterialTheme.typography.labelLarge)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AreaUnit.entries.forEach { unit ->
              FilterChip(
                selected = selectedUnit == unit,
                onClick = { selectedUnit = unit },
                label = { Text(unit.label) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }

          Text("Soil Fertility Level", style = MaterialTheme.typography.labelLarge)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SoilFertility.entries.forEach { f ->
              FilterChip(
                selected = selectedFertility == f,
                onClick = { selectedFertility = f },
                label = { Text(f.label) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
        }
      }
    }

    // Visual Results Card
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = profile.cropName,
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = profile.season,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            StatusPill(
              text = selectedFertility.label,
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }

          FertilizerBreakdownChart(dose = dose)

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Spa,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Organic Manure / FYM",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
              )
            }
            Text(
              text = String.format(Locale.US, "%.0f kg", dose.organicManureKg),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }

    // Split Application Schedule
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Recommended Split Schedule",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          profile.applicationSchedule.forEachIndexed { idx, step ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "${idx + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
              Text(
                text = step,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(72.dp)) }
  }
}

@Composable
private fun PestAdvisoryPane() {
  var filter by remember { mutableStateOf("All") }
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_crop_advisory_1798618927277)
  } else {
    null
  }
  val advisories = remember(filter) {
    if (filter == "All") AgronomyCatalog.pestAdvisories
    else AgronomyCatalog.pestAdvisories.filter { it.kind == filter }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(22.dp)),
      ) {
        AsyncImage(
          model = R.drawable.img_crop_advisory_1798618927277,
          contentDescription = "Dew-covered ripening rice panicle",
          placeholder = previewPainter,
          error = previewPainter,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
              )
            )
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(18.dp),
        ) {
          Text(
            text = "Crop Health & IPM Guide",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
          )
          Text(
            text = "Quick symptoms, ETL thresholds & field actions",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("All", "Pest", "Disease").forEach { kind ->
          FilterChip(
            selected = filter == kind,
            onClick = { filter = kind },
            label = { Text(kind) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
    }

    items(advisories, key = { it.id }) { item ->
      AdvisoryCard(item)
    }

    item { Spacer(modifier = Modifier.height(72.dp)) }
  }
}

@Composable
private fun AdvisoryCard(item: PestAdvisoryItem) {
  var expanded by remember { mutableStateOf(false) }
  val (riskBg, riskFg) = if (item.riskLevel == "High") {
    SeverityHighContainer to SeverityHigh
  } else {
    SeverityMediumContainer to SeverityMedium
  }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { expanded = !expanded },
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.BugReport,
          contentDescription = null,
          tint = riskFg,
          modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = item.name,
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = "${item.cropGroup} · ${item.kind}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StatusPill(text = item.riskLevel, containerColor = riskBg, contentColor = riskFg)
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (expanded) "Collapse" else "Expand",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = item.symptoms,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Text(
            text = "Economic Threshold (ETL)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = item.threshold,
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = "Recommended Management",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = item.management,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
    }
  }
}
