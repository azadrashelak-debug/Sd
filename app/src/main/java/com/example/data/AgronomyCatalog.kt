package com.example.data

enum class AreaUnit(val label: String, val decimalsPerUnit: Double) {
  DECIMAL("Decimal", 1.0),
  BIGHA("Bigha (33 dec)", 33.0),
  ACRE("Acre (100 dec)", 100.0),
  HECTARE("Hectare (247 dec)", 247.105),
}

enum class SoilFertility(val label: String, val factor: Double) {
  LOW("Low Fertility", 1.25),
  MEDIUM("Medium Fertility", 1.0),
  OPTIMUM("Optimum Fertility", 0.75),
}

/**
 * Standard per-hectare balanced fertilizer guide (kg/ha) aligned with BARC
 * Fertilizer Recommendation Guide baseline for Bangladesh extension officers.
 */
data class CropFertilizerProfile(
  val cropName: String,
  val season: String,
  val ureaPerHa: Double,
  val tspPerHa: Double,
  val mopPerHa: Double,
  val gypsumPerHa: Double,
  val zincPerHa: Double,
  val organicManureTonPerHa: Double,
  val applicationSchedule: List<String>,
)

data class CalculatedFertilizerDose(
  val areaDecimals: Double,
  val areaHectares: Double,
  val ureaKg: Double,
  val tspKg: Double,
  val mopKg: Double,
  val gypsumKg: Double,
  val zincKg: Double,
  val organicManureKg: Double,
)

data class PestAdvisoryItem(
  val id: String,
  val name: String,
  val cropGroup: String,
  val kind: String, // "Pest" or "Disease"
  val riskLevel: String, // "High" or "Moderate"
  val symptoms: String,
  val threshold: String,
  val management: String,
)

object AgronomyCatalog {
  val fertilizerProfiles: List<CropFertilizerProfile> = listOf(
    CropFertilizerProfile(
      cropName = "Boro Rice",
      season = "Rabi (Nov–May)",
      ureaPerHa = 300.0,
      tspPerHa = 100.0,
      mopPerHa = 120.0,
      gypsumPerHa = 110.0,
      zincPerHa = 10.0,
      organicManureTonPerHa = 5.0,
      applicationSchedule = listOf(
        "Basal (final land prep): Full TSP, MOP, Gypsum, Zinc & organic manure.",
        "1st Top Dress (15–20 DAT): 1/3 Urea after draining excess water.",
        "2nd Top Dress (30–35 DAT): 1/3 Urea at active tillering stage.",
        "3rd Top Dress (50–55 DAT): 1/3 Urea before panicle initiation.",
      ),
    ),
    CropFertilizerProfile(
      cropName = "T. Aman Rice",
      season = "Kharif-II (Jun–Nov)",
      ureaPerHa = 165.0,
      tspPerHa = 60.0,
      mopPerHa = 75.0,
      gypsumPerHa = 60.0,
      zincPerHa = 6.0,
      organicManureTonPerHa = 5.0,
      applicationSchedule = listOf(
        "Basal (final plowing): Full TSP, Gypsum, Zinc, 2/3 MOP & manure.",
        "1st Top Dress (10–15 DAT): 1/3 Urea at establishment.",
        "2nd Top Dress (25–30 DAT): 1/3 Urea + remaining 1/3 MOP at tillering.",
        "3rd Top Dress (40–45 DAT): Final 1/3 Urea at panicle initiation.",
      ),
    ),
    CropFertilizerProfile(
      cropName = "Aus Rice",
      season = "Kharif-I (Mar–Jul)",
      ureaPerHa = 140.0,
      tspPerHa = 55.0,
      mopPerHa = 65.0,
      gypsumPerHa = 45.0,
      zincPerHa = 4.0,
      organicManureTonPerHa = 3.0,
      applicationSchedule = listOf(
        "Basal: Full TSP, MOP, Gypsum, Zinc & compost.",
        "1st Top Dress (15–20 DAT): Half of Urea after weeding.",
        "2nd Top Dress (35–40 DAT): Remaining half of Urea at panicle initiation.",
      ),
    ),
    CropFertilizerProfile(
      cropName = "Wheat",
      season = "Rabi (Nov–Mar)",
      ureaPerHa = 220.0,
      tspPerHa = 135.0,
      mopPerHa = 110.0,
      gypsumPerHa = 110.0,
      zincPerHa = 6.0,
      organicManureTonPerHa = 5.0,
      applicationSchedule = listOf(
        "Basal (sowing): 2/3 Urea + full TSP, MOP, Gypsum, Zinc & manure.",
        "Crown Root Initiation (17–21 DAS): Remaining 1/3 Urea right after 1st irrigation.",
      ),
    ),
    CropFertilizerProfile(
      cropName = "Potato",
      season = "Rabi (Nov–Feb)",
      ureaPerHa = 280.0,
      tspPerHa = 180.0,
      mopPerHa = 260.0,
      gypsumPerHa = 120.0,
      zincPerHa = 10.0,
      organicManureTonPerHa = 8.0,
      applicationSchedule = listOf(
        "Basal (planting): Half Urea + full TSP, MOP, Gypsum, Zinc & well-rotted FYM.",
        "Top Dress (30–35 DAP): Remaining half Urea before earthing up and irrigation.",
      ),
    ),
    CropFertilizerProfile(
      cropName = "Maize",
      season = "Rabi / Kharif",
      ureaPerHa = 420.0,
      tspPerHa = 200.0,
      mopPerHa = 175.0,
      gypsumPerHa = 150.0,
      zincPerHa = 10.0,
      organicManureTonPerHa = 5.0,
      applicationSchedule = listOf(
        "Basal: 1/3 Urea + full TSP, MOP, Gypsum & Zinc.",
        "1st Top Dress (30–35 DAS): 1/3 Urea at knee-high stage followed by irrigation.",
        "2nd Top Dress (55–60 DAS): Final 1/3 Urea before tasseling.",
      ),
    ),
    CropFertilizerProfile(
      cropName = "Mustard",
      season = "Rabi (Oct–Feb)",
      ureaPerHa = 200.0,
      tspPerHa = 150.0,
      mopPerHa = 90.0,
      gypsumPerHa = 150.0,
      zincPerHa = 5.0,
      organicManureTonPerHa = 4.0,
      applicationSchedule = listOf(
        "Basal: Half Urea + full TSP, MOP, Gypsum & Zinc.",
        "Top Dress (25–30 DAS): Remaining half Urea just before flowering & irrigation.",
      ),
    ),
    CropFertilizerProfile(
      cropName = "Jute",
      season = "Kharif-I (Mar–Aug)",
      ureaPerHa = 160.0,
      tspPerHa = 45.0,
      mopPerHa = 90.0,
      gypsumPerHa = 70.0,
      zincPerHa = 5.0,
      organicManureTonPerHa = 4.0,
      applicationSchedule = listOf(
        "Basal: Half Urea + full TSP, MOP, Gypsum & Zinc.",
        "Top Dress (40–45 DAS): Remaining half Urea after thinning and weeding.",
      ),
    ),
  )

  fun calculate(
    profile: CropFertilizerProfile,
    amount: Double,
    unit: AreaUnit,
    fertility: SoilFertility,
  ): CalculatedFertilizerDose {
    val safeAmount = amount.coerceAtLeast(0.0)
    val decimals = safeAmount * unit.decimalsPerUnit
    val hectares = decimals / AreaUnit.HECTARE.decimalsPerUnit
    val factor = fertility.factor
    return CalculatedFertilizerDose(
      areaDecimals = decimals,
      areaHectares = hectares,
      ureaKg = profile.ureaPerHa * hectares * factor,
      tspKg = profile.tspPerHa * hectares * factor,
      mopKg = profile.mopPerHa * hectares * factor,
      gypsumKg = profile.gypsumPerHa * hectares * factor,
      zincKg = profile.zincPerHa * hectares * factor,
      organicManureKg = profile.organicManureTonPerHa * 1000.0 * hectares,
    )
  }

  val pestAdvisories: List<PestAdvisoryItem> = listOf(
    PestAdvisoryItem(
      id = "rice_blast",
      name = "Rice Blast (Neck & Leaf)",
      cropGroup = "Rice (Boro / Aman)",
      kind = "Disease",
      riskLevel = "High",
      symptoms = "Spindle-shaped gray lesions with brown borders on leaves; dark necrotic ring below panicle neck causing unfilled grains.",
      threshold = "Act immediately at 5% leaf area infection or any neck blast symptom in booting stage.",
      management = "Maintain 2–3 cm standing water, avoid excess Urea top-dressing, and apply Tricyclazole or Azoxystrobin + Difenoconazole at booting/heading.",
    ),
    PestAdvisoryItem(
      id = "bph",
      name = "Brown Planthopper (BPH)",
      cropGroup = "Rice",
      kind = "Pest",
      riskLevel = "High",
      symptoms = "Circular patches of yellowing and drying plants ('hopper burn'); clusters of brown nymphs at stem base near water line.",
      threshold = "4–5 nymphs/adults per hill on 10 randomly inspected hills (or 2 gravid females/hill).",
      management = "Drain water for 3–5 days, keep spacing airy (alley ways), encourage spiders/mirid bugs, and spray Imidacloprid or Pymetrozine targeting stem bases.",
    ),
    PestAdvisoryItem(
      id = "late_blight",
      name = "Late Blight of Potato",
      cropGroup = "Potato / Tomato",
      kind = "Disease",
      riskLevel = "High",
      symptoms = "Water-soaked dark green to black leaf spots with white velvety fungal growth underneath during cool foggy mornings.",
      threshold = "Preventive spray when night temp drops below 15°C with fog/humidity >85%.",
      management = "Ensure ridge drainage, spray Mancozeb protectively every 7 days, or switch to Cymoxanil + Mancozeb / Metalaxyl-based curative fungicide.",
    ),
    PestAdvisoryItem(
      id = "stem_borer",
      name = "Yellow Stem Borer",
      cropGroup = "Rice",
      kind = "Pest",
      riskLevel = "Moderate",
      symptoms = "Central shoot dries into 'dead heart' at vegetative stage; empty upright white panicles ('white head') after flowering.",
      threshold = "1–2 egg masses/m² or 10% dead hearts / 5% white heads.",
      management = "Install light traps and perching sticks (perchings/bigha), clip seedling tips before transplanting, and apply Fipronil or Cartap only if ETL is crossed.",
    ),
    PestAdvisoryItem(
      id = "fall_armyworm",
      name = "Fall Armyworm (FAW)",
      cropGroup = "Maize",
      kind = "Pest",
      riskLevel = "High",
      symptoms = "Window-pane scraped leaves, ragged whorl holes with moist sawdust-like frass, and larvae with inverted 'Y' head mark.",
      threshold = "20% infested whorls in early vegetative stage or 10% damaged tassels/ears.",
      management = "Deploy pheromone traps early, hand-crush egg masses, apply Bacillus thuringiensis (Bt) or Spinetoram directly into whorls in late afternoon.",
    ),
    PestAdvisoryItem(
      id = "wheat_rust",
      name = "Leaf & Yellow Rust",
      cropGroup = "Wheat",
      kind = "Disease",
      riskLevel = "Moderate",
      symptoms = "Orange-brown pustules scattered on leaves (leaf rust) or yellow stripes along veins (stripe rust).",
      threshold = "Early pustule detection on upper leaves before grain filling.",
      management = "Grow resistant BARI Gom varieties, avoid late sowing, and spray Propiconazole or Tebuconazole if disease spreads past lower canopy.",
    ),
  )
}
