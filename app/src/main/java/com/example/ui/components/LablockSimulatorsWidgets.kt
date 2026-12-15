package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LablockSimKind
import com.example.engine.ClinicalFlag
import com.example.engine.LablockClinicalEngine
import com.example.ui.theme.InkSlate500
import com.example.ui.theme.InkSlate600
import com.example.ui.theme.InkSlate800
import com.example.ui.theme.LineSlate200
import com.example.ui.theme.SurfaceSunken
import com.example.ui.theme.Teal600

@Composable
fun LablockCompletionProgressBar(
  completedCount: Int,
  totalCount: Int,
  modifier: Modifier = Modifier
) {
  val pct = LablockClinicalEngine.computeCompletionPercent(completedCount, totalCount)
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = "$completedCount of $totalCount labs complete",
        style = MaterialTheme.typography.bodySmall.copy(
          color = InkSlate500,
          fontSize = 11.sp
        )
      )
      Text(
        text = "$pct%",
        style = MaterialTheme.typography.bodySmall.copy(
          color = InkSlate800,
          fontWeight = FontWeight.SemiBold,
          fontSize = 11.sp
        )
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    LinearProgressIndicator(
      progress = { if (totalCount > 0) (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f },
      color = Color(0xFF0EA5E9),
      trackColor = LineSlate200,
      modifier = Modifier
        .fillMaxWidth()
        .height(5.dp)
        .clip(RoundedCornerShape(3.dp))
    )
  }
}

@Composable
fun LablockSimulationHost(kind: LablockSimKind) {
  when (kind) {
    LablockSimKind.CBC -> CBCSimWidget()
    LablockSimKind.CODON -> CodonSimWidget()
    LablockSimKind.PUNNETT -> PunnettSimWidget()
    LablockSimKind.DIAGNOSTIC_2X2 -> DiagnosticSimWidget()
    LablockSimKind.ACTION_POTENTIAL -> ActionPotentialSimWidget()
  }
}

@Composable
fun CBCSimWidget() {
  var isMale by remember { mutableStateOf(true) }
  var hb by remember { mutableStateOf("14") }
  var rbc by remember { mutableStateOf("4.8") }
  var hct by remember { mutableStateOf("42") }
  var wbc by remember { mutableStateOf("7") }
  var plt by remember { mutableStateOf("250") }

  val result = remember(isMale, hb, rbc, hct, wbc, plt) {
    LablockClinicalEngine.evaluateCbc(isMale, hb, rbc, hct, wbc, plt)
  }

  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("cbc_sim_widget")
  ) {
    // Sex selector
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      listOf(true to "Male", false to "Female").forEach { (maleOpt, label) ->
        val selected = isMale == maleOpt
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .weight(1f)
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) InkSlate800 else Color.White)
            .border(1.dp, if (selected) InkSlate800 else LineSlate200, RoundedCornerShape(8.dp))
            .clickable { isMale = maleOpt }
        ) {
          Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) Color.White else InkSlate600
          )
        }
      }
    }

    // Inputs grid (2 columns)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      DecimalField("Hb (g/dL)", hb, { hb = LablockClinicalEngine.sanitizeDecimalInput(it) }, Modifier.weight(1f))
      DecimalField("RBC (×10¹²/L)", rbc, { rbc = LablockClinicalEngine.sanitizeDecimalInput(it) }, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      DecimalField("Hct (%)", hct, { hct = LablockClinicalEngine.sanitizeDecimalInput(it) }, Modifier.weight(1f))
      DecimalField("WBC (×10⁹/L)", wbc, { wbc = LablockClinicalEngine.sanitizeDecimalInput(it) }, Modifier.weight(1f))
    }
    DecimalField("Platelets (×10⁹/L)", plt, { plt = LablockClinicalEngine.sanitizeDecimalInput(it) }, Modifier.fillMaxWidth())

    // Results table
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .border(1.dp, LineSlate200, RoundedCornerShape(10.dp))
        .background(Color.White)
        .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
      result.rows.forEachIndexed { idx, row ->
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = row.name, fontSize = 12.sp, color = InkSlate800, fontWeight = FontWeight.Medium)
            Text(text = "Ref: ${row.referenceRange}", fontSize = 10.sp, color = InkSlate500)
          }
          Text(
            text = row.valueDisplay,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkSlate800,
            modifier = Modifier.padding(end = 8.dp)
          )
          row.flag?.let { flag ->
            val (bg, fg) = when (flag) {
              ClinicalFlag.NORMAL -> Color(0xFFDCFCE7) to Color(0xFF166534)
              ClinicalFlag.LOW -> Color(0xFFFEF3C7) to Color(0xFF92400E)
              ClinicalFlag.HIGH -> Color(0xFFFEE2E2) to Color(0xFF991B1B)
            }
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(bg)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(text = flag.label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = fg)
            }
          }
        }
        if (idx < result.rows.lastIndex) {
          HorizontalDivider(color = LineSlate200, thickness = 0.75.dp)
        }
      }
    }

    if (result.morphologyHint.isNotBlank()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFFFEF3C7))
          .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
          .padding(12.dp)
      ) {
        Text(text = result.morphologyHint, fontSize = 12.sp, color = Color(0xFF78350F))
      }
    }

    Text(
      text = "Typical adult ranges. Simulated values for learning — use your laboratory's own reference ranges.",
      fontSize = 11.sp,
      color = InkSlate500
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CodonSimWidget() {
  var dna by remember { mutableStateOf("ATGGCCTTTAAATGA") }
  val res = remember(dna) { LablockClinicalEngine.evaluateCodons(dna) }

  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("codon_sim_widget")
  ) {
    OutlinedTextField(
      value = dna,
      onValueChange = { input ->
        dna = input.uppercase().filter { it in "ATGC" }.take(120)
      },
      label = { Text("DNA coding strand (A, T, G, C only)", fontSize = 12.sp) },
      singleLine = true,
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF0EA5E9),
        unfocusedBorderColor = LineSlate200,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
      ),
      modifier = Modifier.fillMaxWidth()
    )

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(SurfaceSunken)
        .border(1.dp, LineSlate200, RoundedCornerShape(10.dp))
        .padding(12.dp)
    ) {
      Text(text = "mRNA TRANSCRIPT", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = InkSlate500)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = res.mRna.ifEmpty { "-" },
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        color = InkSlate800
      )
    }

    Text(text = "Codons translated from first AUG", fontSize = 12.sp, color = InkSlate500)

    if (!res.hasStartCodon) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .border(1.dp, LineSlate200, RoundedCornerShape(10.dp))
          .background(Color.White)
          .padding(12.dp)
      ) {
        Text(text = "No ATG start codon found yet.", fontSize = 13.sp, color = InkSlate600)
      }
    } else {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        res.codons.forEach { item ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (item.isStop) Color(0xFFFEE2E2) else Color.White)
              .border(
                1.dp,
                if (item.isStop) Color(0xFFFECACA) else LineSlate200,
                RoundedCornerShape(6.dp)
              )
              .padding(horizontal = 8.dp, vertical = 5.dp)
          ) {
            Text(
              text = "${item.rnaCodon} = ${item.aminoAcid}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = if (item.isStop) Color(0xFF991B1B) else InkSlate800
            )
          }
        }
      }
    }
  }
}

@Composable
fun PunnettSimWidget() {
  val genotypes = listOf("AA", "Aa", "aa")
  var p1 by remember { mutableStateOf("Aa") }
  var p2 by remember { mutableStateOf("Aa") }
  val res = remember(p1, p2) { LablockClinicalEngine.evaluatePunnett(p1, p2) }

  Column(
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("punnett_sim_widget")
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
      GenotypeSelector("Parent 1", p1, genotypes, { p1 = it }, Modifier.weight(1f))
      GenotypeSelector("Parent 2", p2, genotypes, { p2 = it }, Modifier.weight(1f))
    }

    // 3x3 Punnett grid
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
        PunnettCell("", isHeader = true, modifier = Modifier.weight(1f))
        PunnettCell(res.parent2[0].toString(), isHeader = true, modifier = Modifier.weight(1f))
        PunnettCell(res.parent2[1].toString(), isHeader = true, modifier = Modifier.weight(1f))
      }
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
        PunnettCell(res.parent1[0].toString(), isHeader = true, modifier = Modifier.weight(1f))
        PunnettCell(res.grid[0][0], isHeader = false, modifier = Modifier.weight(1f))
        PunnettCell(res.grid[0][1], isHeader = false, modifier = Modifier.weight(1f))
      }
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
        PunnettCell(res.parent1[1].toString(), isHeader = true, modifier = Modifier.weight(1f))
        PunnettCell(res.grid[1][0], isHeader = false, modifier = Modifier.weight(1f))
        PunnettCell(res.grid[1][1], isHeader = false, modifier = Modifier.weight(1f))
      }
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Color.White)
        .border(1.dp, LineSlate200, RoundedCornerShape(10.dp))
        .padding(14.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Genotypes: AA ${res.countAA} : Aa ${res.countAa} : aa ${res.countaa}",
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
          color = InkSlate800
        )
        Text(
          text = "Phenotypes: dominant ${res.dominantCount} : recessive ${res.recessiveCount}",
          fontSize = 13.sp,
          color = InkSlate600
        )
      }
    }
  }
}

@Composable
private fun GenotypeSelector(
  label: String,
  selected: String,
  options: List<String>,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
    Text(text = label, fontSize = 12.sp, color = InkSlate500, fontWeight = FontWeight.Medium)
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
      options.forEach { g ->
        val active = selected == g
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .weight(1f)
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) InkSlate800 else Color.White)
            .border(1.dp, if (active) InkSlate800 else LineSlate200, RoundedCornerShape(8.dp))
            .clickable { onSelect(g) }
        ) {
          Text(
            text = g,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (active) Color.White else InkSlate600
          )
        }
      }
    }
  }
}

@Composable
private fun PunnettCell(text: String, isHeader: Boolean, modifier: Modifier = Modifier) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .clip(RoundedCornerShape(6.dp))
      .background(if (isHeader) SurfaceSunken else Color.White)
      .border(1.dp, LineSlate200, RoundedCornerShape(6.dp))
      .padding(vertical = 12.dp)
  ) {
    Text(
      text = text,
      fontSize = 14.sp,
      fontWeight = if (isHeader) FontWeight.SemiBold else FontWeight.Medium,
      color = InkSlate800,
      textAlign = TextAlign.Center
    )
  }
}

@Composable
fun DiagnosticSimWidget() {
  var tp by remember { mutableStateOf("90") }
  var fp by remember { mutableStateOf("20") }
  var fn by remember { mutableStateOf("10") }
  var tn by remember { mutableStateOf("180") }

  val metrics = remember(tp, fp, fn, tn) {
    LablockClinicalEngine.evaluateDiagnosticMatrix(tp, fp, fn, tn)
  }

  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("diagnostic_sim_widget")
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      IntField("True positive (TP)", tp, { tp = LablockClinicalEngine.sanitizeDigitsInput(it) }, Modifier.weight(1f))
      IntField("False positive (FP)", fp, { fp = LablockClinicalEngine.sanitizeDigitsInput(it) }, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      IntField("False negative (FN)", fn, { fn = LablockClinicalEngine.sanitizeDigitsInput(it) }, Modifier.weight(1f))
      IntField("True negative (TN)", tn, { tn = LablockClinicalEngine.sanitizeDigitsInput(it) }, Modifier.weight(1f))
    }

    val rows = listOf(
      "Sensitivity" to metrics.sensitivityPct,
      "Specificity" to metrics.specificityPct,
      "Positive Predictive Value (PPV)" to metrics.ppvPct,
      "Negative Predictive Value (NPV)" to metrics.npvPct,
      "Accuracy" to metrics.accuracyPct
    )

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .border(1.dp, LineSlate200, RoundedCornerShape(10.dp))
        .background(Color.White)
        .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
      rows.forEachIndexed { idx, (label, valStr) ->
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp)
        ) {
          Text(text = label, fontSize = 13.sp, color = InkSlate600)
          Text(text = valStr, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkSlate800)
        }
        if (idx < rows.lastIndex) {
          HorizontalDivider(color = LineSlate200, thickness = 0.75.dp)
        }
      }
    }

    Text(
      text = "PPV and NPV change with disease prevalence. Sensitivity and specificity do not.",
      fontSize = 11.sp,
      color = InkSlate500
    )
  }
}

@Composable
fun ActionPotentialSimWidget() {
  var stimulus by remember { mutableIntStateOf(10) }
  val res = remember(stimulus) { LablockClinicalEngine.evaluateActionPotential(stimulus) }

  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("action_potential_sim_widget")
  ) {
    Text(
      text = "Stimulus: +${res.stimulusMv} mV above resting (-70 mV)",
      fontSize = 13.sp,
      fontWeight = FontWeight.Medium,
      color = InkSlate800
    )

    Slider(
      value = stimulus.toFloat(),
      onValueChange = { stimulus = it.toInt().coerceIn(0, 40) },
      valueRange = 0f..40f,
      colors = SliderDefaults.colors(
        thumbColor = Color(0xFF0EA5E9),
        activeTrackColor = Color(0xFF0EA5E9)
      )
    )

    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = "Membrane potential: ${res.membranePotentialMv} mV",
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (res.thresholdReached) Teal600 else InkSlate600
      )
      Text(text = "Threshold: -55 mV", fontSize = 12.sp, color = InkSlate500)
    }

    LinearProgressIndicator(
      progress = { ((res.membranePotentialMv + 90).toFloat() / 130f).coerceIn(0f, 1f) },
      color = if (res.thresholdReached) Color(0xFF16A34A) else Color(0xFF0EA5E9),
      trackColor = LineSlate200,
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp)
        .clip(RoundedCornerShape(4.dp))
    )

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(if (res.thresholdReached) Color(0xFFF0FDF4) else Color.White)
        .border(
          1.dp,
          if (res.thresholdReached) Color(0xFF86EFAC) else LineSlate200,
          RoundedCornerShape(10.dp)
        )
        .padding(14.dp)
    ) {
      Text(
        text = res.summary,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        color = if (res.thresholdReached) Color(0xFF14532D) else InkSlate800
      )
    }
  }
}

@Composable
private fun DecimalField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label, fontSize = 11.sp) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    colors = OutlinedTextFieldDefaults.colors(
      focusedBorderColor = Color(0xFF0EA5E9),
      unfocusedBorderColor = LineSlate200,
      focusedContainerColor = Color.White,
      unfocusedContainerColor = Color.White
    ),
    modifier = modifier
  )
}

@Composable
private fun IntField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label, fontSize = 11.sp) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    colors = OutlinedTextFieldDefaults.colors(
      focusedBorderColor = Color(0xFF0EA5E9),
      unfocusedBorderColor = LineSlate200,
      focusedContainerColor = Color.White,
      unfocusedContainerColor = Color.White
    ),
    modifier = modifier
  )
}
