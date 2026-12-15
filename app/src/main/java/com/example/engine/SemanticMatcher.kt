package com.example.engine

import com.example.data.ChemicalsData
import com.example.data.EnhancedPracticalsData
import com.example.data.ExperimentsData
import com.example.data.LablockSimulationsData
import kotlin.math.sqrt

enum class MatchItemKind(val label: String) {
  EXPERIMENT("Lab Experiment"),
  PRACTICAL_3D("3D Guided Practical"),
  CLINICAL_SIM("Clinical Sim"),
  REAGENT("Chemical Reagent")
}

data class SemanticDocument(
  val id: String,
  val kind: MatchItemKind,
  val title: String,
  val subtitle: String,
  val category: String,
  val corpusText: String,
  val vector: Map<String, Double>,
  val norm: Double
)

data class SemanticMatchResult(
  val id: String,
  val kind: MatchItemKind,
  val title: String,
  val subtitle: String,
  val category: String,
  val similarity: Double,
  val matchedTerms: List<String>
)

object SemanticMatcher {

  private val stopWords = setOf(
    "the", "and", "for", "with", "from", "into", "that", "this", "what", "how",
    "why", "when", "where", "which", "about", "using", "used", "during", "between",
    "determine", "study", "observe", "measure", "calculate", "test", "lab", "experiment"
  )

  private val documents: List<SemanticDocument> by lazy { buildIndex() }

  internal fun tokenizeAndWeight(text: String): Map<String, Double> {
    val clean = text.lowercase()
      .replace(Regex("[^a-z0-9+\\-\\s]"), " ")
    val words = clean.split(Regex("\\s+"))
      .map { it.trim() }
      .filter { it.length >= 2 && it !in stopWords }

    val weights = HashMap<String, Double>(words.size * 3)
    for (word in words) {
      weights[word] = (weights[word] ?: 0.0) + 2.0
      if (word.length >= 4) {
        for (i in 0..(word.length - 3)) {
          val trigram = "3g:${word.substring(i, i + 3)}"
          weights[trigram] = (weights[trigram] ?: 0.0) + 0.55
        }
      }
    }
    return weights
  }

  internal fun vectorNorm(vec: Map<String, Double>): Double {
    var sum = 0.0
    for (v in vec.values) sum += v * v
    return sqrt(sum)
  }

  internal fun cosineSimilarity(
    a: Map<String, Double>,
    normA: Double,
    b: Map<String, Double>,
    normB: Double
  ): Double {
    if (normA <= 0.0 || normB <= 0.0 || a.isEmpty() || b.isEmpty()) return 0.0
    val smaller = if (a.size <= b.size) a else b
    val larger = if (a.size <= b.size) b else a
    var dot = 0.0
    for ((k, v) in smaller) {
      val other = larger[k]
      if (other != null) dot += v * other
    }
    return (dot / (normA * normB)).coerceIn(0.0, 1.0)
  }

  private fun makeDoc(
    id: String,
    kind: MatchItemKind,
    title: String,
    subtitle: String,
    category: String,
    rawText: String
  ): SemanticDocument {
    val weighted = tokenizeAndWeight("$title $title $category $rawText")
    return SemanticDocument(
      id = id,
      kind = kind,
      title = title,
      subtitle = subtitle,
      category = category,
      corpusText = "$title $category $rawText".lowercase(),
      vector = weighted,
      norm = vectorNorm(weighted)
    )
  }

  private fun buildIndex(): List<SemanticDocument> {
    val docs = mutableListOf<SemanticDocument>()

    ExperimentsData.all.forEach { exp ->
      val body = buildString {
        append(exp.aim).append(' ')
        append(exp.theoryMarkdown).append(' ')
        append(exp.expectedObservations).append(' ')
        append(exp.chemicalEquations.joinToString(" ")).append(' ')
        append(exp.steps.joinToString(" ") { "${it.instruction} ${it.hint}" })
      }
      docs += makeDoc(
        id = exp.id,
        kind = MatchItemKind.EXPERIMENT,
        title = exp.title,
        subtitle = "${exp.departmentId.replaceFirstChar { it.uppercase() }} • ${exp.level} • ${exp.durationMinutes} min",
        category = exp.departmentId,
        rawText = body
      )
    }

    EnhancedPracticalsData.list.forEach { practical ->
      val body = buildString {
        append(practical.course).append(' ')
        append(practical.objective).append(' ')
        append(practical.viva).append(' ')
        append(practical.steps.joinToString(" ") { "${it.title} ${it.instruction} ${it.why}" })
      }
      docs += makeDoc(
        id = practical.id,
        kind = MatchItemKind.PRACTICAL_3D,
        title = practical.title,
        subtitle = "${practical.course} • ${practical.steps.size} 3D steps",
        category = "3D Practical",
        rawText = body
      )
    }

    LablockSimulationsData.practicals.forEach { sim ->
      val body = buildString {
        append(sim.aim).append(' ')
        append(sim.principle).append(' ')
        append(sim.procedure.joinToString(" "))
      }
      docs += makeDoc(
        id = sim.id,
        kind = MatchItemKind.CLINICAL_SIM,
        title = sim.title,
        subtitle = "${sim.category} • ${sim.level} • ${sim.minutes} min",
        category = sim.category,
        rawText = body
      )
    }

    ChemicalsData.list.forEach { chem ->
      val body = buildString {
        append(chem.formula).append(' ')
        append(chem.msds.iupacName).append(' ')
        append(chem.msds.casNumber).append(' ')
        append(chem.hazards.joinToString(" ") { it.name }).append(' ')
        append(chem.msds.storageAdvice).append(' ')
        append(chem.msds.spillHandling)
      }
      docs += makeDoc(
        id = chem.id,
        kind = MatchItemKind.REAGENT,
        title = "${chem.name} (${chem.formula})",
        subtitle = "CAS ${chem.msds.casNumber} • MW ${chem.msds.molecularWeight} g/mol",
        category = when {
          chem.isAcid -> "Acid Reagent"
          chem.isBase -> "Base Reagent"
          chem.isOxidizer -> "Oxidizer Reagent"
          chem.isFlammable -> "Flammable Solvent"
          else -> "Reagent"
        },
        rawText = body
      )
    }

    return docs
  }

  fun search(
    query: String,
    expandedTerms: List<String> = emptyList(),
    limit: Int = 18
  ): List<SemanticMatchResult> {
    val combinedQuery = buildString {
      append(query.trim())
      if (expandedTerms.isNotEmpty()) {
        append(' ')
        append(expandedTerms.joinToString(" "))
      }
    }.trim()

    if (combinedQuery.isBlank()) return emptyList()

    val qVec = tokenizeAndWeight(combinedQuery)
    val qNorm = vectorNorm(qVec)
    val queryTokens = (query.lowercase().split(Regex("\\s+")) + expandedTerms.map { it.lowercase() })
      .map { it.trim().replace(Regex("[^a-z0-9+\\-]"), "") }
      .filter { it.length >= 2 && it !in stopWords }
      .distinct()

    return documents.mapNotNull { doc ->
      val cos = cosineSimilarity(qVec, qNorm, doc.vector, doc.norm)
      val directHits = queryTokens.filter { tok -> doc.corpusText.contains(tok) }
      val phraseBonus = if (query.trim().length >= 3 && doc.title.lowercase().contains(query.trim().lowercase())) 0.22 else 0.0
      val finalScore = (cos + phraseBonus).coerceIn(0.0, 1.0)
      if (finalScore < 0.06 && directHits.isEmpty()) {
        null
      } else {
        SemanticMatchResult(
          id = doc.id,
          kind = doc.kind,
          title = doc.title,
          subtitle = doc.subtitle,
          category = doc.category,
          similarity = finalScore,
          matchedTerms = directHits.take(4)
        )
      }
    }
      .sortedByDescending { it.similarity }
      .take(limit)
  }
}
