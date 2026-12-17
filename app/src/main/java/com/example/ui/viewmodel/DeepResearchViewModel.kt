package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.CloudLabRepository
import com.example.data.remote.ResearchBrief
import com.example.engine.MatchItemKind
import com.example.engine.SemanticMatchResult
import com.example.engine.SemanticMatcher
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

sealed interface ResearchPhase {
  data object Idle : ResearchPhase
  data class Running(val stepLabel: String, val progressFraction: Float) : ResearchPhase
  data class Completed(val brief: ResearchBrief) : ResearchPhase
  data class Error(val message: String) : ResearchPhase
}

data class ResearchAndMatchUiState(
  val researchQuery: String = "",
  val researchPhase: ResearchPhase = ResearchPhase.Idle,
  val sessionBriefs: List<ResearchBrief> = emptyList(),
  val searchQuery: String = "",
  val localMatches: List<SemanticMatchResult> = emptyList(),
  val aiExpandedTerms: List<String> = emptyList(),
  val aiSemanticSummary: String? = null,
  val isSemanticBoosting: Boolean = false,
  val semanticError: String? = null
)

class DeepResearchViewModel(
  private val repository: CloudLabRepository? = null
) : ViewModel() {

  private val _uiState = MutableStateFlow(ResearchAndMatchUiState())
  val uiState: StateFlow<ResearchAndMatchUiState> = _uiState.asStateFlow()

  private val briefSchema = Schema.obj(
    properties = mapOf(
      "title" to Schema.string(description = "Concise scientific title of the research brief"),
      "executiveSummary" to Schema.string(description = "Clear synthesis of scientific principles and context"),
      "methodology" to Schema.string(description = "Experimental design, mechanisms, equations, and analytical workflow"),
      "keyFindings" to Schema.array(
        items = Schema.string(),
        description = "4 to 6 concise, evidence-grounded findings or quantitative relationships"
      ),
      "safetyConsiderations" to Schema.string(description = "Lab PPE, chemical/biological safety, and medical disclaimers if applicable")
    )
  )

  private val semanticSchema = Schema.obj(
    properties = mapOf(
      "summary" to Schema.string(description = "One-sentence summary of what the student is looking for"),
      "expandedTerms" to Schema.array(
        items = Schema.string(),
        description = "8 to 14 domain keywords, chemical formulas, mechanisms, or diagnostic terms for similarity matching"
      )
    )
  )

  private fun buildBriefModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = briefSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
      }
    )

  private fun buildSemanticModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = semanticSchema
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig { thinkingLevel = level }
      }
    )

  private val primaryBriefModel by lazy { buildBriefModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
  private val fallbackBriefModel by lazy { buildBriefModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

  private val primarySemanticModel by lazy { buildSemanticModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
  private val fallbackSemanticModel by lazy { buildSemanticModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val msg = e.message.orEmpty().lowercase()
      if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
      return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
        listOf("unavailable", "overloaded", "high demand", "resource exhausted", "quota", "rate limit", "deadline exceeded")
          .any { it in msg }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    primary: GenerativeModel,
    fallback: GenerativeModel,
    block: suspend (GenerativeModel) -> T
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) throw e
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
  }

  fun updateResearchQuery(q: String) {
    _uiState.update { it.copy(researchQuery = q.take(500)) }
  }

  fun runDeepResearch(topicOverride: String? = null) {
    val query = (topicOverride ?: _uiState.value.researchQuery).trim()
    if (query.isBlank()) return

    _uiState.update {
      it.copy(
        researchQuery = query,
        researchPhase = ResearchPhase.Running("Formulating laboratory research plan...", 0.2f)
      )
    }

    viewModelScope.launch {
      try {
        val relatedMatches = SemanticMatcher.search(query, limit = 5)
          .filter { it.kind == MatchItemKind.EXPERIMENT || it.kind == MatchItemKind.PRACTICAL_3D || it.kind == MatchItemKind.CLINICAL_SIM }
        val relatedIds = relatedMatches.map { it.id }.distinct().take(6)
        val relatedContext = relatedMatches.joinToString("; ") { "${it.title} (${it.id})" }

        _uiState.update {
          it.copy(researchPhase = ResearchPhase.Running("Synthesizing scientific literature & mechanisms...", 0.52f))
        }

        val prompt = """
          Conduct a thorough, undergraduate/senior-secondary scientific research synthesis for a student using Scientia Lab.
          Research Topic: "$query"
          Related In-App Labs: ${relatedContext.ifBlank { "General laboratory curriculum" }}

          Requirements:
          - Ground explanations in verified physics, chemistry, biology, or clinical laboratory science principles.
          - Include balanced chemical equations or mathematical laws inside methodology when relevant.
          - Keep safetyConsiderations practical (PPE, fume hood, reagents, and for any health/clinical topic remind students that simulated values are for learning and to see a health worker or clinic for real care).
        """.trimIndent()

        val jsonText = runWithFallback(primaryBriefModel, fallbackBriefModel) { model ->
          val buffer = StringBuilder()
          model.generateContentStream(prompt).collect { chunk ->
            buffer.append(chunk.text.orEmpty())
          }
          buffer.toString()
        }

        if (jsonText.isBlank()) {
          _uiState.update {
            it.copy(researchPhase = ResearchPhase.Error("Model returned an empty research brief."))
          }
          return@launch
        }

        val signedInRepo = if (runCatching { Firebase.auth.currentUser }.getOrNull() != null) repository else null
        if (signedInRepo != null) {
          _uiState.update {
            it.copy(researchPhase = ResearchPhase.Running("Saving research brief to Cloud Firestore...", 0.85f))
          }
        }

        val obj = JSONObject(jsonText)
        val title = obj.optString("title", query.take(80)).trim()
        val summary = obj.optString("executiveSummary", "").trim()
        val methodology = obj.optString("methodology", "").trim()
        val safety = obj.optString("safetyConsiderations", "").trim()
        val findingsArr = obj.optJSONArray("keyFindings")
        val findings = if (findingsArr != null) {
          (0 until findingsArr.length()).map { findingsArr.optString(it).trim() }.filter { it.isNotBlank() }.take(10)
        } else {
          emptyList()
        }

        val savedId = if (signedInRepo != null) {
          signedInRepo.saveResearchBrief(
            query = query,
            title = title,
            executiveSummary = summary,
            methodology = methodology,
            keyFindings = findings,
            safetyConsiderations = safety,
            relatedLabIds = relatedIds
          ).getOrElse { "local_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        } else {
          "local_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        }

        val brief = ResearchBrief(
          id = savedId,
          query = query,
          title = title,
          executiveSummary = summary,
          methodology = methodology,
          keyFindings = findings,
          safetyConsiderations = safety,
          relatedLabIds = relatedIds
        )

        _uiState.update {
          it.copy(
            researchPhase = ResearchPhase.Completed(brief),
            sessionBriefs = listOf(brief) + it.sessionBriefs
          )
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Deep research timed out", e)
        _uiState.update {
          it.copy(researchPhase = ResearchPhase.Error("Research synthesis timed out. Please try again."))
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Deep research failed", e)
        _uiState.update {
          it.copy(researchPhase = ResearchPhase.Error(e.localizedMessage ?: "Failed to complete research brief."))
        }
      }
    }
  }

  fun deleteSessionBrief(briefId: String) {
    _uiState.update { state ->
      state.copy(sessionBriefs = state.sessionBriefs.filterNot { it.id == briefId })
    }
  }

  fun updateSearchQuery(query: String) {
    val clean = query.take(240)
    val matches = SemanticMatcher.search(clean)
    _uiState.update {
      it.copy(
        searchQuery = clean,
        localMatches = matches,
        aiExpandedTerms = emptyList(),
        aiSemanticSummary = null,
        semanticError = null
      )
    }
  }

  fun runAiSemanticMatch() {
    val query = _uiState.value.searchQuery.trim()
    if (query.isBlank() || _uiState.value.isSemanticBoosting) return

    _uiState.update { it.copy(isSemanticBoosting = true, semanticError = null) }

    viewModelScope.launch {
      try {
        val prompt = """
          A student searched Scientia Lab with: "$query"
          Extract related scientific concepts, chemical names/formulas, lab apparatus, or clinical diagnostic terms so cosine-similarity search can match the best experiments and reagents.
        """.trimIndent()

        val jsonText = runWithFallback(primarySemanticModel, fallbackSemanticModel) { model ->
          val buffer = StringBuilder()
          model.generateContentStream(prompt).collect { chunk ->
            buffer.append(chunk.text.orEmpty())
          }
          buffer.toString()
        }

        if (jsonText.isBlank()) {
          _uiState.update {
            it.copy(isSemanticBoosting = false, semanticError = "AI semantic matcher returned an empty response.")
          }
          return@launch
        }

        val obj = JSONObject(jsonText)
        val summary = obj.optString("summary", "").trim()
        val termsArr = obj.optJSONArray("expandedTerms")
        val terms = if (termsArr != null) {
          (0 until termsArr.length()).map { termsArr.optString(it).trim() }.filter { it.isNotBlank() }.take(14)
        } else {
          emptyList()
        }

        val boosted = SemanticMatcher.search(query, expandedTerms = terms)
        _uiState.update {
          it.copy(
            localMatches = boosted,
            aiExpandedTerms = terms,
            aiSemanticSummary = summary.takeIf { s -> s.isNotBlank() },
            isSemanticBoosting = false
          )
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Semantic match timed out", e)
        _uiState.update {
          it.copy(isSemanticBoosting = false, semanticError = "Semantic match timed out. Showing local similarity results.")
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Semantic match failed", e)
        _uiState.update {
          it.copy(
            isSemanticBoosting = false,
            semanticError = e.localizedMessage ?: "AI semantic boost failed."
          )
        }
      }
    }
  }

  private companion object {
    const val TAG = "DeepResearchVM"
    const val PRIMARY_TIMEOUT_MS = 25_000L
    const val FALLBACK_TIMEOUT_MS = 35_000L
  }
}
