package com.example.data.experiments

import com.example.data.model.Experiment
import com.example.data.model.ExperimentStep
import com.example.data.model.VivaCard

object PhysicsExperiments {

  val list: List<Experiment> = listOf(
    // 1. Optics: Snell's Law & Refraction
    Experiment(
      id = "phys-01-snell-refraction",
      departmentId = "physics",
      title = "Verification of Snell's Law & Critical Angle",
      level = "High School / University Physics",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Measure angles of incidence and refraction at an air-glass boundary to determine the refractive index of optical glass and verify the critical angle for total internal reflection.",
      theoryMarkdown = "When a light ray transitions between media of distinct optical densities, its phase velocity changes, causing refraction governed by Snell's Law: n1 * sin(theta1) = n2 * sin(theta2). For light traversing from an optically denser medium (n1 > n2) into air (n2 = 1.000), increasing the incident angle eventually yields an angle of refraction of 90 degrees. This threshold is the critical angle theta_c = arcsin(n2 / n1). Exceeding theta_c results in total internal reflection (TIR) with zero transmission.",
      chemicalEquations = listOf(
        "n1 * sin(θ1) = n2 * sin(θ2)",
        "θ_c = arcsin(n2 / n1)",
        "v = c / n   [Phase velocity in dielectric media]"
      ),
      steps = listOf(
        ExperimentStep(1, "Mount a semicircular crown glass prism (n = 1.52) onto the circular optical spectrometer table.", "PLACE_PRISM", "Align optical bench and place glass prism.", "apparatus == OPTICAL_PRISM"),
        ExperimentStep(2, "Direct a collimated 532 nm diode laser beam normal to the curved surface toward the center.", "ALIGN_LASER", "Turn on laser and aim at normal axis.", "laser_active == true"),
        ExperimentStep(3, "Vary incident angle from 10° to 70° in 10° increments, recording refracted beam angles.", "RECORD_ANGLES", "Sweep incident angle and observe refraction.", "step_progress >= 0.5"),
        ExperimentStep(4, "Carefully increase incident angle until the refracted ray grazes the flat interface at 90°.", "FIND_CRITICAL_ANGLE", "Locate critical angle theta_c ~ 41.14°.", "critical_angle_observed == true"),
        ExperimentStep(5, "Rotate beyond 42° to confirm total internal reflection with 100% reflectance.", "VERIFY_TIR", "Observe complete internal reflection mode.", "tir_verified == true")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p1", "Why does light refract toward the normal when entering an optically denser medium?", "Because the wave speed decreases in the denser medium (v = c/n), reducing wavelength while frequency remains invariant.", "Conceptual"),
        VivaCard("viva-p2", "What condition must be satisfied for total internal reflection to occur?", "Light must travel from an optically denser to a rarer medium, and the angle of incidence must exceed the critical angle.", "Recall"),
        VivaCard("viva-p3", "Why is a semicircular block used rather than a rectangular prism in this experiment?", "A ray aimed at the center enters the curved face perpendicular to the tangent (normal incidence), preventing initial refraction and isolating refraction solely to the flat face.", "Analysis")
      ),
      safetyAlerts = listOf(
        "Never look directly into the laser aperture; wear wavelength-rated safety goggles.",
        "Ensure optical components are mounted securely to avoid glass fractures."
      ),
      expectedObservations = "The ratio sin(θ1)/sin(θ2) remains constant across all measured incident angles, yielding n ≈ 1.52 ± 0.02. The refracted beam disappears precisely at θ1 ≈ 41.1° with a sudden surge in the brightness of the internally reflected ray.",
      references = listOf("Hecht Optics, 5th Edition", "Halliday & Resnick Fundamentals of Physics")
    ),

    // 2. Mechanics: Simple Pendulum & Gravitational Acceleration g
    Experiment(
      id = "phys-02-simple-pendulum",
      departmentId = "physics",
      title = "Simple Harmonic Motion: Determining Local Gravity (g)",
      level = "General Physics I",
      difficultyDots = 2,
      durationMinutes = 30,
      aim = "Determine the local gravitational acceleration g by measuring the oscillation periods of a simple pendulum across diverse string lengths.",
      theoryMarkdown = "A simple pendulum consists of a concentrated mass bob suspended by an inextensible string of length L. For small angular displacements (theta < 10°), the restoring torque is approximately linear (tau ≈ -mgLθ), exhibiting Simple Harmonic Motion with period T = 2 * pi * sqrt(L / g). Plotting T^2 against L generates a linear slope m = 4 * pi^2 / g, from which local gravitational acceleration g is calculated with high precision.",
      chemicalEquations = listOf(
        "T = 2π * √(L / g)",
        "T² = (4π² / g) * L",
        "g = 4π² * (L / T²)"
      ),
      steps = listOf(
        ExperimentStep(1, "Suspend a 50 g brass bob from a rigid laboratory stand with an inextensible thread.", "SUSPEND_BOB", "Attach bob to vertical support clamp.", "apparatus == PENDULUM_STAND"),
        ExperimentStep(2, "Measure effective length L from suspension pivot point to center of mass of the bob.", "MEASURE_LENGTH", "Adjust string length to exactly 80.0 cm.", "length >= 0.8"),
        ExperimentStep(3, "Displace the pendulum bob by a small angle (< 8°) and release without impulse.", "RELEASE_PENDULUM", "Oscillate within small-angle approximation regime.", "angle_deg <= 8"),
        ExperimentStep(4, "Record duration for 20 complete oscillations using an optical photogate timer.", "TIMER_RUN", "Record time for 20 cycles and divide by 20.", "oscillation_count >= 20"),
        ExperimentStep(5, "Repeat for lengths 60 cm, 40 cm, 20 cm and plot T² versus L.", "PLOT_GRAPH", "Compute slope and solve for g.", "linear_fit_complete == true")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p4", "Why must the angular displacement be kept below 10 degrees?", "The linear restoring torque relies on the small angle approximation sin(θ) ≈ θ in radians. At larger angles, higher order anharmonic terms increase the period.", "Theoretical"),
        VivaCard("viva-p5", "Does changing the bob mass from 50 g to 200 g alter the oscillation period?", "No, because gravitational mass and inertial mass are equivalent; mass cancels out of the equation of motion d²θ/dt² + (g/L)θ = 0.", "Recall"),
        VivaCard("viva-p6", "How does buoyancy and air drag systematically affect the measured value of g?", "Viscous air drag slightly lengthens the period, systematically lowering the calculated g value compared to a vacuum.", "Error Analysis")
      ),
      safetyAlerts = listOf(
        "Secure stand base with counterweights to prevent tipping during wide swings.",
        "Ensure bob clamp is tightened firmly."
      ),
      expectedObservations = "T² vs L yields a clean straight line passing through the origin with R² > 0.998. Calculated acceleration due to gravity yields g = 9.81 ± 0.05 m/s².",
      references = listOf("Sears & Zemansky's University Physics", "NIST Reference on Fundamental Physical Constants")
    ),

    // 3. Electromagnetism: Ohm's Law & Circuit Analysis
    Experiment(
      id = "phys-03-ohms-law",
      departmentId = "physics",
      title = "Verification of Ohm's Law & Diode I-V Characteristics",
      level = "AP Physics / Freshman EE",
      difficultyDots = 2,
      durationMinutes = 35,
      aim = "Verify Ohm's law V = IR for metallic ohmic resistors and investigate non-ohmic forward-bias exponential behavior in p-n junction diodes.",
      theoryMarkdown = "Ohm's Law states that the current I flowing through a metallic conductor between two points is directly proportional to the potential difference V across those points at constant temperature: V = IR. Non-ohmic conductors, such as semiconductor p-n diodes, do not obey linear proportionality; instead, current follows the Shockley diode equation I = I_s * (exp(qV / n k T) - 1), exhibiting a steep threshold voltage (~0.6-0.7 V for silicon).",
      chemicalEquations = listOf(
        "V = I * R   [Ohmic regime]",
        "I = I_s * [exp(qV / nkT) - 1]   [Shockley diode equation]",
        "P = V * I = I² * R   [Joule heating power]"
      ),
      steps = listOf(
        ExperimentStep(1, "Assemble DC power supply (0-12 V), variable rheostat, and 100 Ω precision standard resistor.", "SETUP_CIRCUIT", "Connect circuit components in series on breadboard.", "circuit_assembled == true"),
        ExperimentStep(2, "Connect digital voltmeter in parallel across resistor and ammeter in series.", "CONNECT_METERS", "Verify meter polarities and ranges.", "meters_connected == true"),
        ExperimentStep(3, "Vary potential from 1.0 V to 10.0 V in 1.0 V steps, recording current in milliamperes.", "RECORD_IV", "Sweep voltage and collect I-V pairs.", "sweep_complete == true"),
        ExperimentStep(4, "Replace standard resistor with 1N4007 silicon diode and sweep forward bias from 0.0 V to 1.0 V.", "DIODE_MODE", "Record diode threshold knee at ~0.65 V.", "diode_active == true")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p7", "Why should an ammeter have low internal resistance and a voltmeter high internal resistance?", "An ammeter in series must minimize circuit voltage drop; a voltmeter in parallel must draw negligible shunt current.", "Instrumentation"),
        VivaCard("viva-p8", "Why does an incandescent filament lamp deviate from Ohm's Law at high voltages?", "As filament temperature rises from Joule heating, thermal lattice vibrations increase electron scattering, raising resistance.", "Physical Principle")
      ),
      safetyAlerts = listOf(
        "Do not exceed resistor power rating (0.5 W) to prevent thermal burn hazards.",
        "Always de-energize the DC supply before modifying circuit wiring."
      ),
      expectedObservations = "For metallic resistor, current scales linearly with voltage yielding a straight slope of 1/R. For diode, current remains zero until ~0.65 V forward bias knee, then increases exponentially.",
      references = listOf("Sedra & Smith Microelectronic Circuits", "Boylestad Introductory Circuit Analysis")
    ),

    // 4. Modern Physics: Photoelectric Effect & Planck's Constant
    Experiment(
      id = "phys-04-photoelectric-effect",
      departmentId = "physics",
      title = "Photoelectric Effect & Determining Planck's Constant",
      level = "Advanced / Modern Physics",
      difficultyDots = 3,
      durationMinutes = 40,
      aim = "Determine Planck's constant h and the photocathode work function Φ by measuring stopping potentials across discrete spectral emission lines.",
      theoryMarkdown = "Einstein's photoelectric equation states that a photon of frequency ν imparts energy hν to an electron in a metal. The maximum kinetic energy of emitted photoelectrons is KE_max = hν - Φ, where Φ is the work function. Applying a reverse retarding potential V_0 until photocurrent vanishes yields e * V_0 = hν - Φ. Plotting V_0 versus ν yields a straight line with slope h/e and intercept -Φ/e.",
      chemicalEquations = listOf(
        "E = h * ν   [Photon quantization]",
        "e * V_0 = h * ν - Φ",
        "V_0 = (h / e) * ν - (Φ / e)"
      ),
      steps = listOf(
        ExperimentStep(1, "Power on high-pressure mercury discharge lamp and optical phototube enclosure.", "POWER_LAMP", "Initialize phototube apparatus.", "phototube_on == true"),
        ExperimentStep(2, "Insert 365 nm UV filter and align light beam onto cesium photodiode window.", "FILTER_365", "Position narrow bandpass filter.", "wavelength == 365"),
        ExperimentStep(3, "Apply reverse retarding voltage until electrometer photocurrent drops to zero.", "FIND_STOPPING_V", "Fine-tune reverse bias potentiometer.", "photocurrent == 0"),
        ExperimentStep(4, "Repeat for 404 nm, 436 nm, 546 nm, and 577 nm spectral emission lines.", "SWEEP_LINES", "Record stopping voltage for all 5 frequencies.", "frequencies_tested >= 4"),
        ExperimentStep(5, "Plot V_0 against frequency ν and calculate Planck's constant h = slope * e.", "CALCULATE_PLANCK", "Linear regression and determine h.", "h_calculated == true")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p9", "Why could classical Maxwell wave theory not explain the instantaneous emission of photoelectrons?", "Classical theory predicted wave energy would distribute uniformly over the wavefront, requiring minutes to hours for an electron to accumulate sufficient work function energy.", "Historical Context"),
        VivaCard("viva-p10", "Does increasing the light intensity increase the stopping potential?", "No, increasing intensity merely increases the number of photons (and hence photocurrent), but does not alter individual photon energy hν or stopping voltage.", "Key Concept")
      ),
      safetyAlerts = listOf(
        "Mercury vapor lamps emit high-intensity UV radiation; ensure housing shield is closed.",
        "High voltage supply active in electrometer circuit; avoid contact with terminals."
      ),
      expectedObservations = "Stopping potential increases linearly with incident light frequency. The slope of V_0 vs ν gives h ≈ 6.63 x 10^-34 J·s within 3% experimental tolerance.",
      references = listOf("Eisberg & Resnick Quantum Physics of Atoms, Molecules, Solids", "Thornton & Rex Modern Physics")
    ),

    // 5. Wave Physics: Resonance Tube & Speed of Sound
    Experiment(
      id = "phys-05-resonance-tube",
      departmentId = "physics",
      title = "Resonance Tube & Velocity of Acoustic Waves",
      level = "Freshman Physics",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Measure the speed of sound in air at ambient room temperature using a water-column resonance tube and precision tuning forks.",
      theoryMarkdown = "When a vibrating tuning fork is held above an acoustic tube partially filled with water, longitudinal sound waves reflect from the rigid water surface, forming standing waves. Resonance occurs when the air column length matches an odd multiple of quarter-wavelengths: L1 + e = λ/4 and L2 + e = 3λ/4, where e is the end correction. Subtracting yields λ = 2*(L2 - L1), enabling direct calculation of acoustic wave speed v = f * λ.",
      chemicalEquations = listOf(
        "L1 + e = λ / 4   [First harmonic resonance]",
        "L2 + e = 3λ / 4  [Second harmonic resonance]",
        "v = f * λ = 2f * (L2 - L1)",
        "v_T = v_0 * √(1 + T / 273.15)   [Temperature correction]"
      ),
      steps = listOf(
        ExperimentStep(1, "Fill the glass resonance tube with water using the leveling reservoir.", "FILL_TUBE", "Set water level near the top opening.", "water_level_set == true"),
        ExperimentStep(2, "Strike a standardized 512 Hz tuning fork with a rubber mallet and hold over the tube mouth.", "EXCITE_FORK", "Vibrate fork over tube aperture.", "fork_active == true"),
        ExperimentStep(3, "Lower water column slowly until the first sharp acoustic volume resonance maximum is heard.", "FIND_FIRST_NODE", "Pinpoint resonant length L1.", "l1_found == true"),
        ExperimentStep(4, "Lower water further to detect the second resonance node L2.", "FIND_SECOND_NODE", "Pinpoint resonant length L2.", "l2_found == true"),
        ExperimentStep(5, "Calculate acoustic velocity and compare with standard value at current temperature.", "SOLVE_VELOCITY", "Compute wave velocity and end correction.", "velocity_computed == true")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p11", "Why is a displacement node formed at the water surface?", "The water surface represents an acoustically rigid boundary where air molecules cannot displace, creating a pressure antinode and displacement node.", "Acoustics"),
        VivaCard("viva-p12", "What is the physical origin of the end correction e?", "Acoustic reflections do not occur exactly at the open physical rim of the tube, but slightly outside into the unbounded open air by ~0.61 * radius.", "Theoretical Correction")
      ),
      safetyAlerts = listOf(
        "Handle glass resonance column with care; do not strike glass with metallic tuning fork.",
        "Ensure water reservoir hose is clamped tightly."
      ),
      expectedObservations = "Sharp acoustic resonance loudness magnification observed at two distinct water column depths. Calculated sound speed in air yields v ≈ 343 m/s at 20 °C.",
      references = listOf("Kinsler Fundamentals of Acoustics", "French Vibrations and Waves")
    ),

    // 6. Thermodynamics: Specific Heat Capacity via Calorimetry
    Experiment(
      id = "phys-06-calorimetry",
      departmentId = "physics",
      title = "Specific Heat Capacity of Metals via Calorimetry",
      level = "General Physics / Engineering",
      difficultyDots = 2,
      durationMinutes = 30,
      aim = "Determine the specific heat capacity c of unknown metal specimens (copper, aluminum, iron) using a vacuum-jacketed calorimeter and method of mixtures.",
      theoryMarkdown = "Under the First Law of Thermodynamics in an isolated thermal system, heat lost by a hot specimen equals heat absorbed by cold water and the calorimeter vessel: Q_lost = Q_gained. m_m * c_m * (T_m - T_f) = (m_w * c_w + m_cal * c_cal) * (T_f - T_i). Measuring masses and temperature equilibrium allows precise calculation of specific heat capacity c_m.",
      chemicalEquations = listOf(
        "Q_lost = Q_gained",
        "m_metal * c_metal * (T_hot - T_eq) = (m_water * c_water + C_cal) * (T_eq - T_cold)",
        "c_metal = [(m_w * c_w + C_cal) * (T_eq - T_cold)] / [m_metal * (T_hot - T_eq)]"
      ),
      steps = listOf(
        ExperimentStep(1, "Measure mass of dry metal cylinder on 0.01 g analytical balance.", "WEIGH_METAL", "Record metal mass m_m.", "mass_measured == true"),
        ExperimentStep(2, "Submerge metal in boiling water bath (100 °C) for 10 minutes to reach thermal equilibrium.", "HEAT_METAL", "Equilibrate metal at boiling point.", "metal_temp >= 99.5"),
        ExperimentStep(3, "Measure mass and initial temperature T_cold of water in the vacuum calorimeter.", "WEIGH_CALORIMETER", "Prepare cold water in calorimeter.", "calorimeter_ready == true"),
        ExperimentStep(4, "Rapidly transfer hot metal cylinder into calorimeter, close lid, and stir.", "TRANSFER_METAL", "Rapid transfer to minimize radiant convective losses.", "transferred == true"),
        ExperimentStep(5, "Monitor digital temperature probe until peak thermal equilibrium T_eq is reached.", "RECORD_TEQ", "Record highest steady temperature.", "equilibrium_reached == true")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p13", "Why is copper frequently used for the inner calorimeter vessel?", "Copper has high thermal conductivity (rapid heat equalization) and relatively low specific heat capacity (absorbing minimal heat from mixture).", "Materials"),
        VivaCard("viva-p14", "What is the primary source of systematic error during metal transfer?", "Convective and radiative heat dissipation to ambient air during the physical transfer from boiling bath to calorimeter.", "Error Analysis")
      ),
      safetyAlerts = listOf(
        "Use insulated laboratory tongs when handling hot metal cylinders from boiling water.",
        "Wear thermal protective gloves to prevent scalds."
      ),
      expectedObservations = "Calorimeter water temperature rises smoothly and levels off at equilibrium within 60 seconds. Measured specific heats align with reference values: Copper ~385 J/kg·K, Aluminum ~900 J/kg·K.",
      references = listOf("Zemansky Heat and Thermodynamics", "Incropera Fundamentals of Heat and Mass Transfer")
    )
  )
}
