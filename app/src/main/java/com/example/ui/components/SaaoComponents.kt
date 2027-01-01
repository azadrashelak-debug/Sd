package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CalculatedFertilizerDose
import com.example.ui.BlockSummary
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HarvestAmber
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.SeverityHighContainer
import com.example.ui.theme.SeverityLow
import com.example.ui.theme.SeverityLowContainer
import com.example.ui.theme.SeverityMedium
import com.example.ui.theme.SeverityMediumContainer
import com.example.ui.theme.SoilTerracotta
import java.util.Locale

@Composable
fun SectionHeader(
  title: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )
    if (actionLabel != null && onAction != null) {
      TextButton(onClick = onAction) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
fun StatusPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = containerColor,
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = contentColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun SeverityBadge(severity: String) {
  val (bg, fg) = when (severity) {
    "High" -> SeverityHighContainer to SeverityHigh
    "Medium" -> SeverityMediumContainer to SeverityMedium
    else -> SeverityLowContainer to SeverityLow
  }
  StatusPill(text = severity, containerColor = bg, contentColor = fg)
}

@Composable
fun VisitStatusBadge(status: String) {
  val (bg, fg) = when (status) {
    "Completed" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    "Follow-Up" -> SeverityMediumContainer to SeverityMedium
    else -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
  }
  StatusPill(text = status, containerColor = bg, contentColor = fg)
}

@Composable
fun EmptyStateView(
  icon: ImageVector,
  title: String,
  hint: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(52.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(26.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = hint,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Button(
          onClick = onAction,
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(actionLabel)
        }
      }
    }
  }
}

@Composable
fun TaskProgressRing(
  completed: Int,
  total: Int,
  modifier: Modifier = Modifier,
) {
  val fraction = if (total == 0) 0f else (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
  val trackColor = MaterialTheme.colorScheme.surfaceVariant
  val progressColor = MaterialTheme.colorScheme.secondary

  Box(
    modifier = modifier.size(56.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(56.dp)) {
      val strokeWidth = 6.dp.toPx()
      val inset = strokeWidth / 2f
      val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
      drawArc(
        color = trackColor,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )
      if (fraction > 0f) {
        drawArc(
          color = progressColor,
          startAngle = -90f,
          sweepAngle = 360f * fraction,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
      }
    }
    Text(
      text = "${(fraction * 100).toInt()}%",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun FertilizerBreakdownChart(
  dose: CalculatedFertilizerDose,
  modifier: Modifier = Modifier,
) {
  val items = listOf(
    Triple("Urea", dose.ureaKg, ForestEmerald),
    Triple("TSP", dose.tspKg, SoilTerracotta),
    Triple("MOP", dose.mopKg, HarvestAmber),
    Triple("Gypsum", dose.gypsumKg, PaddyGreen),
    Triple("Zinc", dose.zincKg, Color(0xFF6366F1)),
  )
  val maxVal = items.maxOfOrNull { it.second }?.coerceAtLeast(1.0) ?: 1.0
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items.forEach { (label, kg, color) ->
      val ratio = (kg / maxVal).toFloat().coerceIn(0f, 1f)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.width(58.dp),
        )
        Canvas(
          modifier = Modifier
            .weight(1f)
            .height(14.dp),
        ) {
          drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
          )
          val fillWidth = (size.width * ratio).coerceAtLeast(if (kg > 0.0) 8f else 0f)
          if (fillWidth > 0f) {
            drawRoundRect(
              color = color,
              size = Size(fillWidth, size.height),
              cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
            )
          }
        }
        Text(
          text = String.format(Locale.US, "%.2f kg", kg),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.End,
          modifier = Modifier.width(68.dp),
        )
      }
    }
  }
}

@Composable
fun OfficerProfileDialog(
  officerName: String,
  officerEmail: String,
  summary: BlockSummary,
  onShareReport: () -> Unit,
  onSignOut: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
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
          Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
        Column {
          Text(
            text = officerName.ifBlank { "SAAO Officer" },
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = officerEmail.ifBlank { "Authenticated Account" },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
          text = "Block Summary Snapshot",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Farmers registered", style = MaterialTheme.typography.bodyMedium)
          Text("${summary.totalFarmers}", fontWeight = FontWeight.SemiBold)
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Cultivated area", style = MaterialTheme.typography.bodyMedium)
          Text(
            String.format(Locale.US, "%.2f ac", summary.totalAcres),
            fontWeight = FontWeight.SemiBold,
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Field visits logged", style = MaterialTheme.typography.bodyMedium)
          Text("${summary.totalVisits}", fontWeight = FontWeight.SemiBold)
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Pending tasks", style = MaterialTheme.typography.bodyMedium)
          Text("${summary.pendingTasks}", fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Button(
          onClick = onShareReport,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("share_report_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.action_share_report))
        }
        OutlinedButton(
          onClick = onSignOut,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sign_out_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error,
          ),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.Logout,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.action_sign_out))
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Close")
      }
    },
  )
}
