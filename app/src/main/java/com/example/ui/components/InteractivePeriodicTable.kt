package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PeriodicTableData
import com.example.data.model.Chemical
import com.example.data.model.ChemicalElement
import com.example.data.model.ElementCategory
import com.example.data.model.StandardState
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import java.util.Locale

/**
 * Interactive Periodic Table component supporting:
 * - Real-time element selection
 * - Full chemical, physical, and spectroscopic properties inspection
 * - Category, phase, and keyword filtering
 * - Direct mapping to laboratory experiment ingredients / reagents
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractivePeriodicTable(
  modifier: Modifier = Modifier,
  initialSelectedSymbol: String = "Fe",
  onSelectElementForExperiment: ((chemical: Chemical, amount: Double) -> Unit)? = null,
  onDismiss: (() -> Unit)? = null
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf<ElementCategory?>(null) }
  var selectedState by remember { mutableStateOf<StandardState?>(null) }
  var isGridView by remember { mutableStateOf(false) } // Default to responsive card list for clean mobile vertical flow

  val allElements = remember { PeriodicTableData.elements }

  var selectedElement by remember {
    mutableStateOf(PeriodicTableData.getBySymbol(initialSelectedSymbol) ?: allElements.first { it.symbol == "Fe" })
  }

  var ingredientDoseGrams by remember { mutableStateOf(10.0) }
  var ingredientAddedNotice by remember { mutableStateOf<String?>(null) }

  val filteredElements = remember(searchQuery, selectedCategory, selectedState, allElements) {
    allElements.filter { el ->
      val matchesSearch = if (searchQuery.isBlank()) true else {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        el.name.lowercase(Locale.ROOT).contains(q) ||
            el.symbol.lowercase(Locale.ROOT).contains(q) ||
            el.atomicNumber.toString() == q ||
            el.category.displayName.lowercase(Locale.ROOT).contains(q)
      }
      val matchesCategory = selectedCategory == null || el.category == selectedCategory
      val matchesState = selectedState == null || el.standardState == selectedState
      matchesSearch && matchesCategory && matchesState
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFFF8FAFC))
      .testTag("interactive_periodic_table")
  ) {
    // -------------------------------------------------------------------------
    // 1. TOP HEADER & SEARCH BAR
    // -------------------------------------------------------------------------
    Surface(
      color = Navy900,
      shadowElevation = 4.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .background(Teal500.copy(alpha = 0.2f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(imageVector = Icons.Default.Science, contentDescription = null, tint = Teal500, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "PERIODIC TABLE OF ELEMENTS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Teal500, letterSpacing = 1.sp)
              )
              Text(
                text = "Interactive Chemistry Ingredients",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            // View Mode Toggle (Grid vs Cards)
            IconButton(
              onClick = { isGridView = !isGridView },
              modifier = Modifier.testTag("toggle_periodic_view_mode")
            ) {
              Icon(
                imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                contentDescription = "Switch View Mode",
                tint = Color.White
              )
            }

            if (onDismiss != null) {
              IconButton(onClick = onDismiss) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Input Field
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search by symbol (Fe), name (Iron), or atomic number (26)...", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
          leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Teal500, modifier = Modifier.size(18.dp)) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF1E293B),
            unfocusedContainerColor = Color(0xFF1E293B),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Teal500,
            unfocusedBorderColor = Color(0xFF334155)
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("periodic_search_input")
        )
      }
    }

    // -------------------------------------------------------------------------
    // 2. CATEGORY & STATE FILTER CHIPS ROW
    // -------------------------------------------------------------------------
    LazyRow(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color.White)
        .padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      item {
        FilterChipBadge(
          label = "All Elements (${allElements.size})",
          isSelected = selectedCategory == null && selectedState == null,
          accentColor = Navy900,
          onClick = {
            selectedCategory = null
            selectedState = null
          }
        )
      }

      items(ElementCategory.values()) { category ->
        FilterChipBadge(
          label = category.shortLabel,
          isSelected = selectedCategory == category,
          accentColor = category.color,
          onClick = {
            selectedCategory = if (selectedCategory == category) null else category
          }
        )
      }

      item {
        FilterChipBadge(
          label = "Solids",
          isSelected = selectedState == StandardState.SOLID,
          accentColor = Color(0xFF475569),
          onClick = { selectedState = if (selectedState == StandardState.SOLID) null else StandardState.SOLID }
        )
      }
      item {
        FilterChipBadge(
          label = "Liquids",
          isSelected = selectedState == StandardState.LIQUID,
          accentColor = Color(0xFF0284C7),
          onClick = { selectedState = if (selectedState == StandardState.LIQUID) null else StandardState.LIQUID }
        )
      }
      item {
        FilterChipBadge(
          label = "Gases",
          isSelected = selectedState == StandardState.GAS,
          accentColor = Color(0xFF7C3AED),
          onClick = { selectedState = if (selectedState == StandardState.GAS) null else StandardState.GAS }
        )
      }
    }

    // Ingredient Added Confirmation Notice
    AnimatedVisibility(visible = ingredientAddedNotice != null) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFF059669))
          .padding(horizontal = 14.dp, vertical = 8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = ingredientAddedNotice ?: "", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
          IconButton(onClick = { ingredientAddedNotice = null }, modifier = Modifier.size(24.dp)) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Dismiss", tint = Color.White, modifier = Modifier.size(14.dp))
          }
        }
      }
    }

    // -------------------------------------------------------------------------
    // 3. MAIN BODY: PERIODIC TABLE (GRID OR CARD LIST) + ELEMENT DETAIL CARD
    // -------------------------------------------------------------------------
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(12.dp)
    ) {
      // 3A. Elements Explorer
      if (isGridView) {
        // Horizontally Scrollable 18-Group Periodic Table Matrix
        Card(
          colors = CardDefaults.cardColors(containerColor = Color.White),
          border = BorderStroke(1.dp, BorderLight),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("PERIODIC TABLE GRID (GROUPS 1 - 18)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
              Text("Scroll horizontally ⇄", fontSize = 10.sp, color = Teal500, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Periodic Grid
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (period in 1..7) {
                  Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (group in 1..18) {
                      val element = allElements.find { it.period == period && it.group == group }
                      if (element != null) {
                        val isSelected = element.symbol == selectedElement.symbol
                        val isFiltered = filteredElements.contains(element)
                        PeriodicGridTile(
                          element = element,
                          isSelected = isSelected,
                          isDimmed = !isFiltered,
                          onClick = { selectedElement = element }
                        )
                      } else {
                        // Empty slot in periodic grid
                        Box(modifier = Modifier.size(54.dp))
                      }
                    }
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Lanthanides (Period 6, 4f) & Actinides (Period 7, 5f)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))

                // F-block sub rows
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  allElements.filter { it.category == ElementCategory.LANTHANIDE || it.category == ElementCategory.ACTINIDE }.forEach { el ->
                    PeriodicGridTile(
                      element = el,
                      isSelected = el.symbol == selectedElement.symbol,
                      isDimmed = !filteredElements.contains(el),
                      onClick = { selectedElement = el }
                    )
                  }
                }
              }
            }
          }
        }
      } else {
        // Quick Carousel / Card List of matching elements
        Card(
          colors = CardDefaults.cardColors(containerColor = Color.White),
          border = BorderStroke(1.dp, BorderLight),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "ELEMENTS SELECTOR (${filteredElements.size} Available)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
              )
              Text("Tap to inspect properties", fontSize = 10.sp, color = Teal500)
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              items(filteredElements, key = { it.symbol }) { el ->
                val isSelected = el.symbol == selectedElement.symbol
                ElementSelectCard(
                  element = el,
                  isSelected = isSelected,
                  onClick = { selectedElement = el }
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // -----------------------------------------------------------------------
      // 3B. SELECTED ELEMENT COMPREHENSIVE PROPERTIES & INGREDIENT PANEL
      // -----------------------------------------------------------------------
      ElementDetailedPropertiesCard(
        element = selectedElement,
        dosageGrams = ingredientDoseGrams,
        onDosageChange = { ingredientDoseGrams = it },
        onUseAsIngredient = {
          val chem = PeriodicTableData.toExperimentChemical(selectedElement)
          ingredientAddedNotice = "Added ${ingredientDoseGrams.toInt()}g of ${chem.name} to reaction vessel!"
          onSelectElementForExperiment?.invoke(chem, ingredientDoseGrams)
        }
      )
    }
  }
}

/**
 * Detailed property inspection card for the currently selected chemical element.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ElementDetailedPropertiesCard(
  element: ChemicalElement,
  dosageGrams: Double,
  onDosageChange: (Double) -> Unit,
  onUseAsIngredient: () -> Unit
) {
  val catColor = element.category.color
  val catBg = element.category.badgeBg

  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("element_detail_card")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // 1. Hero Element Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          // Large Element Chemical Symbol Box
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(catColor.copy(alpha = 0.12f))
              .border(2.dp, catColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "${element.atomicNumber}",
                fontSize = 10.sp,
                color = catColor,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = element.symbol,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Navy900
              )
            }
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column {
            Text(
              text = element.name,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Navy900)
            )
            Text(
              text = "Atomic Mass: ${String.format(Locale.US, "%.3f", element.atomicMass)} u",
              style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF64748B),
                fontSize = 11.sp
              )
            )
          }
        }

        // Category & State Badges
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Surface(
            color = catColor,
            shape = RoundedCornerShape(6.dp)
          ) {
            Text(
              text = element.category.displayName.uppercase(Locale.US),
              color = Color.White,
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }

          Surface(
            color = Color(0xFFF1F5F9),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, BorderLight)
          ) {
            Text(
              text = "State: ${element.standardState.displayName}",
              color = Navy900,
              fontSize = 9.5.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 2. Scientific Summary
      Text(
        text = element.summary,
        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF334155), lineHeight = 17.sp, fontSize = 12.sp)
      )

      Spacer(modifier = Modifier.height(14.dp))

      // 3. Physical & Chemical Parameters Grid
      Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = "THERMODYNAMIC & ATOMIC PROPERTIES",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Teal500,
              letterSpacing = 0.5.sp
            )
          )

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PropertyBox(
              title = "Electronegativity",
              value = element.electronegativity?.let { String.format(Locale.US, "%.2f", it) } ?: "—",
              subtext = "Pauling Scale",
              modifier = Modifier.weight(1f)
            )
            PropertyBox(
              title = "Density (STP)",
              value = element.densityGPerCm3?.let { String.format(Locale.US, "%.3f", it) } ?: "—",
              subtext = "g/cm³",
              modifier = Modifier.weight(1f)
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PropertyBox(
              title = "Melting Point",
              value = element.meltingPointCelsius?.let { "${it.toInt()} °C" } ?: "—",
              subtext = element.meltingPointCelsius?.let { "${(it + 273.15).toInt()} K" } ?: "Sublimes",
              modifier = Modifier.weight(1f)
            )
            PropertyBox(
              title = "Boiling Point",
              value = element.boilingPointCelsius?.let { "${it.toInt()} °C" } ?: "—",
              subtext = element.boilingPointCelsius?.let { "${(it + 273.15).toInt()} K" } ?: "—",
              modifier = Modifier.weight(1f)
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Electron configuration and Oxidation states
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PropertyBox(
              title = "Electron Config",
              value = element.electronConfiguration,
              subtext = "Period ${element.period}, ${element.block}-block",
              modifier = Modifier.weight(1.2f)
            )
            PropertyBox(
              title = "Oxidation States",
              value = if (element.oxidationStates.isEmpty()) "0 (Inert)" else element.oxidationStates.joinToString(", ") { if (it > 0) "+$it" else "$it" },
              subtext = "Common ionic charges",
              modifier = Modifier.weight(1f)
            )
          }
        }
      }

      // 4. Flame Spectroscopy Emission Color (if applicable)
      if (element.flameColor != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFFEF3C7))
            .border(1.dp, Color(0xFFFCD34D), RoundedCornerShape(10.dp))
            .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(CircleShape)
              .background(element.flameColorHex ?: Color(0xFFF59E0B))
              .border(1.5.dp, Color.White, CircleShape)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "FLAME TEST EMISSION COLOR",
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF92400E)
            )
            Text(
              text = element.flameColor,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF78350F)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // 5. Role in Chemical Experiments
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFFEFF6FF))
          .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(10.dp))
          .padding(10.dp)
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.Science, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "EXPERIMENT LAB APPLICATION",
              fontSize = 9.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1E40AF)
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = element.labExperimentRole,
            fontSize = 11.5.sp,
            color = Color(0xFF1E3A8A),
            lineHeight = 16.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 6. "Use as Experiment Ingredient" Action Panel
      Card(
        colors = CardDefaults.cardColors(containerColor = Navy900),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "DISPENSE AS EXPERIMENT INGREDIENT",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Teal500, fontSize = 9.5.sp)
              )
              Text(
                text = element.suggestedReagentName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
              )
            }

            // Quick mass selector stepper
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              listOf(5.0, 10.0, 25.0).forEach { dose ->
                val isSelected = dosageGrams == dose
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) Teal500 else Color(0xFF1E293B))
                    .clickable { onDosageChange(dose) }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                  Text(
                    text = "${dose.toInt()}g",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Navy900 else Color.White
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Button(
            onClick = onUseAsIngredient,
            colors = ButtonDefaults.buttonColors(containerColor = Teal500),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(46.dp)
              .testTag("use_element_as_ingredient_button")
          ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Navy900, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Add ${dosageGrams.toInt()}g of ${element.symbol} to Experiment Vessel",
              color = Navy900,
              fontWeight = FontWeight.Bold,
              fontSize = 12.5.sp
            )
          }
        }
      }
    }
  }
}

/**
 * Mini cell tile for the full 18-column Periodic Table grid.
 */
@Composable
private fun PeriodicGridTile(
  element: ChemicalElement,
  isSelected: Boolean,
  isDimmed: Boolean,
  onClick: () -> Unit
) {
  val catColor = element.category.color
  val tileBg = if (isSelected) Teal500.copy(alpha = 0.3f) else catColor.copy(alpha = if (isDimmed) 0.05f else 0.15f)
  val borderColor = if (isSelected) Teal500 else if (isDimmed) Color(0xFFE2E8F0) else catColor.copy(alpha = 0.5f)

  Box(
    modifier = Modifier
      .size(54.dp)
      .clip(RoundedCornerShape(6.dp))
      .background(tileBg)
      .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(6.dp))
      .clickable { onClick() }
      .padding(2.dp)
      .testTag("element_tile_${element.symbol.lowercase(Locale.ROOT)}"),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Text(
        text = "${element.atomicNumber}",
        fontSize = 8.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (isDimmed) Color(0xFF94A3B8) else catColor
      )
      Text(
        text = element.symbol,
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        color = if (isDimmed) Color(0xFF94A3B8) else Navy900
      )
      Text(
        text = element.name,
        fontSize = 7.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = if (isDimmed) Color(0xFF94A3B8) else Color(0xFF475569)
      )
    }
  }
}

/**
 * Card representation of an element in the responsive selection carousel.
 */
@Composable
private fun ElementSelectCard(
  element: ChemicalElement,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  val catColor = element.category.color
  val borderColor = if (isSelected) Teal500 else BorderLight

  Surface(
    color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFF8FAFC),
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
    modifier = Modifier
      .width(110.dp)
      .clickable { onClick() }
      .testTag("element_card_${element.symbol.lowercase(Locale.ROOT)}")
  ) {
    Column(modifier = Modifier.padding(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "${element.atomicNumber}",
          fontSize = 9.sp,
          color = Color(0xFF64748B),
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold
        )
        Surface(
          color = catColor,
          shape = RoundedCornerShape(3.dp)
        ) {
          Text(
            text = element.standardState.displayName.take(1).uppercase(Locale.US),
            color = Color.White,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(2.dp))

      Text(
        text = element.symbol,
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        color = catColor
      )

      Text(
        text = element.name,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Navy900,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Text(
        text = "${element.atomicMass} u",
        fontSize = 9.sp,
        color = Color(0xFF64748B),
        fontFamily = FontFamily.Monospace
      )
    }
  }
}

@Composable
private fun PropertyBox(
  title: String,
  value: String,
  subtext: String,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(Color.White)
      .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
      .padding(8.dp)
  ) {
    Column {
      Text(text = title, fontSize = 9.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
      Spacer(modifier = Modifier.height(2.dp))
      Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Navy900)
      Text(text = subtext, fontSize = 8.5.sp, color = Color(0xFF94A3B8))
    }
  }
}

@Composable
private fun FilterChipBadge(
  label: String,
  isSelected: Boolean,
  accentColor: Color,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(if (isSelected) accentColor else Color(0xFFF1F5F9))
      .border(1.dp, if (isSelected) accentColor else BorderLight, RoundedCornerShape(8.dp))
      .clickable { onClick() }
      .padding(horizontal = 10.dp, vertical = 6.dp)
  ) {
    Text(
      text = label,
      fontSize = 10.sp,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
      color = if (isSelected) Color.White else Navy900
    )
  }
}
