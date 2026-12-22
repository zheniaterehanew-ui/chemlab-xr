package com.apexspatial.chemlabxr.model

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class ElementType(
    val symbol: String,
    val fullName: String,
    val atomicNumber: Int,
    val atomicMass: Double,
    val cpkColorHex: Long,
    val covalentRadiusM: Float,
    val vdwRadiusM: Float
) {
    H("H", "Hydrogen", 1, 1.008, 0xFFF1F5F9, 0.024f, 0.056f),
    C("C", "Carbon", 6, 12.011, 0xFF334155, 0.038f, 0.082f),
    N("N", "Nitrogen", 7, 14.007, 0xFF3B82F6, 0.036f, 0.078f),
    O("O", "Oxygen", 8, 15.999, 0xFFEF4444, 0.035f, 0.074f)
}

data class AtomSpec(
    val element: ElementType,
    val x: Float,
    val y: Float,
    val z: Float
)

data class BondSpec(
    val fromIdx: Int,
    val toIdx: Int,
    val order: Int = 1 // 1 = single, 2 = double
)

data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class MoleculeDef(
    val id: String,
    val name: String,
    val formula: String,
    val category: String,
    val geometry: String,
    val bondAngle: String,
    val hybridization: String,
    val dipoleDebye: String,
    val summary: String,
    val accentHex: Long,
    val atoms: List<AtomSpec>,
    val bonds: List<BondSpec>,
    val quiz: QuizQuestion
) {
    val molarMassGPerMol: Double
        get() = atoms.sumOf { it.element.atomicMass }

    val atomCountsText: String
        get() = atoms.groupingBy { it.element.symbol }.eachCount()
            .entries.sortedBy { it.key }
            .joinToString(" · ") { "${it.key}: ${it.value}" }
}

data class Vec3f(val x: Float, val y: Float, val z: Float)
data class Quatf(val x: Float, val y: Float, val z: Float, val w: Float)

object MoleculeCatalog {

    private fun buildBenzene(): MoleculeDef {
        val atoms = mutableListOf<AtomSpec>()
        val bonds = mutableListOf<BondSpec>()
        val rC = 0.135f
        val rH = 0.228f
        for (i in 0 until 6) {
            val a = (i * 60.0) * PI / 180.0
            atoms.add(AtomSpec(ElementType.C, (rC * cos(a)).toFloat(), (rC * sin(a)).toFloat(), 0f))
        }
        for (i in 0 until 6) {
            val a = (i * 60.0) * PI / 180.0
            atoms.add(AtomSpec(ElementType.H, (rH * cos(a)).toFloat(), (rH * sin(a)).toFloat(), 0f))
        }
        for (i in 0 until 6) {
            bonds.add(BondSpec(i, (i + 1) % 6, if (i % 2 == 0) 2 else 1))
            bonds.add(BondSpec(i, 6 + i, 1))
        }
        return MoleculeDef(
            id = "benzene",
            name = "Benzene",
            formula = "C₆H₆",
            category = "Aromatic",
            geometry = "Planar Hexagonal Ring",
            bondAngle = "120.0°",
            hybridization = "sp² (delocalized π)",
            dipoleDebye = "0.00 D (Nonpolar)",
            summary = "Archetypal aromatic hydrocarbon with six equivalent delocalized pi-electron carbon bonds.",
            accentHex = 0xFF38BDF8,
            atoms = atoms,
            bonds = bonds,
            quiz = QuizQuestion(
                prompt = "What is the C–C–C bond angle inside the planar benzene ring?",
                options = listOf("109.5°", "120.0°", "180.0°"),
                correctIndex = 1,
                explanation = "All six carbons in benzene are sp² hybridized, forming a flat regular hexagon with 120.0° angles."
            )
        )
    }

    private fun buildCaffeine(): MoleculeDef {
        // Bicyclic purine-like xanthine skeleton (6-membered pyrimidinedione fused with 5-membered imidazole)
        val atoms = listOf(
            // 6-ring (0..5): N1, C2, N3, C4, C5, C6
            AtomSpec(ElementType.N, -0.115f,  0.070f, 0.00f), // 0 N1
            AtomSpec(ElementType.C, -0.115f, -0.048f, 0.00f), // 1 C2
            AtomSpec(ElementType.N, -0.012f, -0.105f, 0.00f), // 2 N3
            AtomSpec(ElementType.C,  0.088f, -0.045f, 0.00f), // 3 C4
            AtomSpec(ElementType.C,  0.088f,  0.072f, 0.00f), // 4 C5
            AtomSpec(ElementType.C, -0.012f,  0.130f, 0.00f), // 5 C6
            // 5-ring (6..8): N7, C8, N9
            AtomSpec(ElementType.N,  0.195f,  0.105f, 0.00f), // 6 N7
            AtomSpec(ElementType.C,  0.258f,  0.012f, 0.00f), // 7 C8
            AtomSpec(ElementType.N,  0.195f, -0.082f, 0.00f), // 8 N9
            // Carbonyl oxygens (9, 10)
            AtomSpec(ElementType.O, -0.215f, -0.102f, 0.00f), // 9 O on C2
            AtomSpec(ElementType.O, -0.012f,  0.242f, 0.00f), // 10 O on C6
            // 3 Methyl carbons (11, 12, 13)
            AtomSpec(ElementType.C, -0.222f,  0.132f, 0.02f), // 11 Me on N1
            AtomSpec(ElementType.C, -0.012f, -0.225f, -0.02f), // 12 Me on N3
            AtomSpec(ElementType.C,  0.242f,  0.215f, 0.02f), // 13 Me on N7
            // Key terminal hydrogens (14..17)
            AtomSpec(ElementType.H,  0.348f,  0.012f, 0.00f), // 14 H on C8
            AtomSpec(ElementType.H, -0.295f,  0.105f, 0.07f), // 15 H on Me1
            AtomSpec(ElementType.H,  0.045f, -0.275f, -0.07f), // 16 H on Me3
            AtomSpec(ElementType.H,  0.315f,  0.240f, 0.07f)  // 17 H on Me7
        )
        val bonds = listOf(
            BondSpec(0, 1, 1), BondSpec(1, 2, 1), BondSpec(2, 3, 1),
            BondSpec(3, 4, 2), BondSpec(4, 5, 1), BondSpec(5, 0, 1),
            BondSpec(4, 6, 1), BondSpec(6, 7, 1), BondSpec(7, 8, 2), BondSpec(8, 3, 1),
            BondSpec(1, 9, 2), BondSpec(5, 10, 2),
            BondSpec(0, 11, 1), BondSpec(2, 12, 1), BondSpec(6, 13, 1),
            BondSpec(7, 14, 1), BondSpec(11, 15, 1), BondSpec(12, 16, 1), BondSpec(13, 17, 1)
        )
        return MoleculeDef(
            id = "caffeine",
            name = "Caffeine",
            formula = "C₈H₁₀N₄O₂",
            category = "Alkaloid",
            geometry = "Fused Bicyclic Xanthine",
            bondAngle = "119°–122° (ring)",
            hybridization = "sp² ring · sp³ methyls",
            dipoleDebye = "3.64 D (Polar)",
            summary = "Central nervous system stimulant featuring fused 6- and 5-membered nitrogenous rings with two carbonyl oxygens.",
            accentHex = 0xFFF59E0B,
            atoms = atoms,
            bonds = bonds,
            quiz = QuizQuestion(
                prompt = "How many nitrogen atoms are embedded in caffeine's bicyclic xanthine core?",
                options = listOf("2 Nitrogens", "4 Nitrogens", "6 Nitrogens"),
                correctIndex = 1,
                explanation = "Caffeine (C₈H₁₀N₄O₂) has 4 nitrogen atoms across its fused pyrimidinedione and imidazole rings."
            )
        )
    }

    private fun buildDiamondLattice(): MoleculeDef {
        // Tetrahedral 3D diamond carbon cluster (center + 4 inner + 9 outer tetrahedral vertices)
        val s = 0.095f
        val atoms = listOf(
            AtomSpec(ElementType.C,  0.00f,  0.00f,  0.00f), // 0 center
            AtomSpec(ElementType.C,  s,      s,      s),     // 1
            AtomSpec(ElementType.C, -s,     -s,      s),     // 2
            AtomSpec(ElementType.C, -s,      s,     -s),     // 3
            AtomSpec(ElementType.C,  s,     -s,     -s),     // 4
            // Secondary tetrahedral shell
            AtomSpec(ElementType.C,  2*s,    2*s,    0f),    // 5
            AtomSpec(ElementType.C,  2*s,    0f,     2*s),   // 6
            AtomSpec(ElementType.C,  0f,     2*s,    2*s),   // 7
            AtomSpec(ElementType.C, -2*s,   -2*s,    0f),    // 8
            AtomSpec(ElementType.C, -2*s,    0f,     2*s),   // 9
            AtomSpec(ElementType.C,  0f,    -2*s,    2*s),   // 10
            AtomSpec(ElementType.C, -2*s,    2*s,    0f),    // 11
            AtomSpec(ElementType.C,  2*s,   -2*s,    0f),    // 12
            AtomSpec(ElementType.C,  0f,     0f,    -2*s)    // 13
        )
        val bonds = listOf(
            BondSpec(0, 1), BondSpec(0, 2), BondSpec(0, 3), BondSpec(0, 4),
            BondSpec(1, 5), BondSpec(1, 6), BondSpec(1, 7),
            BondSpec(2, 8), BondSpec(2, 9), BondSpec(2, 10),
            BondSpec(3, 11), BondSpec(3, 13),
            BondSpec(4, 12), BondSpec(4, 13)
        )
        return MoleculeDef(
            id = "diamond",
            name = "Diamond Lattice",
            formula = "C₁₄ (sp³)",
            category = "Crystal",
            geometry = "3D Tetrahedral Network",
            bondAngle = "109.5°",
            hybridization = "sp³ (4 σ-bonds/C)",
            dipoleDebye = "0.00 D (Covalent)",
            summary = "Rigid 3D tetrahedral carbon network giving diamond the highest hardness and thermal conductivity of natural bulk crystals.",
            accentHex = 0xFFA855F7,
            atoms = atoms,
            bonds = bonds,
            quiz = QuizQuestion(
                prompt = "Why is diamond extraordinarily hard compared to planar graphite?",
                options = listOf("Weak ionic bonds", "3D sp³ tetrahedral covalent network", "Hydrogen bonding"),
                correctIndex = 1,
                explanation = "Every carbon in diamond forms 4 strong sp³ sigma bonds at 109.5° in all three spatial dimensions."
            )
        )
    }

    val MOLECULES: List<MoleculeDef> = listOf(
        buildCaffeine(),
        buildBenzene(),
        buildDiamondLattice(),
        MoleculeDef(
            id = "ethanol",
            name = "Ethanol",
            formula = "C₂H₅OH",
            category = "Alcohol",
            geometry = "Tetrahedral + Bent OH",
            bondAngle = "109.5° / 104.5°",
            hybridization = "sp³",
            dipoleDebye = "1.69 D (Polar)",
            summary = "Two-carbon organic alcohol combining a nonpolar ethyl chain with a hydrogen-bonding hydroxyl group.",
            accentHex = 0xFF2CE59B,
            atoms = listOf(
                AtomSpec(ElementType.C, -0.105f, -0.020f,  0.00f), // 0 C1
                AtomSpec(ElementType.C,  0.042f,  0.042f,  0.00f), // 1 C2
                AtomSpec(ElementType.O,  0.145f, -0.055f,  0.00f), // 2 O
                AtomSpec(ElementType.H,  0.228f, -0.015f,  0.00f), // 3 HO
                AtomSpec(ElementType.H, -0.178f,  0.052f,  0.00f), // 4
                AtomSpec(ElementType.H, -0.125f, -0.085f,  0.082f), // 5
                AtomSpec(ElementType.H, -0.125f, -0.085f, -0.082f), // 6
                AtomSpec(ElementType.H,  0.055f,  0.108f,  0.082f), // 7
                AtomSpec(ElementType.H,  0.055f,  0.108f, -0.082f)  // 8
            ),
            bonds = listOf(
                BondSpec(0, 1), BondSpec(1, 2), BondSpec(2, 3),
                BondSpec(0, 4), BondSpec(0, 5), BondSpec(0, 6),
                BondSpec(1, 7), BondSpec(1, 8)
            ),
            quiz = QuizQuestion(
                prompt = "Which functional group lets ethanol dissolve effortlessly in water?",
                options = listOf("Hydroxyl (–OH)", "Methyl (–CH₃)", "Alkene (C=C)"),
                correctIndex = 0,
                explanation = "The polar –OH hydroxyl group forms strong hydrogen bonds with surrounding water molecules."
            )
        ),
        MoleculeDef(
            id = "methane",
            name = "Methane",
            formula = "CH₄",
            category = "Alkane",
            geometry = "Regular Tetrahedron",
            bondAngle = "109.5°",
            hybridization = "sp³",
            dipoleDebye = "0.00 D (Nonpolar)",
            summary = "Simplest hydrocarbon: symmetric tetrahedral geometry cancels all four C–H bond dipoles completely.",
            accentHex = 0xFF06B6D4,
            atoms = listOf(
                AtomSpec(ElementType.C,  0.00f,  0.00f,  0.00f),
                AtomSpec(ElementType.H,  0.11f,  0.11f,  0.11f),
                AtomSpec(ElementType.H, -0.11f, -0.11f,  0.11f),
                AtomSpec(ElementType.H, -0.11f,  0.11f, -0.11f),
                AtomSpec(ElementType.H,  0.11f, -0.11f, -0.11f)
            ),
            bonds = listOf(BondSpec(0, 1), BondSpec(0, 2), BondSpec(0, 3), BondSpec(0, 4)),
            quiz = QuizQuestion(
                prompt = "What is the exact 3D VSEPR geometry of Methane (CH₄)?",
                options = listOf("Square Planar (90°)", "Tetrahedral (109.5°)", "Linear (180°)"),
                correctIndex = 1,
                explanation = "Four bonding electron pairs around Carbon repel equally in 3D space, yielding a 109.5° tetrahedron."
            )
        ),
        MoleculeDef(
            id = "water",
            name = "Water",
            formula = "H₂O",
            category = "Solvent",
            geometry = "Bent (2 Lone Pairs)",
            bondAngle = "104.5°",
            hybridization = "sp³",
            dipoleDebye = "1.85 D (Strongly Polar)",
            summary = "Two lone pairs on Oxygen compress the H–O–H bond from 109.5° down to 104.5°, creating life-enabling polarity.",
            accentHex = 0xFFF43F5E,
            atoms = listOf(
                AtomSpec(ElementType.O,  0.000f,  0.040f, 0f),
                AtomSpec(ElementType.H, -0.118f, -0.052f, 0f),
                AtomSpec(ElementType.H,  0.118f, -0.052f, 0f)
            ),
            bonds = listOf(BondSpec(0, 1), BondSpec(0, 2)),
            quiz = QuizQuestion(
                prompt = "Why is Water's H–O–H angle 104.5° instead of 109.5°?",
                options = listOf("Two lone pairs repel harder", "Hydrogen atoms attract", "Oxygen is sp hybridized"),
                correctIndex = 0,
                explanation = "Oxygen's two unshared lone pairs occupy more angular volume than bonding pairs, compressing H–O–H to 104.5°."
            )
        )
    )

    fun distance(a: AtomSpec, b: AtomSpec): Float {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val dz = b.z - a.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    /**
     * Computes unit quaternion rotating +Y axis (cylinder default axis) onto unit vector `dir`.
     */
    fun quatFromUpToVector(dx: Float, dy: Float, dz: Float): Quatf {
        val len = sqrt(dx * dx + dy * dy + dz * dz)
        if (len < 1e-6f) return Quatf(0f, 0f, 0f, 1f)
        val nx = dx / len
        val ny = dy / len
        val nz = dz / len

        // Dot product with (0, 1, 0) is simply ny
        if (ny > 0.9999f) return Quatf(0f, 0f, 0f, 1f)
        if (ny < -0.9999f) return Quatf(1f, 0f, 0f, 0f)

        // Cross product (0, 1, 0) x (nx, ny, nz) = (nz, 0, -nx)
        val cx = nz
        val cy = 0f
        val cz = -nx
        val w = 1f + ny
        val qLen = sqrt(cx * cx + cy * cy + cz * cz + w * w)
        return Quatf(cx / qLen, cy / qLen, cz / qLen, w / qLen)
    }
}
