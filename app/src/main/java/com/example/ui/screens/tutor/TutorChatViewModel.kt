package com.example.ui.screens.tutor

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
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

fun buildContextualQuickPrompts(ctx: LabSimulationContext): List<String> {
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

  if (ctx.extraTelemetry.isNotEmpty()) {
    prompts.add("How do my active simulation parameters affect rate & yield?")
  }

  val defaults = listOf(
    "Explain the core scientific principle of this lab",
    "What safety precautions matter most here?",
    "How does temperature affect reaction rate (Arrhenius)?",
    "Explain Le Chatelier's equilibrium shift"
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
  val selectedExperimentTitle: String = "Acid-Base Titration (HCl + NaOH)",
  val currentObservation: String = "Initial state, measuring pH response curve",
  val simulationContext: LabSimulationContext = LabSimulationContext(),
  val quickPrompts: List<String> = listOf(
    "Why does pH spike at equivalence point?",
    "What is the role of phenolphthalein?",
    "Explain Le Chatelier's equilibrium shift",
    "How does temperature affect reaction rate?",
    "What causes a precipitate to form (Ksp)?"
  )
)

class TutorChatViewModel(
  private val customStreamProvider: ((String) -> Flow<String>)?
) : ViewModel() {

  constructor() : this(null)

  private val socraticSystemInstruction = """
    You are Dr. Scientia, an expert In-Lab Socratic Tutor and Science Professor assisting students in real time inside a virtual science laboratory.
    
    Pedagogical Guidelines:
    1. SOCRATIC GUIDANCE: When Socratic mode is active, guide the student to deduce the physical or chemical principle from their live bench telemetry (pH, temperature, reagents, equations, observations) using thoughtful questions before revealing conclusions.
    2. DIRECT GUIDANCE: When Direct mode is active, deliver clear mechanistic explanations, underlying scientific principles (thermodynamics, kinetics, equilibria, stoichiometry), relevant balanced/net-ionic equations, and next-step advice tied directly to their live telemetry.
    3. LIVE SIMULATION GROUNDING: Always reference the student's actual active experiment, reagents in the vessel, live pH, temperature, and observed phenomena provided in the telemetry block.
    4. SAFETY & SCIENTIFIC RIGOR: Highlight laboratory safety hazards, instrument precision, and potential sources of experimental error when relevant.
    5. FORMATTING: Keep responses concise, structured with short paragraphs or bullet points, and easy to scan on a mobile screen while running a simulation.
  """.trimIndent()

  // Mandated: Lazy initialization to prevent startup crashes before App Check attestation
  private val generativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      systemInstruction = content { text(socraticSystemInstruction) },
      generationConfig = generationConfig {
        temperature = 0.7f
        topK = 40
        topP = 0.95f
      }
    )
  }

  // Multi-turn chat session with Firebase AI Logic (resettable per experiment session)
  private var activeChatSession: Chat? = null

  private fun getOrCreateChatSession(): Chat {
    val existing = activeChatSession
    if (existing != null) return existing
    return generativeModel.startChat().also { activeChatSession = it }
  }

  private val _uiState = MutableStateFlow(
    TutorChatUiState(
      messages = listOf(
        TutorChatMessage(
          isUser = false,
          text = "Greetings! I'm Dr. Scientia, your in-lab AI Tutor powered by Firebase AI & Gemini. I can see your live simulation telemetry and explain the scientific principles behind every reaction. What would you like to explore?",
          suggestedQuestions = listOf(
            "Explain the scientific principle behind my current setup",
            "Why does pH or temperature shift during reactions?",
            "Guide me on what to observe next"
          )
        )
      )
    )
  )
  val uiState: StateFlow<TutorChatUiState> = _uiState.asStateFlow()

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
        quickPrompts = buildContextualQuickPrompts(updatedCtx)
      )
    }
  }

  fun updateSimulationContext(context: LabSimulationContext) {
    _uiState.update { current ->
      current.copy(
        selectedExperimentTitle = context.experimentTitle,
        currentObservation = context.toObservationSummary(),
        simulationContext = context,
        quickPrompts = buildContextualQuickPrompts(context)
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
    activeChatSession = null
    val currentCtx = _uiState.value.simulationContext
    _uiState.update { state ->
      state.copy(
        errorMessage = null,
        isLoading = false,
        isStreaming = false,
        messages = listOf(
          TutorChatMessage(
            isUser = false,
            text = "Ready for a fresh inquiry on **${currentCtx.experimentTitle}**. Ask me about the reaction mechanism, thermodynamics, pH curve, or any live bench observation!",
            suggestedQuestions = buildContextualQuickPrompts(currentCtx).take(3)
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

  fun buildPromptWithContext(userInput: String, state: TutorChatUiState = _uiState.value): String {
    val modeDirective = if (state.isSocraticMode) {
      "[MODE: SOCRATIC GUIDANCE - Ask guiding questions grounded in live bench telemetry to help the student deduce the scientific principle]"
    } else {
      "[MODE: DIRECT MECHANISTIC EXPLANATION - Provide a clear scientific breakdown, laws/principles, and equations grounded in live bench telemetry]"
    }
    return """
      $modeDirective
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

    // Add user message and prepare streaming state
    _uiState.update { state ->
      state.copy(
        messages = state.messages + userMessage,
        isLoading = true,
        errorMessage = null
      )
    }

    viewModelScope.launch {
      val accumulated = StringBuilder()
      val currentState = _uiState.value
      val contextPrompt = buildPromptWithContext(trimmed, currentState)

      try {
        _uiState.update { it.copy(isLoading = false, isStreaming = true) }

        val chunkFlow: Flow<String> = customStreamProvider?.invoke(contextPrompt)
          ?: getOrCreateChatSession()
            .sendMessageStream(contextPrompt)
            .map { it.text.orEmpty() }

        // Mandated: 30-60 second timeout for model inference
        withTimeout(60_000L) {
          chunkFlow.collect { textChunk ->
            accumulated.append(textChunk)

            val currentStreamingText = accumulated.toString()
            _uiState.update { state ->
              val existingAssistantIdx = state.messages.indexOfFirst { it.id == assistantMessageId }
              val updatedAssistant = TutorChatMessage(
                id = assistantMessageId,
                isUser = false,
                text = currentStreamingText,
                isStreaming = true
              )
              val newMessages = if (existingAssistantIdx >= 0) {
                state.messages.toMutableList().apply {
                  this[existingAssistantIdx] = updatedAssistant
                }
              } else {
                state.messages + updatedAssistant
              }
              state.copy(messages = newMessages)
            }
          }
        }

        val finalText = accumulated.toString().trim()
        if (finalText.isNotEmpty()) {
          val followUps = extractFollowUps(currentState.isSocraticMode, currentState.simulationContext)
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
              errorMessage = "Model returned an empty response. Please try asking in a different way."
            )
          }
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Tutor response generation timed out after 60s", e)
        _uiState.update {
          it.copy(
            isStreaming = false,
            isLoading = false,
            errorMessage = "The AI Tutor request timed out after 60 seconds. Please check your connection and try again."
          )
        }
      } catch (e: CancellationException) {
        // Preserving cooperative coroutine cancellation as mandated
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Firebase AI Tutor generation failed", e)
        _uiState.update {
          it.copy(
            isStreaming = false,
            isLoading = false,
            errorMessage = e.localizedMessage ?: "Failed to connect to Firebase AI Tutor."
          )
        }
      }
    }
  }

  private fun extractFollowUps(isSocratic: Boolean, ctx: LabSimulationContext): List<String> {
    return if (isSocratic) {
      listOfNotNull(
        "Can you give me a smaller hint?",
        if (ctx.activeReactionName != null) "What is the limiting reagent or equilibrium shift here?" else "How do temperature and concentration affect this?",
        "Explain the underlying scientific law in Direct mode"
      )
    } else {
      listOf(
        "Break down the molecular mechanism step-by-step",
        "What are common experimental errors here?",
        "Quiz me with a Socratic check question"
      )
    }
  }

  fun retryLastMessage() {
    val lastUserMessage = _uiState.value.messages.lastOrNull { it.isUser }
    if (lastUserMessage != null) {
      sendMessage(lastUserMessage.text)
    }
  }
}
