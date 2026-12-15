package com.example.data

import com.example.data.experiments.ChemistryExperiments
import com.example.data.experiments.FoodExperiments
import com.example.data.experiments.ForensicExperiments
import com.example.data.experiments.MicrobiologyExperiments
import com.example.data.experiments.PetroleumExperiments
import com.example.data.experiments.PharmaExperiments
import com.example.data.experiments.PhysicsExperiments
import com.example.data.model.Experiment

object ExperimentsData {

  val all: List<Experiment> =
    PhysicsExperiments.list +
    ChemistryExperiments.list +
    MicrobiologyExperiments.list +
    PharmaExperiments.list +
    FoodExperiments.list +
    ForensicExperiments.list +
    PetroleumExperiments.list

  /**
   * The 49 foundational curriculum experiments across Chemistry, Microbiology,
   * Pharmaceutical Sciences, Food Technology, Forensic Science, and Petroleum Engineering.
   */
  val curriculum49: List<Experiment> =
    ChemistryExperiments.list +
    MicrobiologyExperiments.list +
    PharmaExperiments.list +
    FoodExperiments.list +
    ForensicExperiments.list +
    PetroleumExperiments.list

  fun getById(id: String): Experiment? = all.find { it.id.equals(id, ignoreCase = true) }

  fun getByDepartment(deptId: String): List<Experiment> =
    all.filter {
      it.departmentId.equals(deptId, ignoreCase = true) ||
        (deptId.equals("biology", ignoreCase = true) && it.departmentId.equals("microbiology", ignoreCase = true))
    }
}
