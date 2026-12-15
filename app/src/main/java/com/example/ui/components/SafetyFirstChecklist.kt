package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.engine.SafetyChecklistCategory
import com.example.engine.SafetyChecklistItem
import com.example.engine.SafetyEngine
import com.example.engine.SafetySavvyBadge
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

/**
 * High-contrast, interactive 'Safety First' pre-lab checklist component.
 *
 * Mandatory prerequisite before an experiment begins:
 * - Essential PPE: Goggles, gloves, lab coat (+ optional laser shield)
 * - Basic Laboratory Safety Rules: No food/drink, emergency stations, MSDS hazards, dilution rules, heat safety
 * - Users MUST check off all mandatory items before the "Proceed to Lab Workspace" button unlocks.
 * - Tied to the SafetyEngine safety system, awarding the 'Safety Savvy' badge upon completion.
 */
@Composable
fun SafetyFirstChecklistModal(
  experimentTitle: String? = null,
  departmentId: String? = null,
  initialCheckedIds: Set<String> = emptySet(),
  onDismiss: () -> Unit,
  onProceedToWorkspace: (checkedIds: Set<String>, badgeAwarded: SafetySavvyBadge) -> Unit
) {
  val checklistItems = remember(departmentId) {
    SafetyEngine.getPreLabChecklist(departmentId = departmentId)
  }

  var checkedIds by remember {
    mutableStateOf(initialCheckedIds.toMutableSet())
  }

  val isAllChecked by remember {
    derivedStateOf {
      SafetyEngine.isChecklistFullySatisfied(checkedIds, checklistItems)
    }
  }

  val ppeItems = remember(checklistItems) {
    checklistItems.filter { it.category == SafetyChecklistCategory.PPE }
  }

  val ruleItems = remember(checklistItems) {
    checklistItems.filter { it.category == SafetyChecklistCategory.BASIC_RULES }
  }

  val ppeCheckedCount by remember {
    derivedStateOf { ppeItems.count { checkedIds.contains(it.id) } }
  }

  val rulesCheckedCount by remember {
    derivedStateOf { ruleItems.count { checkedIds.contains(it.id) } }
  }

  val totalProgressFraction by remember {
    derivedStateOf {
      if (checklistItems.isEmpty()) 1f
      else checkedIds.size.toFloat() / checklistItems.size.toFloat()
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnBackPress = true,
      dismissOnClickOutside = false
    )
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Color(0xFFF8FAFC),
      modifier = Modifier
        .fillMaxWidth(0.96f)
        .fillMaxHeight(0.92f)
        .padding(vertical = 12.dp)
        .testTag("safety_first_checklist_modal"),
      border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
      shadowElevation = 16.dp
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // 1. Header Banner
        SafetyChecklistHeader(
          experimentTitle = experimentTitle,
          isAllChecked = isAllChecked,
          onDismiss = onDismiss
        )

        // 2. Progress Tracker & 'Safety Savvy' Badge Incentive
        SafetyChecklistProgressBanner(
          progressFraction = totalProgressFraction,
          checkedCount = checkedIds.size,
          totalCount = checklistItems.size,
          ppeCheckedCount = ppeCheckedCount,
          ppeTotal = ppeItems.size,
          rulesCheckedCount = rulesCheckedCount,
          rulesTotal = ruleItems.size,
          isAllChecked = isAllChecked,
          onCheckAll = {
            checkedIds = checklistItems.map { it.id }.toMutableSet()
          },
          onClearAll = {
            checkedIds = mutableSetOf()
          }
        )

        // 3. Scrollable Checklist Content
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          // --- PPE SECTION ---
          item {
            SectionHeaderBadge(
              title = "1. ESSENTIAL PERSONAL PROTECTIVE EQUIPMENT (PPE)",
              badgeText = "$ppeCheckedCount/${ppeItems.size} DONNED",
              isComplete = ppeCheckedCount == ppeItems.size,
              icon = Icons.Default.Security
            )
          }

          items(ppeItems, key = { it.id }) { item ->
            val isChecked = checkedIds.contains(item.id)
            SafetyChecklistItemCard(
              item = item,
              isChecked = isChecked,
              onToggle = {
                val next = checkedIds.toMutableSet()
                if (isChecked) next.remove(item.id) else next.add(item.id)
                checkedIds = next
              }
            )
          }

          item {
            Spacer(modifier = Modifier.height(6.dp))
          }

          // --- BASIC RULES SECTION ---
          item {
            SectionHeaderBadge(
              title = "2. BASIC LABORATORY SAFETY RULES",
              badgeText = "$rulesCheckedCount/${ruleItems.size} CONFIRMED",
              isComplete = rulesCheckedCount == ruleItems.size,
              icon = Icons.Default.Checklist
            )
          }

          items(ruleItems, key = { it.id }) { item ->
            val isChecked = checkedIds.contains(item.id)
            SafetyChecklistItemCard(
              item = item,
              isChecked = isChecked,
              onToggle = {
                val next = checkedIds.toMutableSet()
                if (isChecked) next.remove(item.id) else next.add(item.id)
                checkedIds = next
              }
            )
          }

          // Celebratory Banner when 100% complete
          item {
            AnimatedVisibility(
              visible = isAllChecked,
              enter = fadeIn(tween(300)),
              exit = fadeOut(tween(200))
            ) {
              SafetySavvyAwardUnlockedCard()
            }
          }

          item {
            Spacer(modifier = Modifier.height(12.dp))
          }
        }

        // 4. Footer Action Bar with Disabled State Enforcement
        SafetyChecklistFooter(
          isAllChecked = isAllChecked,
          remainingCount = checklistItems.size - checkedIds.size,
          onDismiss = onDismiss,
          onProceed = {
            if (isAllChecked) {
              val badge = SafetyEngine.createSafetySavvyBadge()
              onProceedToWorkspace(checkedIds, badge)
            }
          }
        )
      }
    }
  }
}

/**
 * Top header banner styled with deep analytical navy, hazard indicator, and close affordance.
 */
@Composable
private fun SafetyChecklistHeader(
  experimentTitle: String?,
  isAllChecked: Boolean,
  onDismiss: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .background(
        Brush.horizontalGradient(
          colors = listOf(
            Navy900,
            Navy800,
            if (isAllChecked) Color(0xFF065F46) else Color(0xFF991B1B)
          )
        )
      )
      .padding(horizontal = 18.dp, vertical = 14.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isAllChecked) Color(0xFF10B981) else Color(0xFFDC2626))
            .padding(8.dp),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isAllChecked) Icons.Default.CheckCircle else Icons.Default.Security,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(26.dp)
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "SAFETY FIRST",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 1.sp,
                fontSize = 17.sp
              )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(
                  if (isAllChecked) Color(0xFF10B981).copy(alpha = 0.3f)
                  else Color(0xFFEF4444).copy(alpha = 0.3f)
                )
                .border(
                  1.dp,
                  if (isAllChecked) Color(0xFF34D399) else Color(0xFFF87171),
                  RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = if (isAllChecked) "CLEARED" else "GATE LOCKED",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
              )
            }
          }

          Text(
            text = if (experimentTitle != null) {
              "Pre-Lab Protocol for \"$experimentTitle\""
            } else {
              "Mandatory Pre-Lab Verification before workspace access"
            },
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color(0xFFCBD5E1),
              fontSize = 11.5.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      IconButton(
        onClick = onDismiss,
        modifier = Modifier
          .size(36.dp)
          .testTag("safety_checklist_close_button")
      ) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = "Exit Checklist",
          tint = Color.White.copy(alpha = 0.85f),
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}

/**
 * Visual progress dashboard highlighting progress towards 'Safety Savvy' badge.
 */
@Composable
private fun SafetyChecklistProgressBanner(
  progressFraction: Float,
  checkedCount: Int,
  totalCount: Int,
  ppeCheckedCount: Int,
  ppeTotal: Int,
  rulesCheckedCount: Int,
  rulesTotal: Int,
  isAllChecked: Boolean,
  onCheckAll: () -> Unit,
  onClearAll: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag("safety_progress_card"),
    colors = CardDefaults.cardColors(
      containerColor = if (isAllChecked) Color(0xFFF0FDF4) else Color.White
    ),
    border = BorderStroke(
      1.dp,
      if (isAllChecked) Color(0xFF86EFAC) else Color(0xFFE2E8F0)
    ),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.MilitaryTech,
            contentDescription = null,
            tint = if (isAllChecked) Color(0xFFD97706) else Color(0xFF94A3B8),
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "AWARD: 'Safety Savvy' Badge",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = if (isAllChecked) Color(0xFF92400E) else Navy900,
              fontSize = 11.sp
            )
          )
        }

        // Quick action: Select All / Clear All
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (!isAllChecked) {
            Surface(
              onClick = onCheckAll,
              shape = RoundedCornerShape(6.dp),
              color = Color(0xFFEFF6FF),
              border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
              modifier = Modifier.testTag("safety_checklist_check_all_button")
            ) {
              Text(
                text = "Don & Confirm All",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF1D4ED8),
                  fontSize = 10.sp
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          } else {
            Surface(
              onClick = onClearAll,
              shape = RoundedCornerShape(6.dp),
              color = Color(0xFFF1F5F9),
              border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
              modifier = Modifier.testTag("safety_checklist_reset_button")
            ) {
              Text(
                text = "Reset Checks",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Medium,
                  color = Color(0xFF475569),
                  fontSize = 10.sp
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Progress bar
      LinearProgressIndicator(
        progress = { progressFraction },
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(4.dp))
          .testTag("safety_checklist_progress_bar"),
        color = if (isAllChecked) Color(0xFF10B981) else Teal500,
        trackColor = Color(0xFFE2E8F0),
        strokeCap = StrokeCap.Round
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = if (isAllChecked) "All $totalCount criteria satisfied! Laboratory cleared."
          else "$checkedCount of $totalCount items completed (${(progressFraction * 100).toInt()}%)",
          style = MaterialTheme.typography.bodySmall.copy(
            color = if (isAllChecked) Color(0xFF15803D) else Color(0xFF475569),
            fontWeight = if (isAllChecked) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.5.sp
          )
        )

        Text(
          text = "PPE $ppeCheckedCount/$ppeTotal • Rules $rulesCheckedCount/$rulesTotal",
          style = MaterialTheme.typography.labelSmall.copy(
            color = Color(0xFF64748B),
            fontSize = 10.5.sp
          )
        )
      }
    }
  }
}

/**
 * Section subheader with pill badge indicator.
 */
@Composable
private fun SectionHeaderBadge(
  title: String,
  badgeText: String,
  isComplete: Boolean,
  icon: ImageVector
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 10.dp, bottom = 4.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (isComplete) Color(0xFF0D9488) else Navy900,
        modifier = Modifier.size(16.dp)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = Navy900,
          letterSpacing = 0.5.sp,
          fontSize = 11.sp
        )
      )
    }

    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(if (isComplete) Color(0xFFDCFCE7) else Color(0xFFF1F5F9))
        .border(
          1.dp,
          if (isComplete) Color(0xFF86EFAC) else Color(0xFFCBD5E1),
          RoundedCornerShape(12.dp)
        )
        .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
      Text(
        text = badgeText,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = if (isComplete) Color(0xFF15803D) else Color(0xFF64748B),
          fontSize = 9.sp
        )
      )
    }
  }
}

/**
 * Tactile, interactive checklist item card with minimum 48dp touch target.
 */
@Composable
private fun SafetyChecklistItemCard(
  item: SafetyChecklistItem,
  isChecked: Boolean,
  onToggle: () -> Unit
) {
  val cardBg by animateColorAsState(
    targetValue = if (isChecked) Color(0xFFF0FDF4) else Color.White,
    animationSpec = tween(150),
    label = "checkCardBg"
  )
  val cardBorder by animateColorAsState(
    targetValue = if (isChecked) Color(0xFF86EFAC) else Color(0xFFE2E8F0),
    animationSpec = tween(150),
    label = "checkCardBorder"
  )

  Surface(
    onClick = onToggle,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("safety_checklist_item_${item.id}"),
    shape = RoundedCornerShape(10.dp),
    color = cardBg,
    border = BorderStroke(1.2.dp, cardBorder),
    shadowElevation = if (isChecked) 0.dp else 1.dp
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
      // Checkbox
      Checkbox(
        checked = isChecked,
        onCheckedChange = { onToggle() },
        colors = CheckboxDefaults.colors(
          checkedColor = Color(0xFF10B981),
          uncheckedColor = Color(0xFF94A3B8)
        ),
        modifier = Modifier
          .size(24.dp)
          .testTag("safety_checklist_checkbox_${item.id}")
      )

      Spacer(modifier = Modifier.width(12.dp))

      // Custom icon
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(
            if (isChecked) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = getChecklistIcon(item.iconType),
          contentDescription = null,
          tint = if (isChecked) Color(0xFF15803D) else Color(0xFF475569),
          modifier = Modifier.size(18.dp)
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium.copy(
              fontWeight = FontWeight.Bold,
              color = if (isChecked) Color(0xFF0F172A) else Color(0xFF1E293B),
              fontSize = 13.sp
            )
          )
          if (item.isMandatory) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "REQUIRED",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = if (isChecked) Color(0xFF15803D) else Color(0xFFDC2626),
                fontSize = 8.5.sp
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = item.description,
          style = MaterialTheme.typography.bodySmall.copy(
            color = if (isChecked) Color(0xFF334155) else Color(0xFF64748B),
            fontSize = 11.sp,
            lineHeight = 15.sp
          )
        )
      }
    }
  }
}

/**
 * Celebratory award banner displayed when all items are verified.
 */
@Composable
private fun SafetySavvyAwardUnlockedCard() {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 10.dp)
      .testTag("safety_savvy_award_card"),
    colors = CardDefaults.cardColors(
      containerColor = Color(0xFFFEF3C7)
    ),
    border = BorderStroke(1.5.dp, Color(0xFFF59E0B)),
    shape = RoundedCornerShape(12.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(Color(0xFFD97706)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.MilitaryTech,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(28.dp)
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "SAFETY SAVVY BADGE UNLOCKED!",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Black,
              color = Color(0xFF92400E),
              fontSize = 11.5.sp
            )
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "★",
            color = Color(0xFFD97706),
            fontSize = 14.sp
          )
        }
        Text(
          text = "You have met all safety standards. This achievement will be logged in your laboratory transcript.",
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF78350F),
            fontSize = 11.sp,
            lineHeight = 15.sp
          )
        )
      }
    }
  }
}

/**
 * Sticky footer with strict proceed gating.
 */
@Composable
private fun SafetyChecklistFooter(
  isAllChecked: Boolean,
  remainingCount: Int,
  onDismiss: () -> Unit,
  onProceed: () -> Unit
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    color = Color.White,
    shadowElevation = 8.dp,
    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.outlinedButtonColors(
          contentColor = Color(0xFF475569)
        ),
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        modifier = Modifier
          .height(48.dp)
          .testTag("safety_checklist_cancel_button")
      ) {
        Text("Exit Lab", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
      }

      Spacer(modifier = Modifier.width(10.dp))

      Button(
        onClick = onProceed,
        enabled = isAllChecked,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isAllChecked) Color(0xFF0F766E) else Color(0xFF94A3B8),
          disabledContainerColor = Color(0xFFE2E8F0),
          contentColor = Color.White,
          disabledContentColor = Color(0xFF94A3B8)
        ),
        elevation = ButtonDefaults.buttonElevation(
          defaultElevation = if (isAllChecked) 3.dp else 0.dp
        ),
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("safety_checklist_proceed_button")
      ) {
        Icon(
          imageVector = if (isAllChecked) Icons.Default.LockOpen else Icons.Default.Lock,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (isAllChecked) "Proceed to Lab Workspace"
          else "Check All to Proceed ($remainingCount left)",
          fontWeight = FontWeight.Bold,
          fontSize = 12.5.sp
        )
        if (isAllChecked) {
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}

/**
 * Standalone 'Safety Savvy' badge chip for display inside the lab workspace or dashboard.
 */
@Composable
fun SafetySavvyBadgePill(
  modifier: Modifier = Modifier,
  badge: SafetySavvyBadge? = null,
  onClick: (() -> Unit)? = null
) {
  val surfaceModifier = modifier
    .testTag("safety_savvy_badge_pill")
    .let { if (onClick != null) it.clickable { onClick() } else it }

  Surface(
    modifier = surfaceModifier,
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFFFEF3C7),
    border = BorderStroke(1.2.dp, Color(0xFFD97706)),
    shadowElevation = 2.dp
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
      Icon(
        imageVector = Icons.Default.MilitaryTech,
        contentDescription = "Safety Savvy Badge",
        tint = Color(0xFFD97706),
        modifier = Modifier.size(16.dp)
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = badge?.title ?: "Safety Savvy",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = Color(0xFF92400E),
          fontSize = 11.sp
        )
      )
      Spacer(modifier = Modifier.width(4.dp))
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(Color(0xFF16A34A))
      )
    }
  }
}

/**
 * Reusable inline card for Department Apparatus / Pre-Lab briefing.
 */
@Composable
fun SafetyFirstChecklistCard(
  departmentId: String? = null,
  isCompleted: Boolean = false,
  onOpenChecklist: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("safety_first_checklist_card"),
    colors = CardDefaults.cardColors(
      containerColor = if (isCompleted) Color(0xFFF0FDF4) else Color(0xFFFFFBEB)
    ),
    border = BorderStroke(
      1.dp,
      if (isCompleted) Color(0xFF86EFAC) else Color(0xFFFCD34D)
    ),
    shape = RoundedCornerShape(12.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(
            if (isCompleted) Color(0xFF10B981) else Color(0xFFF59E0B)
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Security,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(22.dp)
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "SAFETY FIRST PROTOCOL",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = if (isCompleted) Color(0xFF15803D) else Color(0xFF92400E),
              fontSize = 10.5.sp
            )
          )
          Spacer(modifier = Modifier.width(6.dp))
          if (isCompleted) {
            Text(
              text = "• Safety Savvy Awarded",
              style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF16A34A),
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
              )
            )
          }
        }
        Text(
          text = if (isCompleted) "All essential PPE & safety rules verified for this session."
          else "Inspect PPE (goggles, gloves, lab coat) & safety rules before starting.",
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF334155),
            fontSize = 11.5.sp
          )
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Button(
        onClick = onOpenChecklist,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isCompleted) Color(0xFF0F766E) else Navy900,
          contentColor = Color.White
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.testTag("open_safety_checklist_button")
      ) {
        Text(
          text = if (isCompleted) "Review" else "Verify",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

/**
 * Maps icon types to expressive Material 3 icons.
 */
private fun getChecklistIcon(iconType: String): ImageVector {
  return when (iconType.uppercase()) {
    "GOGGLES" -> Icons.Default.Visibility
    "GLOVES" -> Icons.Default.PanTool
    "COAT" -> Icons.Default.Checkroom
    "FOOD" -> Icons.Default.Fastfood
    "EMERGENCY" -> Icons.Default.Emergency
    "MSDS" -> Icons.Default.Description
    "DILUTION" -> Icons.Default.WaterDrop
    "HEAT" -> Icons.Default.Whatshot
    "SHIELD" -> Icons.Default.Security
    else -> Icons.Default.Check
  }
}
