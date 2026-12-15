package com.example.data.experiments

import com.example.data.model.Experiment
import com.example.data.model.ExperimentStep
import com.example.data.model.VivaCard

object PetroleumExperiments {

  val list: List<Experiment> = listOf(
    // 1. Fractional Distillation of Crude Oil
    Experiment(
      id = "petro-01-fractional-distillation",
      departmentId = "petroleum",
      title = "Fractional Distillation of Synthetic Crude Oil",
      level = "Undergraduate / Eng",
      difficultyDots = 3,
      durationMinutes = 40,
      aim = "Separate a synthetic multi-component hydrocarbon crude blend into distinct boiling cuts (naphtha/gasoline <100 °C, kerosene 150–220 °C, and diesel >250 °C) using a packed fractionating column.",
      theoryMarkdown = "Fractional distillation separates volatile liquid mixtures based on differences in vapor pressure according to Raoult's and Dalton's laws: P_i = x_i * P°_i. The fractionating column provides multiple vaporization-condensation equilibrium stages (theoretical plates). As vapor ascends the packed Vigreux column, it repeatedly condenses on down-flowing cooler liquid reflux, progressively enriching the ascending vapor in the lower-boiling lighter component.",
      chemicalEquations = listOf(
        "Raoult's Law: P_total = x_A * P°_A + x_B * P°_B",
        "Fenske Equation: N_min = ln[(x_D / (1-x_D)) * ((1-x_B) / x_B)] / ln(α_AB)"
      ),
      steps = listOf(
        ExperimentStep(1, "Charge 100 mL crude hydrocarbon mixture into a 250 mL round-bottom flask with 2 boiling stones.", "LOAD_FLASK", "Charge round-bottom flask with crude and boiling chips.", "vessel == ROUND_BOTTOM_FLASK"),
        ExperimentStep(2, "Assemble Vigreux fractionating column, Liebig water condenser, and thermometer adapter.", "ASSEMBLE_STILL", "Set up distillation apparatus.", "vessel_ready"),
        ExperimentStep(3, "Apply electrical heating mantle; monitor thermometer vapor head temperature.", "HEAT_STILL", "Heat flask to 80-100 °C.", "temperature >= 75.0"),
        ExperimentStep(4, "Collect Fraction 1 (light naphtha cut, bp 40–95 °C) in measuring cylinder receiver.", "COLLECT_NAPHTHA", "Collect light fraction.", "vessel == MEASURING_CYLINDER"),
        ExperimentStep(5, "Increase heating to collect Fraction 2 (kerosene/middle distillate cut, bp 150–220 °C).", "COLLECT_KEROSENE", "Collect middle distillate.", "temperature >= 150.0")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-pe1", "What is the purpose of adding porous boiling chips or porcelain stones?", "They provide nucleation cavitation sites that promote smooth, uniform bubble formation, preventing explosive bumping and superheating of the liquid.", "Recall"),
        VivaCard("viva-pe2", "How does increasing column reflux ratio (R = L/D) affect distillate purity?", "Higher reflux ratio provides greater contact between countercurrent liquid and vapor phases, increasing effective theoretical plates and sharp separation.", "Application")
      ),
      safetyAlerts = listOf("Hydrocarbon vapors are explosive and flammable; ensure all joints are vapor-tight and keep fire extinguisher nearby."),
      expectedObservations = "Smooth condensation of light clear naphtha drops in the condenser at 78 °C, transitioning to heavier amber kerosene at 170 °C, leaving heavy dark asphaltic residue in flask.",
      references = listOf("ASTM D86: Standard Test Method for Distillation of Petroleum Products")
    ),

    // 2. Viscosity by Ostwald Viscometer
    Experiment(
      id = "petro-02-ostwald-viscosity",
      departmentId = "petroleum",
      title = "Kinematic Viscosity by Ostwald Capillary Viscometer",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Determine the dynamic and kinematic viscosity of petroleum lubricants across temperatures (25 °C and 50 °C) using an Ostwald capillary viscometer and Poiseuille's law.",
      theoryMarkdown = "Viscosity is a fluid's internal friction resisting shear flow. The Hagen–Poiseuille equation relates volumetric flow rate through a capillary tube to pressure gradient: V/t = (π * ΔP * r^4) / (8 * η * L). For capillary viscometers under gravity head, relative viscosity is calculated by comparing efflux time with water: η_oil / η_water = (ρ_oil * t_oil) / (ρ_water * t_water). Viscosity-temperature dependence follows the Walther-ASTM equation.",
      chemicalEquations = listOf(
        "Poiseuille Law: η = (π * r^4 * ΔP * t) / (8 * V * L)",
        "Relative Viscosity: η_1 / η_2 = (ρ_1 * t_1) / (ρ_2 * t_2)",
        "Kinematic Viscosity: ν = η / ρ (Centistokes, cSt)"
      ),
      steps = listOf(
        ExperimentStep(1, "Clean and dry the glass Ostwald viscometer; clamp vertically in thermostatic water bath at 25.0 °C.", "SETUP_VISCOMETER", "Mount viscometer in bath at 25 °C.", "temperature >= 24.0 && temperature <= 26.0"),
        ExperimentStep(2, "Introduce 10.0 mL of lubricant oil into lower reservoir bulb.", "CHARGE_OIL", "Add oil sample.", "vessel_ready"),
        ExperimentStep(3, "Using pipette suction bulb, draw oil into upper bulb until meniscus passes upper timing mark A.", "DRAW_OIL", "Aspirate sample above Mark A.", "vessel_ready"),
        ExperimentStep(4, "Release suction, start precision stopwatch as meniscus passes Mark A, and stop at Mark B.", "TIME_EFFLUX", "Log flow efflux time.", "vessel_ready"),
        ExperimentStep(5, "Repeat at 50.0 °C and calculate Viscosity Index (VI).", "REPEAT_50C", "Measure at higher temperature.", "temperature >= 45.0")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-pe3", "Why does the viscosity of liquids decrease as temperature rises, unlike gases?", "In liquids, cohesive intermolecular forces dominate; thermal expansion weakens these intermolecular bonds, facilitating shear flow.", "Analysis")
      ),
      safetyAlerts = listOf("Never use mouth suction to fill viscometer; always use rubber aspirator bulb."),
      expectedObservations = "Efflux time for lubricant drops from 142.6 s at 25 °C down to 48.2 s at 50 °C, illustrating exponential temperature-thinning behavior.",
      references = listOf("ASTM D445: Standard Test Method for Kinematic Viscosity of Transparent Liquids")
    ),

    // 3. Flash Point (Pensky-Martens)
    Experiment(
      id = "petro-03-flash-point",
      departmentId = "petroleum",
      title = "Closed-Cup Flash Point (Pensky–Martens ASTM D93)",
      level = "Undergraduate / Eng",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Determine the closed-cup flash point and fire point of diesel and heavy fuel oils using the standard Pensky–Martens automated test apparatus.",
      theoryMarkdown = "The flash point is the lowest liquid temperature at which a petroleum test specimen applies sufficient vapor to form an ignitable flammable air-vapor mixture near its surface. The Pensky–Martens closed-cup tester heats the oil in a brass cup at 5–6 °C/min while stirring at 90–120 RPM. At 1 °C temperature increments, stirring is paused and a small pilot flame is lowered through a shutter opening into the vapor headspace. The flash point is the exact temperature at which a distinct momentary flame propagation flashes across the cup surface.",
      chemicalEquations = listOf(
        "Lower Explosive Limit (LEL): Flash occurs when P_vapor(T) / P_ambient >= LEL (approx 1% v/v for diesel)",
        "Barometric Correction: T_corr = T_obs + 0.033 * (101.3 - P_actual [kPa])"
      ),
      steps = listOf(
        ExperimentStep(1, "Fill the clean brass Pensky-Martens test cup to the etched filling mark with diesel fuel.", "FILL_CUP", "Fill brass cup with diesel.", "vessel_ready"),
        ExperimentStep(2, "Fit the cup lid containing mechanical stirrer, thermometer, and shutter test flame.", "ASSEMBLE_CUP", "Fit lid and thermometer.", "vessel_ready"),
        ExperimentStep(3, "Heat the cup at a controlled uniform rate of 5.5 °C/min while stirring at 100 RPM.", "HEAT_CUP", "Start controlled heating.", "temperature >= 40.0"),
        ExperimentStep(4, "Starting at 45 °C, dip test flame into headspace every 1.0 °C increment.", "TEST_IGNITION", "Apply pilot flame shutter.", "vessel_ready"),
        ExperimentStep(5, "Record temperature of first distinct momentary flame flash across cup (expected ~56–62 °C for diesel).", "RECORD_FLASH", "Observe flash point.", "temperature >= 55.0")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-pe4", "What is the key difference between closed-cup and open-cup flash point determinations?", "Closed-cup prevents vapor loss and simulates enclosed storage/shipping tanks, yielding lower and safer flash point temperatures (~5–10 °C lower than open-cup).", "Recall")
      ),
      safetyAlerts = listOf("Keep test cup enclosed; have CO2 fire extinguisher immediately accessible."),
      expectedObservations = "At 58.0 °C, when the shutter opens, an audible pop and instantaneous bright blue-orange flame propagates across the entire fuel surface, confirming diesel specification.",
      references = listOf("ASTM D93: Standard Test Methods for Flash Point by Pensky-Martens Closed Cup Tester")
    ),

    // 4. Oil-Water Separation & Emulsion Breaking
    Experiment(
      id = "petro-04-emulsion-breaking",
      departmentId = "petroleum",
      title = "Crude Oil Emulsion Breaking & Demulsification",
      level = "Undergraduate / Eng",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Investigate the stability of water-in-crude oil (W/O) emulsions and evaluate chemical demulsifiers and thermal heating on coalescence kinetics and phase separation.",
      theoryMarkdown = "Produced crude oil frequently forms tight water-in-oil (W/O) emulsions stabilized by rigid interfacial films of natural surfactants (asphaltenes, resins, naphthenic acids). Demulsifiers are specialized amphiphilic polyoxyalkylene block copolymers that migrate rapidly to the oil-water interface, displace the rigid asphaltene film, and lower interfacial tension. Heating reduces continuous phase oil viscosity, accelerating droplet collision and gravitational Stokes settling: v_sed = [2 * r^2 * (ρ_w - ρ_o) * g] / (9 * η_o).",
      chemicalEquations = listOf(
        "Stokes Settling: v = [2 * r^2 * (ρ_water - ρ_oil) * g] / (9 * η_oil)",
        "Interfacial Displacement: Demulsifier replaces rigid asphaltene film -> droplet coalescence"
      ),
      steps = listOf(
        ExperimentStep(1, "Create a stable 30% W/O emulsion by high-shear blending of 70 mL crude oil and 30 mL brine.", "MAKE_EMULSION", "Prepare emulsion.", "has_chemical(distilled_water) && has_chemical(nacl)"),
        ExperimentStep(2, "Pour 50 mL emulsion into two 100 mL graduated centrifuge tubes (Tube A = Control, Tube B = Treated).", "POUR_TUBES", "Fill graduated centrifuge tubes.", "vessel == MEASURING_CYLINDER"),
        ExperimentStep(3, "Add 50 ppm chemical demulsifier (polyol surfactant) to Tube B and shake 100 times.", "ADD_DEMULSIFIER", "Add demulsifier to Tube B.", "vessel_ready"),
        ExperimentStep(4, "Place both tubes in water bath at 65 °C; log separated water volume over 30 minutes.", "HEAT_SEPARATE", "Heat at 65 °C and measure phase separation.", "temperature >= 60.0")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-pe5", "Why must water and salt be rigorously removed from crude oil prior to refinery distillation?", "Water causes explosive steam expansion in atmospheric furnaces; chloride salts hydrolyze into HCl gas causing catastrophic tower overhead corrosion.", "Analysis")
      ),
      safetyAlerts = listOf("Handle brine-oil waste safely; avoid skin contact with polyol demulsifiers."),
      expectedObservations = "Control tube A remains emulsified with less than 2 mL separated water. Treated tube B cleanly separates into two sharp phases within 15 minutes: 15 mL clear bottom brine and upper dark crude.",
      references = listOf("Manning, F. S. Oilfield Processing of Petroleum: Crude Oil")
    ),

    // 5. API Gravity and Density
    Experiment(
      id = "petro-05-api-gravity",
      departmentId = "petroleum",
      title = "API Gravity & True Density Determination",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 20,
      aim = "Measure the specific gravity (SG 60/60 °F) of fuel samples using precision glass hydrometers and calculate standard °API Gravity to classify light, medium, and heavy crude oils.",
      theoryMarkdown = "The American Petroleum Institute (API) gravity is the worldwide metric for measuring the heaviness of petroleum liquids relative to water: °API = (141.5 / SG @ 60°F) - 131.5. A hydrometer floats based on Archimedes' principle. Higher °API gravity denotes a lighter, lower-density petroleum fraction with higher commercial yield of valuable gasoline and naphtha: Light crude > 31.1 °API; Medium crude 22.3–31.1 °API; Heavy crude < 22.3 °API.",
      chemicalEquations = listOf(
        "API Gravity: °API = (141.5 / Specific Gravity @ 60°F) - 131.5",
        "Specific Gravity: SG = ρ_oil / ρ_water @ 15.56 °C (60 °F)"
      ),
      steps = listOf(
        ExperimentStep(1, "Fill a clean glass hydrometer cylinder with petroleum test specimen.", "FILL_CYLINDER", "Fill graduated cylinder with fuel.", "vessel == MEASURING_CYLINDER"),
        ExperimentStep(2, "Measure and record fuel temperature with precision digital thermometer.", "MEASURE_TEMP", "Log fuel temperature.", "vessel_ready"),
        ExperimentStep(3, "Lower hydrometer gently into fuel, give a slight spin to release clinging air bubbles, and let it float freely.", "FLOAT_HYDROMETER", "Float hydrometer.", "vessel_ready"),
        ExperimentStep(4, "Read meniscus scale at liquid-air interface and correct observed reading to standard 60 °F (15.56 °C).", "READ_SCALE", "Read API scale.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-pe6", "Why does an oil with lower specific gravity possess a higher °API gravity value?", "The API gravity scale is mathematically inverse to specific gravity: lighter, less dense oils have higher numerical °API values.", "Recall")
      ),
      safetyAlerts = listOf("Prevent petroleum splashing onto skin; wipe cylinders with solvent rags."),
      expectedObservations = "Hydrometer settles at 0.845 specific gravity at 15.5 °C, corresponding to 35.9 °API, classifying the sample as a premium light sweet crude oil.",
      references = listOf("ASTM D1298: Standard Test Method for Density, Relative Density, or API Gravity of Crude Petroleum")
    ),

    // 6. Cloud Point and Pour Point
    Experiment(
      id = "petro-06-cloud-pour-point",
      departmentId = "petroleum",
      title = "Low-Temperature Flow: Cloud Point & Pour Point",
      level = "Undergraduate / Eng",
      difficultyDots = 2,
      durationMinutes = 30,
      aim = "Determine the cloud point (initial paraffin wax crystallization) and pour point (lowest flow temperature) of diesel fuel using cold bath cooling cycles (ASTM D97 / D2500).",
      theoryMarkdown = "Petroleum distillates contain dissolved n-alkane paraffin waxes. As fuel cools, high-molecular-weight paraffins exceed their solubility limit and crystallize. The Cloud Point is the temperature at which a distinct haziness or wax cloud first forms in the liquid. Upon further cooling, wax crystals grow into an interlocking 3D macroscopic gel matrix that traps liquid oil. The Pour Point is the lowest temperature at which the fuel still shows movement when the test jar is tilted horizontally for 5 seconds.",
      chemicalEquations = listOf(
        "Wax Crystallization: Liquid n-Alkanes (C18–C30) --[Cooling]--> Orthorhombic Solid Wax Platelets",
        "Pour Point: Sol-to-gel transition when yield stress exceeds gravitational head"
      ),
      steps = listOf(
        ExperimentStep(1, "Pour dry diesel fuel into cylindrical glass test jar to the 54 mm fill mark.", "FILL_TEST_JAR", "Fill test jar with diesel.", "vessel_ready"),
        ExperimentStep(2, "Insert cork stopper holding high-precision low-temperature thermometer.", "INSERT_THERMOMETER", "Fit low-temp thermometer.", "vessel_ready"),
        ExperimentStep(3, "Place jar into cooling jacket in refrigerated bath maintained at -18 °C.", "COOL_SAMPLE", "Immerse in cooling bath.", "vessel_ready"),
        ExperimentStep(4, "Inspect jar every 1 °C: record Cloud Point when faint wax turbidity clouds the bottom.", "DETECT_CLOUD", "Record cloud point.", "vessel_ready"),
        ExperimentStep(5, "Continue cooling; tilt jar horizontally every 3 °C: record Pour Point when no movement occurs for 5 s.", "DETECT_POUR", "Record pour point.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-pe7", "How do pour point depressant (PPD) polymeric additives prevent fuel gelation?", "PPD polymers co-crystallize with paraffin wax crystals, modifying their crystal habit into compact spheres and preventing the formation of an interlocking gel lattice.", "Analysis")
      ),
      safetyAlerts = listOf("Avoid cryogenic skin frostbite when handling sub-zero cooling bath fluids."),
      expectedObservations = "Clear diesel develops distinct bottom cloudiness at -3.0 °C (Cloud Point). Liquid continues to flow until -12.0 °C, where it sets into a firm gel that does not sag when tilted (Pour Point = -9.0 °C).",
      references = listOf("ASTM D97: Standard Test Method for Pour Point of Petroleum Products")
    )
  )
}
