package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.BondingAnalysis
import com.example.engine.MolecularBondingEngine
import com.example.engine.TitrationEndpointTrial
import com.example.engine.TitrationIndicatorId
import com.example.engine.TitrationPoint
import com.example.engine.TitrationSimulationEngine
import com.example.engine.TitrationSnapshot
import com.example.engine.TitrationSystemId
import com.example.engine.WorkbenchAtom
import com.example.engine.WorkbenchBond
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class WorkbenchMode(val label: String) {
  MOLECULAR_BONDING("Molecular Bonding"),
  TITRATION_LAB("Titration Bench")
}

enum class BondingToolMode(val label: String) {
  BOND("Bond / Move"),
  DELETE("Erase")
}

data class ChemistryWorkbenchUiState(
  val activeMode: WorkbenchMode = WorkbenchMode.MOLECULAR_BONDING,

  // --- Molecular Bonding State ---
  val atoms: List<WorkbenchAtom> = MolecularBondingEngine.presets.first().atoms,
  val bonds: List<WorkbenchBond> = MolecularBondingEngine.presets.first().bonds,
  val nextAtomId: Int = 10,
  val nextBondId: Int = 10,
  val selectedAtomId: Int? = null,
  val activePresetId: String? = MolecularBondingEngine.presets.first().id,
  val toolMode: BondingToolMode = BondingToolMode.BOND,
  val showLonePairs: Boolean = true,
  val showDipoles: Boolean = true,
  val bondingFeedback: String? = null,
  val bondingAnalysis: BondingAnalysis = MolecularBondingEngine.analyze(
    MolecularBondingEngine.presets.first().atoms,
    MolecularBondingEngine.presets.first().bonds
  ),

  // --- Titration Lab State ---
  val titrationSystem: TitrationSystemId = TitrationSystemId.CH3COOH_NAOH,
  val titrationIndicator: TitrationIndicatorId = TitrationIndicatorId.PHENOLPHTHALEIN,
  val analyteVolumeMl: Double = 25.0,
  val analyteMolarity: Double = 0.10,
  val titrantMolarity: Double = 0.10,
  val volumeAddedMl: Double = 0.0,
  val isStopcockOpen: Boolean = false,
  val showTheoreticalGuide: Boolean = true,
  val recordedCurve: List<TitrationPoint> = listOf(
    TitrationPoint(
      volumeAddedMl = 0.0,
      ph = TitrationSimulationEngine.computePh(
        TitrationSystemId.CH3COOH_NAOH,
        25.0,
        0.10,
        0.10,
        0.0
      )
    )
  ),
  val theoreticalCurve: List<TitrationPoint> = TitrationSimulationEngine.generateTheoreticalCurve(
    TitrationSystemId.CH3COOH_NAOH,
    25.0,
    0.10,
    0.10
  ),
  val titrationSnapshot: TitrationSnapshot = TitrationSimulationEngine.evaluateSnapshot(
    TitrationSystemId.CH3COOH_NAOH,
    TitrationIndicatorId.PHENOLPHTHALEIN,
    25.0,
    0.10,
    0.10,
    0.0
  ),
  val endpointTrials: List<TitrationEndpointTrial> = emptyList(),
  val titrationFeedback: String? = null
)

class ChemistryWorkbenchViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(ChemistryWorkbenchUiState())
  val uiState: StateFlow<ChemistryWorkbenchUiState> = _uiState.asStateFlow()

  private var dripJob: Job? = null

  fun setMode(mode: WorkbenchMode) {
    if (mode != WorkbenchMode.TITRATION_LAB) {
      stopStopcockFlow()
    }
    _uiState.update { it.copy(activeMode = mode) }
  }

  // ===========================================================================
  // MOLECULAR BONDING ACTIONS
  // ===========================================================================

  fun setBondingTool(mode: BondingToolMode) {
    _uiState.update { it.copy(toolMode = mode, selectedAtomId = null, bondingFeedback = null) }
  }

  fun toggleLonePairs() {
    _uiState.update { it.copy(showLonePairs = !it.showLonePairs) }
  }

  fun toggleDipoles() {
    _uiState.update { it.copy(showDipoles = !it.showDipoles) }
  }

  fun loadMoleculePreset(presetId: String) {
    val preset = MolecularBondingEngine.presets.find { it.id == presetId } ?: return
    val maxAtomId = (preset.atoms.maxOfOrNull { it.id } ?: 0) + 1
    val maxBondId = (preset.bonds.maxOfOrNull { it.id } ?: 0) + 1
    _uiState.update {
      it.copy(
        atoms = preset.atoms,
        bonds = preset.bonds,
        nextAtomId = maxAtomId,
        nextBondId = maxBondId,
        selectedAtomId = null,
        activePresetId = preset.id,
        toolMode = BondingToolMode.BOND,
        bondingFeedback = "Loaded ${preset.title} (${preset.formula}). Tap atoms to inspect or modify bonds.",
        bondingAnalysis = MolecularBondingEngine.analyze(preset.atoms, preset.bonds)
      )
    }
  }

  fun clearBondingCanvas() {
    _uiState.update {
      it.copy(
        atoms = emptyList(),
        bonds = emptyList(),
        selectedAtomId = null,
        activePresetId = null,
        bondingFeedback = "Workbench cleared. Tap elements below to place atoms.",
        bondingAnalysis = MolecularBondingEngine.analyze(emptyList(), emptyList())
      )
    }
  }

  fun addAtom(symbol: String) {
    _uiState.update { state ->
      if (state.atoms.size >= 14) {
        return@update state.copy(bondingFeedback = "Canvas limit reached (14 atoms). Remove an atom or clear to add more.")
      }
      val id = state.nextAtomId
      val idx = state.atoms.size
      // Place in a neat non-overlapping spiral around the canvas center
      val angle = idx * 1.18
      val radius = (0.14f + (idx / 5) * 0.10f).coerceAtMost(0.32f)
      val x = (0.50f + kotlin.math.cos(angle).toFloat() * radius).coerceIn(0.14f, 0.86f)
      val y = (0.50f + kotlin.math.sin(angle).toFloat() * radius).coerceIn(0.16f, 0.84f)
      val updatedAtoms = state.atoms + WorkbenchAtom(id = id, symbol = symbol, xNorm = x, yNorm = y)
      state.copy(
        atoms = updatedAtoms,
        nextAtomId = id + 1,
        activePresetId = null,
        selectedAtomId = id,
        toolMode = BondingToolMode.BOND,
        bondingFeedback = "Added ${MolecularBondingEngine.specFor(symbol).name} ($symbol). Tap another atom to bond.",
        bondingAnalysis = MolecularBondingEngine.analyze(updatedAtoms, state.bonds)
      )
    }
  }

  fun moveAtom(atomId: Int, newXNorm: Float, newYNorm: Float) {
    _uiState.update { state ->
      val updated = state.atoms.map { atom ->
        if (atom.id == atomId) {
          atom.copy(
            xNorm = newXNorm.coerceIn(0.09f, 0.91f),
            yNorm = newYNorm.coerceIn(0.11f, 0.89f)
          )
        } else {
          atom
        }
      }
      state.copy(atoms = updated)
    }
  }

  fun tapAtom(atomId: Int) {
    _uiState.update { state ->
      val tapped = state.atoms.find { it.id == atomId } ?: return@update state
      if (state.toolMode == BondingToolMode.DELETE) {
        val remainingAtoms = state.atoms.filterNot { it.id == atomId }
        val remainingBonds = state.bonds.filterNot { it.atomAId == atomId || it.atomBId == atomId }
        return@update state.copy(
          atoms = remainingAtoms,
          bonds = remainingBonds,
          selectedAtomId = null,
          activePresetId = null,
          bondingFeedback = "Removed ${tapped.symbol} atom.",
          bondingAnalysis = MolecularBondingEngine.analyze(remainingAtoms, remainingBonds)
        )
      }

      val selectedId = state.selectedAtomId
      if (selectedId == null) {
        return@update state.copy(
          selectedAtomId = atomId,
          bondingFeedback = "Selected ${tapped.symbol}. Tap another atom to form or upgrade a bond."
        )
      }
      if (selectedId == atomId) {
        return@update state.copy(selectedAtomId = null, bondingFeedback = null)
      }

      val firstAtom = state.atoms.find { it.id == selectedId } ?: return@update state.copy(selectedAtomId = atomId)
      val existingBond = state.bonds.find {
        (it.atomAId == firstAtom.id && it.atomBId == tapped.id) ||
          (it.atomAId == tapped.id && it.atomBId == firstAtom.id)
      }

      if (existingBond != null) {
        if (MolecularBondingEngine.canIncreaseBond(firstAtom, tapped, state.bonds)) {
          val upgraded = state.bonds.map { b ->
            if (b.id == existingBond.id) b.copy(order = b.order + 1) else b
          }
          val orderName = when (existingBond.order + 1) {
            2 -> "Double"
            3 -> "Triple"
            else -> "Single"
          }
          state.copy(
            bonds = upgraded,
            selectedAtomId = null,
            activePresetId = null,
            bondingFeedback = "Upgraded ${firstAtom.symbol}–${tapped.symbol} to a $orderName bond.",
            bondingAnalysis = MolecularBondingEngine.analyze(state.atoms, upgraded)
          )
        } else {
          val removed = state.bonds.filterNot { it.id == existingBond.id }
          state.copy(
            bonds = removed,
            selectedAtomId = null,
            activePresetId = null,
            bondingFeedback = "Removed bond between ${firstAtom.symbol} and ${tapped.symbol}.",
            bondingAnalysis = MolecularBondingEngine.analyze(state.atoms, removed)
          )
        }
      } else {
        if (MolecularBondingEngine.canIncreaseBond(firstAtom, tapped, state.bonds)) {
          val newBond = WorkbenchBond(
            id = state.nextBondId,
            atomAId = firstAtom.id,
            atomBId = tapped.id,
            order = 1
          )
          val updatedBonds = state.bonds + newBond
          val (cat, deltaEn) = MolecularBondingEngine.classifyBond(firstAtom.symbol, tapped.symbol)
          state.copy(
            bonds = updatedBonds,
            nextBondId = state.nextBondId + 1,
            selectedAtomId = null,
            activePresetId = null,
            bondingFeedback = "Formed ${cat.label} bond (${firstAtom.symbol}–${tapped.symbol}, ΔEN = ${String.format("%.2f", deltaEn)}).",
            bondingAnalysis = MolecularBondingEngine.analyze(state.atoms, updatedBonds)
          )
        } else {
          val specA = MolecularBondingEngine.specFor(firstAtom.symbol)
          val specB = MolecularBondingEngine.specFor(tapped.symbol)
          state.copy(
            selectedAtomId = null,
            bondingFeedback = "Valence shell full: ${specA.symbol} (max ${specA.maxBonds}) or ${specB.symbol} (max ${specB.maxBonds}) cannot accept another bond."
          )
        }
      }
    }
  }

  // ===========================================================================
  // TITRATION LAB ACTIONS
  // ===========================================================================

  fun selectTitrationSystem(system: TitrationSystemId) {
    stopStopcockFlow()
    _uiState.update { state ->
      val indicator = system.recommendedIndicator
      rebuildTitrationState(
        state = state.copy(
          titrationSystem = system,
          titrationIndicator = indicator,
          volumeAddedMl = 0.0,
          titrationFeedback = "Prepared ${system.analyteLabel} with ${indicator.title} indicator."
        ),
        resetCurve = true
      )
    }
  }

  fun selectTitrationIndicator(indicator: TitrationIndicatorId) {
    _uiState.update { state ->
      val snapshot = TitrationSimulationEngine.evaluateSnapshot(
        system = state.titrationSystem,
        indicator = indicator,
        analyteVolumeMl = state.analyteVolumeMl,
        analyteMolarity = state.analyteMolarity,
        titrantMolarity = state.titrantMolarity,
        volumeAddedMl = state.volumeAddedMl
      )
      state.copy(
        titrationIndicator = indicator,
        titrationSnapshot = snapshot,
        titrationFeedback = snapshot.indicatorAdvice
      )
    }
  }

  fun updateConcentrations(analyteM: Double? = null, titrantM: Double? = null) {
    stopStopcockFlow()
    _uiState.update { state ->
      val nextAnalyteM = (analyteM ?: state.analyteMolarity).coerceIn(0.05, 0.25)
      val nextTitrantM = (titrantM ?: state.titrantMolarity).coerceIn(0.05, 0.25)
      val roundedA = (nextAnalyteM * 100.0).roundToInt() / 100.0
      val roundedT = (nextTitrantM * 100.0).roundToInt() / 100.0
      rebuildTitrationState(
        state = state.copy(
          analyteMolarity = roundedA,
          titrantMolarity = roundedT,
          volumeAddedMl = 0.0,
          titrationFeedback = "Flask refreshed: ${String.format("%.2f", roundedA)} M analyte vs ${String.format("%.2f", roundedT)} M titrant."
        ),
        resetCurve = true
      )
    }
  }

  fun toggleTheoreticalGuide() {
    _uiState.update { it.copy(showTheoreticalGuide = !it.showTheoreticalGuide) }
  }

  fun addTitrantVolume(deltaMl: Double) {
    _uiState.update { state ->
      val nextVol = ((state.volumeAddedMl + deltaMl).coerceIn(0.0, 50.0) * 100.0).roundToInt() / 100.0
      val snapshot = TitrationSimulationEngine.evaluateSnapshot(
        system = state.titrationSystem,
        indicator = state.titrationIndicator,
        analyteVolumeMl = state.analyteVolumeMl,
        analyteMolarity = state.analyteMolarity,
        titrantMolarity = state.titrantMolarity,
        volumeAddedMl = nextVol
      )
      val newPoint = TitrationPoint(nextVol, snapshot.ph)
      val updatedCurve = if (state.recordedCurve.lastOrNull()?.volumeAddedMl == nextVol) {
        state.recordedCurve
      } else {
        (state.recordedCurve + newPoint).sortedBy { it.volumeAddedMl }
      }
      val shouldAutoStop = nextVol >= 50.0
      if (shouldAutoStop) {
        dripJob?.cancel()
        dripJob = null
      }
      state.copy(
        volumeAddedMl = nextVol,
        isStopcockOpen = if (shouldAutoStop) false else state.isStopcockOpen,
        recordedCurve = updatedCurve,
        titrationSnapshot = snapshot
      )
    }
  }

  fun toggleStopcockFlow() {
    if (_uiState.value.isStopcockOpen) {
      stopStopcockFlow()
    } else {
      if (_uiState.value.volumeAddedMl >= 50.0) return
      _uiState.update { it.copy(isStopcockOpen = true) }
      dripJob?.cancel()
      dripJob = viewModelScope.launch {
        while (true) {
          delay(120L)
          val current = _uiState.value
          if (!current.isStopcockOpen || current.volumeAddedMl >= 50.0) {
            stopStopcockFlow()
            break
          }
          // Slow down near equivalence point for realistic analytical control
          val distToEq = abs(current.volumeAddedMl - current.titrationSnapshot.equivalenceVolumeMl)
          val step = if (distToEq < 1.5) 0.10 else 0.35
          addTitrantVolume(step)
        }
      }
    }
  }

  fun stopStopcockFlow() {
    dripJob?.cancel()
    dripJob = null
    _uiState.update { it.copy(isStopcockOpen = false) }
  }

  fun recordEndpointTrial() {
    stopStopcockFlow()
    _uiState.update { state ->
      val snap = state.titrationSnapshot
      val err = ((state.volumeAddedMl - snap.equivalenceVolumeMl) * 100.0).roundToInt() / 100.0
      val grade = TitrationSimulationEngine.gradeEndpoint(state.volumeAddedMl, snap.equivalenceVolumeMl)
      val trial = TitrationEndpointTrial(
        trialNumber = state.endpointTrials.size + 1,
        systemTitle = state.titrationSystem.title,
        recordedVolumeMl = state.volumeAddedMl,
        theoreticalEqVolumeMl = (snap.equivalenceVolumeMl * 100.0).roundToInt() / 100.0,
        errorMl = err,
        recordedPh = (snap.ph * 100.0).roundToInt() / 100.0,
        grade = grade
      )
      state.copy(
        endpointTrials = listOf(trial) + state.endpointTrials.take(5),
        titrationFeedback = "Trial #${trial.trialNumber} logged at ${String.format("%.2f", trial.recordedVolumeMl)} mL — $grade"
      )
    }
  }

  fun resetTitrationFlask() {
    stopStopcockFlow()
    _uiState.update { state ->
      rebuildTitrationState(
        state = state.copy(
          volumeAddedMl = 0.0,
          titrationFeedback = "Burette refilled to 0.00 mL and flask rinsed."
        ),
        resetCurve = true
      )
    }
  }

  private fun rebuildTitrationState(
    state: ChemistryWorkbenchUiState,
    resetCurve: Boolean
  ): ChemistryWorkbenchUiState {
    val snapshot = TitrationSimulationEngine.evaluateSnapshot(
      system = state.titrationSystem,
      indicator = state.titrationIndicator,
      analyteVolumeMl = state.analyteVolumeMl,
      analyteMolarity = state.analyteMolarity,
      titrantMolarity = state.titrantMolarity,
      volumeAddedMl = state.volumeAddedMl
    )
    val theoretical = TitrationSimulationEngine.generateTheoreticalCurve(
      system = state.titrationSystem,
      analyteVolumeMl = state.analyteVolumeMl,
      analyteMolarity = state.analyteMolarity,
      titrantMolarity = state.titrantMolarity
    )
    val recorded = if (resetCurve) {
      listOf(TitrationPoint(state.volumeAddedMl, snapshot.ph))
    } else {
      state.recordedCurve
    }
    return state.copy(
      titrationSnapshot = snapshot,
      theoreticalCurve = theoretical,
      recordedCurve = recorded
    )
  }

  override fun onCleared() {
    super.onCleared()
    dripJob?.cancel()
  }
}
