package com.apexspatial.chemlabxr.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apexspatial.chemlabxr.model.MoleculeCatalog
import com.apexspatial.chemlabxr.model.MoleculeDef
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.material.backgroundMaterial
import com.pico.spatial.ui.platform.Material
import java.util.Locale

private val PanelBg = Color(0xDC080D16)
private val CardBg = Color(0xCC111927)
private val CardActiveBg = Color(0xE618283E)
private val BorderSubtle = Color(0x33FFFFFF)
private val Cyan = Color(0xFF38BDF8)
private val Emerald = Color(0xFF2CE59B)
private val Amber = Color(0xFFF59E0B)
private val Rose = Color(0xFFF43F5E)
private val TextMain = Color(0xFFF1F5F9)
private val TextMuted = Color(0xFF94A3B8)

@Composable
fun ChemHeaderPanel(
    molecule: MoleculeDef,
    spaceFilling: Boolean,
    temperatureK: Int,
    quizScore: Int,
    showGuide: Boolean,
    onToggleGuide: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .backgroundMaterial(true, Material.Regular)
            .background(PanelBg)
            .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x2E2CE59B))
                        .border(1.dp, Emerald, RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(text = "PICO SPATIAL", color = Emerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "CHEMLAB XR · 3D MOLECULAR STUDIO",
                        color = TextMain,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${molecule.name} (${molecule.formula}) · ${if (spaceFilling) "Van der Waals" else "Ball & Stick"} · ${temperatureK} K · Quiz Score: $quizScore",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .semantics { contentDescription = "Lab Guide" }
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (showGuide) Color(0x3338BDF8) else CardBg)
                    .border(1.dp, if (showGuide) Cyan else BorderSubtle, RoundedCornerShape(10.dp))
                    .clickable { onToggleGuide() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (showGuide) "Hide Guide" else "Lab Guide",
                    color = if (showGuide) Cyan else TextMain,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (showGuide) {
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = "1) Pick any 3D molecule on the left  ·  2) Switch Ball-and-Stick vs Space-Filling & heat thermal vibration (0K–900K)  ·  3) Answer the 3D geometry quiz on the right.",
                color = Cyan,
                fontSize = 11.5.sp
            )
        }
    }
}

@Composable
fun MoleculeCatalogLeftPanel(
    selectedIndex: Int,
    spaceFilling: Boolean,
    temperatureK: Int,
    autoSpin: Boolean,
    onSelectMolecule: (Int) -> Unit,
    onSetSpaceFilling: (Boolean) -> Unit,
    onSelectTemp: (Int) -> Unit,
    onToggleSpin: () -> Unit,
    onRotateStep: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .backgroundMaterial(true, Material.Regular)
            .background(PanelBg)
            .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = "01 · MOLECULE LIBRARY", color = Emerald, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "3D Molecular Structures", color = TextMain, fontSize = 16.5.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))

            MoleculeCatalog.MOLECULES.forEachIndexed { idx, mol ->
                val selected = idx == selectedIndex
                val accent = Color(mol.accentHex)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.5.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) CardActiveBg else CardBg)
                        .border(1.dp, if (selected) accent else BorderSubtle, RoundedCornerShape(10.dp))
                        .clickable { onSelectMolecule(idx) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "${mol.name}  ${mol.formula}", color = TextMain, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(text = "${mol.geometry} · ${mol.bondAngle}", color = TextMuted, fontSize = 10.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(accent.copy(alpha = 0.2f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(text = mol.category, color = accent, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Column {
            Text(text = "02 · RENDER & THERMAL LAB", color = Cyan, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(5.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModePill(
                    text = "Ball & Stick",
                    active = !spaceFilling,
                    accent = Cyan,
                    modifier = Modifier.weight(1f),
                    onClick = { onSetSpaceFilling(false) }
                )
                ModePill(
                    text = "Space-Filling",
                    active = spaceFilling,
                    accent = Emerald,
                    modifier = Modifier.weight(1f),
                    onClick = { onSetSpaceFilling(true) }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "Thermal Vibration (Kinetic Energy)", color = TextMuted, fontSize = 10.5.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0 to "0K", 300 to "300K", 600 to "600K", 900 to "900K").forEach { (k, lbl) ->
                    val active = temperatureK == k
                    val c = if (k >= 600) Amber else Cyan
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) c.copy(alpha = 0.24f) else CardBg)
                            .border(1.dp, if (active) c else BorderSubtle, RoundedCornerShape(9.dp))
                            .clickable { onSelectTemp(k) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = lbl, color = if (active) c else TextMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ModePill(
                    text = if (autoSpin) "Pause Spin" else "Auto Spin",
                    active = autoSpin,
                    accent = Emerald,
                    modifier = Modifier.weight(1.2f),
                    onClick = onToggleSpin
                )
                ModePill(
                    text = "Rotate 45°",
                    active = false,
                    accent = Cyan,
                    modifier = Modifier.weight(1f),
                    onClick = { onRotateStep(0.785f) }
                )
            }
        }
    }
}

@Composable
fun ChemistryInspectorRightPanel(
    molecule: MoleculeDef,
    selectedAnswer: Int?,
    onSelectAnswer: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .backgroundMaterial(true, Material.Regular)
            .background(PanelBg)
            .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = "03 · QUANTUM & BOND INSPECTOR", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = "${molecule.name} (${molecule.formula})", color = TextMain, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(text = molecule.summary, color = TextMuted, fontSize = 11.5.sp)

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpecTile("BOND ANGLE", molecule.bondAngle, Emerald, Modifier.weight(1f))
                SpecTile("MOLAR MASS", String.format(Locale.US, "%.2f g/mol", molecule.molarMassGPerMol), Cyan, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpecTile("HYBRIDIZATION", molecule.hybridization, Amber, Modifier.weight(1f))
                SpecTile("DIPOLE MOMENT", molecule.dipoleDebye, TextMain, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardBg)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(text = "CPK ATOM LEGEND · ${molecule.atomCountsText}", color = TextMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Gray = Carbon  ·  Red = Oxygen  ·  Blue = Nitrogen  ·  White = Hydrogen", color = TextMain, fontSize = 11.sp)
            }
        }

        Column {
            Text(text = "04 · INTERACTIVE 3D LAB QUIZ", color = Amber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(5.dp))
            Text(text = molecule.quiz.prompt, color = TextMain, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(7.dp))

            molecule.quiz.options.forEachIndexed { idx, opt ->
                val isPicked = selectedAnswer == idx
                val isCorrect = idx == molecule.quiz.correctIndex
                val borderColor = when {
                    selectedAnswer == null -> BorderSubtle
                    isPicked && isCorrect -> Emerald
                    isPicked && !isCorrect -> Rose
                    isCorrect -> Emerald
                    else -> BorderSubtle
                }
                val bgColor = when {
                    selectedAnswer == null -> CardBg
                    isPicked && isCorrect -> Color(0x332CE59B)
                    isPicked && !isCorrect -> Color(0x33F43F5E)
                    else -> CardBg
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .semantics { contentDescription = "Quiz Option ${idx + 1}: $opt" }
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                        .clickable { onSelectAnswer(idx) }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(text = opt, color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            if (selectedAnswer != null) {
                Spacer(modifier = Modifier.height(6.dp))
                val right = selectedAnswer == molecule.quiz.correctIndex
                Text(
                    text = (if (right) "Correct! " else "Review: ") + molecule.quiz.explanation,
                    color = if (right) Emerald else Amber,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun ModePill(
    text: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .semantics { contentDescription = text }
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) accent else CardBg)
            .border(1.dp, accent, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 9.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (active) Color(0xFF061017) else TextMain,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SpecTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(CardBg)
            .border(1.dp, BorderSubtle, RoundedCornerShape(11.dp))
            .padding(10.dp)
    ) {
        Text(text = label, color = TextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = accent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
    }
}
