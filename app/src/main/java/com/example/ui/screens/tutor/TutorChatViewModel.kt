package com.example.ui.screens.tutor

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.Locale
import java.util.UUID

private const val TAG = "TutorChatViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
  "unavailable",
  "overloaded",
  "high demand",
  "resource exhausted",
  "resource_exhausted",
  "quota",
  "rate limit",
  "too many requests",
  "deadline exceeded"
)

enum class AssistantFocusMode(val label: String, val badge: String) {
  GENERAL("Lab Inquiry", "General"),
  HYPOTHESIS("Hypothesis Coach", "Hypothesis"),
  SAFETY("Safety Protocols", "Safety")
}

/**
 * Live telemetry snapshot of the user's active laboratory simulation,
 * injected into Firebase AI Gemini prompts for grounded contextual explanations.
 */
data class LabSimulationContext(
  val experimentTitle: String = "Acid-Base Titration (HCl + NaOH)",
  val departmentName: String = "Chemistry",
  val vesselType: String? = null,
  val reagentsInVessel: List<String> = emptyList(),
  val temperatureCelsius: Double? = null,
  val ph: Double? = null,
  val volumeMl: Double? = null,
  val isHeating: Boolean = false,
  val isStirring: Boolean = false,
  val isBoiling: Boolean = false,
  val hasPrecipitate: Boolean = false,
  val isEffervescing: Boolean = false,
  val activeReactionName: String? = null,
  val balancedEquation: String? = null,
  val netIonicEquation: String? = null,
  val enthalpyDeltaH: Double? = null,
  val currentStepText: String? = null,
  val completedStepsCount: Int = 0,
  val totalStepsCount: Int = 0,
  val recentObservations: List<String> = emptyList(),
  val extraTelemetry: Map<String, String> = emptyMap()
) {

  fun toObservationSummary(): String {
    val parts = mutableListOf<String>()
    if (activeReactionName != null) {
      parts.add(activeReactionName)
    } else if (reagentsInVessel.isNotEmpty()) {
      parts.add("Mixed: ${reagentsInVessel.joinToString(", ")}")
    }
    if (ph != null) {
      parts.add("pH ${String.format(Locale.US, "%.2f", ph)}")
    }
    if (temperatureCelsius != null) {
      parts.add("${String.format(Locale.US, "%.1f", temperatureCelsius)}°C")
    }
    if (volumeMl != null && volumeMl > 0.0) {
      parts.add("${String.format(Locale.US, "%.1f", volumeMl)} mL")
    }
    if (parts.isEmpty() && extraTelemetry.isNotEmpty()) {
      parts.addAll(extraTelemetry.entries.take(3).map { "${it.key}: ${it.value}" })
    }
    return if (parts.isEmpty()) {
      "Initial state, ready for investigation"
    } else {
      parts.joinToString(" • ")
    }
  }

  fun toTelemetryPromptBlock(): String {
    val lines = mutableListOf<String>()
    lines.add("[DEPARTMENT: $departmentName]")
    lines.add("[ACTIVE SIMULATION / EXPERIMENT: $experimentTitle]")
    vesselType?.let { lines.add("[APPARATUS / VESSEL: $it]") }
    if (reagentsInVessel.isNotEmpty()) {
      lines.add("[REAGENTS IN VESSEL: ${reagentsInVessel.joinToString(", ")}]")
    } else {
      lines.add("[REAGENTS IN VESSEL: None dispensed yet]")
    }

    val metrics = mutableListOf<String>()
    temperatureCelsius?.let { metrics.add("Temp=${String.format(Locale.US, "%.1f", it)}°C") }
    ph?.let { metrics.add("pH=${String.format(Locale.US, "%.2f", it)}") }
    volumeMl?.let { metrics.add("Vol=${String.format(Locale.US, "%.1f", it)} mL") }
    if (isHeating) metrics.add("BunsenFlame=ON")
    if (isStirring) metrics.add("MagneticStirrer=ON")
    if (isBoiling) metrics.add("Boiling=TRUE")
    if (hasPrecipitate) metrics.add("PrecipitateFormed=TRUE")
    if (isEffervescing) metrics.add("GasEffervescence=TRUE")
    if (metrics.isNotEmpty()) {
      lines.add("[LIVE TELEMETRY: ${metrics.joinToString(", ")}]")
    }

    if (activeReactionName != null) {
      lines.add("[ACTIVE REACTION: $activeReactionName]")
      balancedEquation?.let { lines.add("[BALANCED EQUATION: $it]") }
      netIonicEquation?.let { lines.add("[NET IONIC EQUATION: $it]") }
      enthalpyDeltaH?.let {
        val thermic = if (it < 0) "Exothermic" else if (it > 0) "Endothermic" else "Thermoneutral"
        lines.add("[ENTHALPY ΔH: ${String.format(Locale.US, "%.1f", it)} kJ/mol ($thermic)]")
      }
    }

    if (totalStepsCount > 0) {
      lines.add("[PROCEDURE PROGRESS: $completedStepsCount/$totalStepsCount steps completed]")
    }
    currentStepText?.let { lines.add("[NEXT PROCEDURE STEP: $it]") }

    if (extraTelemetry.isNotEmpty()) {
      val extraStr = extraTelemetry.entries.joinToString(", ") { "${it.key}=${it.value}" }
      lines.add("[SIMULATION PARAMETERS: $extraStr]")
    }

    if (recentObservations.isNotEmpty()) {
      lines.add("[RECENT LAB OBSERVATIONS: ${recentObservations.takeLast(3).joinToString(" | ")}]")
    }

    return lines.joinToString("\n")
  }
}

fun buildContextualQuickPrompts(
  ctx: LabSimulationContext,
  focusMode: AssistantFocusMode = AssistantFocusMode.GENERAL
): List<String> {
  if (focusMode == AssistantFocusMode.HYPOTHESIS) {
    return listOf(
      "Help me write a testable hypothesis for ${ctx.experimentTitle}",
      "What are the independent, dependent, and control variables here?",
      "If I double the reagent concentration, how should my results change?",
      "Check my experimental design for possible sources of bias or error",
      "What quantitative prediction should I expect at the endpoint?"
    )
  }
  if (focusMode == AssistantFocusMode.SAFETY) {
    return listOf(
      "What PPE and safety checklist are required for ${ctx.experimentTitle}?",
      "What are the GHS hazards and incompatible chemicals to avoid?",
      "What is the emergency spill or skin-contact protocol here?",
      "How do I safely neutralize and dispose of these lab reagents?",
      "What glassware or thermal safety mistakes should I watch out for?"
    )
  }

  val prompts = mutableListOf<String>()

  if (ctx.activeReactionName != null) {
    prompts.add("Explain the science behind ${ctx.activeReactionName}")
    ctx.enthalpyDeltaH?.let { dh ->
      val signLabel = if (dh < 0) "exothermic" else "endothermic"
      prompts.add("Why is this reaction $signLabel (ΔH = ${String.format(Locale.US, "%.1f", dh)} kJ/mol)?")
    }
  }

  if (ctx.hasPrecipitate) {
    prompts.add("Why did a precipitate form (Ksp & ionic product)?")
  }
  if (ctx.isEffervescing) {
    prompts.add("Which gas is effervescing and what drives it?")
  }
  if (ctx.isBoiling) {
    prompts.add("Explain boiling point & vapor pressure here")
  }

  ctx.ph?.let { ph ->
    when {
      ph < 5.0 -> prompts.add("Why is the vessel strongly acidic (pH ${String.format(Locale.US, "%.2f", ph)})?")
      ph > 9.0 -> prompts.add("Why is the vessel strongly alkaline (pH ${String.format(Locale.US, "%.2f", ph)})?")
      ctx.reagentsInVessel.isNotEmpty() -> prompts.add("What determines the current pH ${String.format(Locale.US, "%.2f", ph)}?")
    }
  }

  if (ctx.currentStepText != null && ctx.completedStepsCount < ctx.totalStepsCount) {
    prompts.add("Give me a hint for the next procedure step")
  }

  val defaults = listOf(
    "Help me test a hypothesis for this experiment",
    "What PPE & safety protocols apply right now?",
    "Explain the core scientific principle of this lab",
    "What experimental errors could skew my results?"
  )
  defaults.forEach { fallback ->
    if (prompts.size < 5 && !prompts.contains(fallback)) {
      prompts.add(fallback)
    }
  }

  return prompts.distinct().take(6)
}

data class TutorChatMessage(
  val id: String = UUID.randomUUID().toString(),
  val isUser: Boolean,
  val text: String,
  val timestamp: Long = System.currentTimeMillis(),
  val isStreaming: Boolean = false,
  val suggestedQuestions: List<String> = emptyList()
)

data class TutorChatUiState(
  val messages: List<TutorChatMessage> = emptyList(),
  val isLoading: Boolean = false,
  val isStreaming: Boolean = false,
  val errorMessage: String? = null,
  val isSocraticMode: Boolean = true,
  val focusMode: AssistantFocusMode = AssistantFocusMode.GENERAL,
  val selectedExperimentTitle: String = "Acid-Base Titration (HCl + NaOH)",
  val currentObservation: String = "Initial state, measuring pH response curve",
  val simulationContext: LabSimulationContext = LabSimulationContext(),
  val quickPrompts: List<String> = buildContextualQuickPrompts(LabSimulationContext(), AssistantFocusMode.GENERAL)
)

class TutorChatViewModel(
  private val customStreamProvider: ((String) -> Flow<String>)?
) : ViewModel() {

  constructor() : this(null)

  private val labAssistantSystemInstruction = """
    You are Dr. Scientia, an AI-powered Virtual Lab Assistant assisting students in real time inside LabZone.

    Core Capabilities:
    1. EXPERIMENT HYPOTHESES: Help students formulate clear, falsifiable hypotheses (If [IV]..., then [DV]..., because [scientific mechanism]). Identify independent, dependent, and control variables, evaluate whether their hypothesis aligns with chemical/physical laws, and point out confounding variables.
    2. LABORATORY SAFETY PROTOCOLS: Provide accurate, practical safety guidance tailored to the active experiment and reagents: required PPE (splash goggles, nitrile gloves, lab coat, fume hood), GHS hazard classes, acid-to-water dilution rules, incompatible chemical warnings, immediate spill/eye-wash/skin-exposure first aid, and safe waste neutralization/disposal. Never encourage unsafe or improvised dangerous procedures.
    3. SOCRATIC vs DIRECT GUIDANCE:
       - In Socratic mode, ask 1-2 targeted guiding questions grounded in the student's live bench telemetry (pH, temperature, bonds, reagents, equations) before revealing the full conclusion.
       - In Direct mode, deliver crisp mechanistic explanations, balanced/net-ionic equations, and actionable next steps.
    4. LIVE SIMULATION GROUNDING: Always reference the active experiment, reagents, pH, temperature, or molecular bonding telemetry in the context block.
    5. FORMATTING: Keep replies structured with short bullet points and clear headings so students can scan them effortlessly while running an experiment.
  """.trimIndent()

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      systemInstruction = content { text(labAssistantSystemInstruction) },
      generationConfig = generationConfig {
        temperature = 0.65f
        topK = 40
        topP = 0.95f
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      }
    )

  // Lazy initialization prevents startup crashes before App Check attestation
  private val primaryModel by lazy {
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  // Explicit multi-turn history so failover preserves full conversation context
  private val chatHistory = mutableListOf<Content>()

  private val _uiState = MutableStateFlow(
    TutorChatUiState(
      messages = listOf(
        TutorChatMessage(
          isUser = false,
          text = "Hello! I'm Dr. Scientia, your real-time AI Virtual Lab Assistant. Ask me to review your experiment hypothesis, identify variables, or verify PPE and chemical safety protocols for your current bench setup.",
          suggestedQuestions = listOf(
            "Help me formulate a testable hypothesis for this lab",
            "What PPE & safety protocols are required right now?",
            "Explain the scientific principle behind my current setup"
          )
        )
      )
    )
  )
  val uiState: StateFlow<TutorChatUiState> = _uiState.asStateFlow()

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val msg = e.message.orEmpty().lowercase()
      if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in msg }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    block: suspend (GenerativeModel) -> T
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary lab assistant model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) throw e
      Log.w(TAG, "Primary lab assistant hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  fun setFocusMode(mode: AssistantFocusMode) {
    _uiState.update { current ->
      current.copy(
        focusMode = mode,
        quickPrompts = buildContextualQuickPrompts(current.simulationContext, mode)
      )
    }
  }

  fun setExperimentContext(title: String, observation: String? = null) {
    _uiState.update { current ->
      val updatedCtx = current.simulationContext.copy(
        experimentTitle = title,
        recentObservations = if (!observation.isNullOrBlank()) {
          listOf(observation)
        } else {
          current.simulationContext.recentObservations
        }
      )
      current.copy(
        selectedExperimentTitle = title,
        currentObservation = observation ?: current.currentObservation,
        simulationContext = updatedCtx,
        quickPrompts = buildContextualQuickPrompts(updatedCtx, current.focusMode)
      )
    }
  }

  fun updateSimulationContext(context: LabSimulationContext) {
    _uiState.update { current ->
      current.copy(
        selectedExperimentTitle = context.experimentTitle,
        currentObservation = context.toObservationSummary(),
        simulationContext = context,
        quickPrompts = buildContextualQuickPrompts(context, current.focusMode)
      )
    }
  }

  fun toggleSocraticMode(enabled: Boolean) {
    _uiState.update { it.copy(isSocraticMode = enabled) }
  }

  fun clearError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  fun resetSession() {
    chatHistory.clear()
    val currentCtx = _uiState.value.simulationContext
    val currentFocus = _uiState.value.focusMode
    _uiState.update { state ->
      state.copy(
        errorMessage = null,
        isLoading = false,
        isStreaming = false,
        messages = listOf(
          TutorChatMessage(
            isUser = false,
            text = "Ready for a fresh lab session on **${currentCtx.experimentTitle}**. Ask me to critique a hypothesis, check variables, or walk through PPE and safety protocols.",
            suggestedQuestions = buildContextualQuickPrompts(currentCtx, currentFocus).take(3)
          )
        )
      )
    }
  }

  fun explainCurrentPrinciples() {
    val ctx = _uiState.value.simulationContext
    val prompt = if (ctx.activeReactionName != null) {
      "Explain the underlying scientific principles, stoichiometry, and energetics of ${ctx.activeReactionName} based on my current lab bench state."
    } else {
      "Explain the key scientific principles behind ${ctx.experimentTitle} and what I should expect to observe."
    }
    sendMessage(prompt)
  }

  fun evaluateHypothesis(hypothesis: String) {
    val clean = hypothesis.trim()
    if (clean.isEmpty()) return
    setFocusMode(AssistantFocusMode.HYPOTHESIS)
    sendMessage("Please evaluate my experiment hypothesis, identify the variables, and check if it is scientifically testable: \"$clean\"")
  }

  fun requestSafetyBrief() {
    setFocusMode(AssistantFocusMode.SAFETY)
    val exp = _uiState.value.selectedExperimentTitle
    sendMessage("Give me the real-time lab safety protocol for $exp: required PPE, key chemical/apparatus hazards, emergency spill or exposure response, and waste disposal.")
  }

  fun buildPromptWithContext(userInput: String, state: TutorChatUiState = _uiState.value): String {
    val modeDirective = if (state.isSocraticMode) {
      "[GUIDANCE STYLE: SOCRATIC - Ask concise guiding questions grounded in live telemetry before giving away the full answer, EXCEPT for urgent safety protocols which must always be stated clearly and directly.]"
    } else {
      "[GUIDANCE STYLE: DIRECT - Provide a clear mechanistic explanation, equations, and actionable steps grounded in live telemetry.]"
    }
    val focusDirective = when (state.focusMode) {
      AssistantFocusMode.HYPOTHESIS ->
        "[ACTIVE FOCUS: HYPOTHESIS COACH - Structure feedback around Testability, Independent/Dependent/Control Variables, Scientific Mechanism, and Predicted Outcome.]"
      AssistantFocusMode.SAFETY ->
        "[ACTIVE FOCUS: SAFETY PROTOCOLS - Prioritize mandatory PPE, GHS hazard warnings, safe handling rules, emergency spill/exposure response, and proper disposal.]"
      AssistantFocusMode.GENERAL ->
        "[ACTIVE FOCUS: REAL-TIME VIRTUAL LAB ASSISTANT - Address experiment hypotheses, mechanisms, live telemetry, and safety protocols as needed.]"
    }
    return """
      $modeDirective
      $focusDirective
      ${state.simulationContext.toTelemetryPromptBlock()}
      [SUMMARY OBSERVATION: ${state.currentObservation}]

      Student asks: $userInput
    """.trimIndent()
  }

  fun sendMessage(userInput: String) {
    val trimmed = userInput.trim()
    if (trimmed.isEmpty() || _uiState.value.isLoading || _uiState.value.isStreaming) return

    val userMessage = TutorChatMessage(isUser = true, text = trimmed)
    val assistantMessageId = UUID.randomUUID().toString()

    _uiState.update { state ->
      state.copy(
        messages = state.messages + userMessage,
        isLoading = true,
        errorMessage = null
      )
    }

    viewModelScope.launch {
      val currentState = _uiState.value
      val contextPrompt = buildPromptWithContext(trimmed, currentState)

      try {
        val finalText = if (customStreamProvider != null) {
          val accumulated = StringBuilder()
          withTimeout(60_000L) {
            customStreamProvider.invoke(contextPrompt).collect { delta ->
              if (delta.isNotEmpty()) {
                accumulated.append(delta)
                updateStreamingAssistantMessage(assistantMessageId, accumulated.toString())
              }
            }
          }
          accumulated.toString().trim()
        } else {
          val historySnapshot = chatHistory.toList()
          runWithFallback { model ->
            val accumulated = StringBuilder()
            val chat = model.startChat(history = historySnapshot)
            chat.sendMessageStream(contextPrompt).collect { chunk ->
              val delta = chunk.text
              if (!delta.isNullOrEmpty()) {
                accumulated.append(delta)
                updateStreamingAssistantMessage(assistantMessageId, accumulated.toString())
              }
            }
            accumulated.toString().trim()
          }
        }

        if (finalText.isNotEmpty()) {
          chatHistory.add(content("user") { text(contextPrompt) })
          chatHistory.add(content("model") { text(finalText) })
          if (chatHistory.size > 20) {
            chatHistory.subList(0, chatHistory.size - 20).clear()
          }
          val followUps = extractFollowUps(currentState.focusMode, currentState.isSocraticMode, currentState.simulationContext)
          _uiState.update { state ->
            val updatedMessages = state.messages.map { msg ->
              if (msg.id == assistantMessageId) {
                msg.copy(isStreaming = false, text = finalText, suggestedQuestions = followUps)
              } else msg
            }
            state.copy(messages = updatedMessages, isStreaming = false, isLoading = false)
          }
        } else {
          _uiState.update {
            it.copy(
              isStreaming = false,
              isLoading = false,
              errorMessage = "The Lab Assistant returned an empty response. Please try asking again."
            )
          }
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Virtual Lab Assistant timed out after failover attempt", e)
        _uiState.update {
          it.copy(
            isStreaming = false,
            isLoading = false,
            errorMessage = "The AI Lab Assistant request timed out. Please check your connection and try again."
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Firebase AI Lab Assistant generation failed", e)
        _uiState.update {
          it.copy(
            isStreaming = false,
            isLoading = false,
            errorMessage = e.localizedMessage ?: "Failed to connect to the AI Lab Assistant."
          )
        }
      }
    }
  }

  private fun updateStreamingAssistantMessage(assistantMessageId: String, currentText: String) {
    _uiState.update { state ->
      val existingIdx = state.messages.indexOfFirst { it.id == assistantMessageId }
      val updatedAssistant = TutorChatMessage(
        id = assistantMessageId,
        isUser = false,
        text = currentText,
        isStreaming = true
      )
      val newMessages = if (existingIdx >= 0) {
        state.messages.toMutableList().apply { this[existingIdx] = updatedAssistant }
      } else {
        state.messages + updatedAssistant
      }
      state.copy(messages = newMessages, isLoading = false, isStreaming = true)
    }
  }

  private fun extractFollowUps(
    focusMode: AssistantFocusMode,
    isSocratic: Boolean,
    ctx: LabSimulationContext
  ): List<String> {
    return when (focusMode) {
      AssistantFocusMode.HYPOTHESIS -> listOf(
        "What control experiment validates this hypothesis?",
        "How would experimental error distort this prediction?",
        "Check safety protocols before running this test"
      )
      AssistantFocusMode.SAFETY -> listOf(
        "What should I do immediately if a reagent splashes on skin?",
        "Which waste container or neutralization step is required?",
        "Now help me verify my experiment hypothesis"
      )
      AssistantFocusMode.GENERAL -> if (isSocratic) {
        listOfNotNull(
          "Review my hypothesis and variables",
          if (ctx.activeReactionName != null) "What safety hazards apply to ${ctx.activeReactionName}?" else "What safety precautions matter most here?",
          "Explain the underlying scientific law directly"
        )
      } else {
        listOf(
          "Help me refine a testable hypothesis",
          "Give me the PPE & disposal checklist",
          "Quiz me with a Socratic check question"
        )
      }
    }
  }

  fun retryLastMessage() {
    val lastUserMessage = _uiState.value.messages.lastOrNull { it.isUser }
    if (lastUserMessage != null) {
      sendMessage(lastUserMessage.text)
    }
  }
}
