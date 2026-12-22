package com.apexspatial.chemlabxr.content

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import com.apexspatial.chemlabxr.model.ElementType
import com.apexspatial.chemlabxr.model.MoleculeCatalog
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.core.ecs.DirectionalLightComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.PointLightComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Quat
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

private class ChemSceneRig(
    val moleculeRoot: Entity,
    val moleculeGroups: List<Entity>,
    val bondGroups: List<Entity>,
    val atomNodesPerMolecule: List<List<Pair<Entity, ElementType>>>,
    val basePositionsPerMolecule: List<List<Vector3>>
)

private fun hexColor4(hex: Long, alpha: Float = 1f): Color4 = Color4(
    ((hex shr 16) and 0xFF) / 255f,
    ((hex shr 8) and 0xFF) / 255f,
    (hex and 0xFF) / 255f,
    alpha
)

@Composable
fun HomeVolume() {
    var selectedMolIdx by remember { mutableIntStateOf(0) } // Starts on Caffeine!
    var spaceFilling by remember { mutableStateOf(false) }
    var temperatureK by remember { mutableIntStateOf(300) }
    var autoSpin by remember { mutableStateOf(true) }
    var showGuide by remember { mutableStateOf(false) }
    var yawRad by remember { mutableFloatStateOf(0.25f) }
    var vibTime by remember { mutableFloatStateOf(0f) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var quizScore by remember { mutableIntStateOf(0) }
    var rig by remember { mutableStateOf<ChemSceneRig?>(null) }
    var lastModeSig by remember { mutableStateOf("") }

    val activeMolecule = MoleculeCatalog.MOLECULES[selectedMolIdx]

    LaunchedEffect(autoSpin, temperatureK) {
        while (true) {
            delay(33L)
            if (autoSpin) {
                yawRad = ((yawRad + 0.018f) % (2.0 * PI).toFloat())
            }
            if (temperatureK > 0) {
                vibTime += 0.16f * (temperatureK / 300f)
            }
        }
    }

    SpatialView(
        Modifier.fillMaxSize(),
        { _, _ ->
            val currentRig = rig ?: return@SpatialView

            // Rotate active 3D molecule smoothly in mixed reality
            currentRig.moleculeRoot.components.set(
                TransformComponent(
                    position = Vector3(0f, -0.02f, 0.04f),
                    rotation = EulerAngles(0.22f, yawRad, 0.08f),
                    scale = Vector3(0.86f, 0.86f, 0.86f)
                )
            )

            // Toggle visibility & Ball-and-Stick vs Space-Filling mode only when changed
            val sig = "$selectedMolIdx:$spaceFilling"
            if (sig != lastModeSig) {
                lastModeSig = sig
                currentRig.moleculeGroups.forEachIndexed { idx, group ->
                    val vis = if (idx == selectedMolIdx) 1f else 0.0001f
                    group.components.set(
                        TransformComponent(
                            position = Vector3(0f, 0f, 0f),
                            rotation = EulerAngles(0f, 0f, 0f),
                            scale = Vector3(vis, vis, vis)
                        )
                    )
                }
                val activeAtoms = currentRig.atomNodesPerMolecule[selectedMolIdx]
                val activeBase = currentRig.basePositionsPerMolecule[selectedMolIdx]
                activeAtoms.forEachIndexed { aIdx, (atomEntity, elem) ->
                    val scaleFactor = if (spaceFilling) (elem.vdwRadiusM / elem.covalentRadiusM) else 1f
                    atomEntity.components.set(
                        TransformComponent(
                            position = activeBase[aIdx],
                            rotation = EulerAngles(0f, 0f, 0f),
                            scale = Vector3(scaleFactor, scaleFactor, scaleFactor)
                        )
                    )
                }
                val bondVis = if (spaceFilling) 0.0001f else 1f
                currentRig.bondGroups[selectedMolIdx].components.set(
                    TransformComponent(
                        position = Vector3(0f, 0f, 0f),
                        rotation = EulerAngles(0f, 0f, 0f),
                        scale = Vector3(bondVis, bondVis, bondVis)
                    )
                )
            }

            // Apply live 3D thermal kinetic vibration when T > 0K
            if (temperatureK > 0) {
                val amp = 0.0045f * (temperatureK / 300f)
                val activeAtoms = currentRig.atomNodesPerMolecule[selectedMolIdx]
                val activeBase = currentRig.basePositionsPerMolecule[selectedMolIdx]
                activeAtoms.forEachIndexed { aIdx, (atomEntity, elem) ->
                    val scaleFactor = if (spaceFilling) (elem.vdwRadiusM / elem.covalentRadiusM) else 1f
                    val base = activeBase[aIdx]
                    val dx = sin((vibTime + aIdx * 1.7f).toDouble()).toFloat() * amp
                    val dy = sin((vibTime * 1.3f + aIdx * 2.3f).toDouble()).toFloat() * amp
                    val dz = sin((vibTime * 0.9f + aIdx * 3.1f).toDouble()).toFloat() * amp
                    atomEntity.components.set(
                        TransformComponent(
                            position = Vector3(base.x + dx, base.y + dy, base.z + dz),
                            rotation = EulerAngles(0f, 0f, 0f),
                            scale = Vector3(scaleFactor, scaleFactor, scaleFactor)
                        )
                    )
                }
            }
        },
        {
            AttachmentPanel(
                id = "header_panel",
                size = IntSize(1340, 210),
                alignment = AttachmentPanelComponent.Alignment.CENTER
            ) {
                ChemHeaderPanel(
                    molecule = activeMolecule,
                    spaceFilling = spaceFilling,
                    temperatureK = temperatureK,
                    quizScore = quizScore,
                    showGuide = showGuide,
                    onToggleGuide = { showGuide = !showGuide }
                )
            }

            AttachmentPanel(
                id = "catalog_panel",
                size = IntSize(650, 1140),
                alignment = AttachmentPanelComponent.Alignment.CENTER
            ) {
                MoleculeCatalogLeftPanel(
                    selectedIndex = selectedMolIdx,
                    spaceFilling = spaceFilling,
                    temperatureK = temperatureK,
                    autoSpin = autoSpin,
                    onSelectMolecule = { idx ->
                        selectedMolIdx = idx
                        selectedAnswer = null
                    },
                    onSetSpaceFilling = { sf -> spaceFilling = sf },
                    onSelectTemp = { k -> temperatureK = k },
                    onToggleSpin = { autoSpin = !autoSpin },
                    onRotateStep = { delta ->
                        autoSpin = false
                        yawRad = ((yawRad + delta) % (2.0 * PI).toFloat())
                    }
                )
            }

            AttachmentPanel(
                id = "inspector_panel",
                size = IntSize(670, 1080),
                alignment = AttachmentPanelComponent.Alignment.CENTER
            ) {
                ChemistryInspectorRightPanel(
                    molecule = activeMolecule,
                    selectedAnswer = selectedAnswer,
                    onSelectAnswer = { idx ->
                        if (selectedAnswer == null && idx == activeMolecule.quiz.correctIndex) {
                            quizScore += 1
                        }
                        selectedAnswer = idx
                    }
                )
            }
        }
    ) { content, attachments ->
        // Studio Key Light + Rim Light for glossy CPK molecular spheres
        val keyLight = Entity().apply {
            components.set(DirectionalLightComponent(Color4(1f, 0.99f, 0.96f, 1f), 2.5f))
            components.set(
                TransformComponent(
                    position = Vector3(1.0f, 1.0f, 1.2f),
                    rotation = EulerAngles(-0.6f, 0.5f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
        }
        content.addEntity(keyLight)

        val fillLight = Entity().apply {
            components.set(PointLightComponent(Color4(0.35f, 0.82f, 1.0f, 1f), 1.8f, 3.0f))
            components.set(
                TransformComponent(
                    position = Vector3(-0.7f, 0.3f, 0.7f),
                    rotation = EulerAngles(0f, 0f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
        }
        content.addEntity(fillLight)

        // Build shared glossy CPK PBR materials per element + metallic bond material
        val elemMeshes = ElementType.entries.associateWith { MeshResource.createSphere(it.covalentRadiusM) }
        val elemMaterials = ElementType.entries.associateWith { elem ->
            PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(hexColor4(elem.cpkColorHex, 1f))
                setRoughness(0.24f)
                setMetallic(if (elem == ElementType.C) 0.35f else 0.12f)
            }
        }
        val singleBondBead = MeshResource.createSphere(0.0115f)
        val doubleBondBead = MeshResource.createSphere(0.009f)
        val singleBondMat = PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
            setBaseColor(Color4(0.78f, 0.84f, 0.92f, 1f))
            setRoughness(0.24f)
            setMetallic(0.68f)
        }
        val doubleBondMat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
            setBaseColor(Color4(0.22f, 0.80f, 0.98f, 1f))
        }

        val moleculeRoot = Entity().apply {
            setName("molecule_root")
            components.set(
                TransformComponent(
                    position = Vector3(0f, -0.02f, 0.04f),
                    rotation = EulerAngles(0.22f, 0.25f, 0.08f),
                    scale = Vector3(0.86f, 0.86f, 0.86f)
                )
            )
        }

        val groups = mutableListOf<Entity>()
        val bondGroupsAll = mutableListOf<Entity>()
        val atomNodesAll = mutableListOf<List<Pair<Entity, ElementType>>>()
        val basePosAll = mutableListOf<List<Vector3>>()

        MoleculeCatalog.MOLECULES.forEachIndexed { mIdx, mol ->
            val group = Entity().apply {
                setName("mol_${mol.id}")
                val vis = if (mIdx == 0) 1f else 0.0001f
                components.set(
                    TransformComponent(
                        position = Vector3(0f, 0f, 0f),
                        rotation = EulerAngles(0f, 0f, 0f),
                        scale = Vector3(vis, vis, vis)
                    )
                )
                setParent(moleculeRoot)
            }

            val atomList = mutableListOf<Pair<Entity, ElementType>>()
            val baseList = mutableListOf<Vector3>()
            mol.atoms.forEach { atom ->
                val pos = Vector3(atom.x, atom.y, atom.z)
                val atomEnt = ModelEntity(elemMeshes[atom.element]!!, elemMaterials[atom.element]!!).apply {
                    components.set(
                        TransformComponent(
                            position = pos,
                            rotation = EulerAngles(0f, 0f, 0f),
                            scale = Vector3(1f, 1f, 1f)
                        )
                    )
                    setParent(group)
                }
                atomList.add(atomEnt to atom.element)
                baseList.add(pos)
            }

            val bondGroup = Entity().apply {
                setName("bonds_${mol.id}")
                components.set(
                    TransformComponent(
                        position = Vector3(0f, 0f, 0f),
                        rotation = EulerAngles(0f, 0f, 0f),
                        scale = Vector3(1f, 1f, 1f)
                    )
                )
                setParent(group)
            }

            mol.bonds.forEach { bond ->
                val a = mol.atoms[bond.fromIdx]
                val b = mol.atoms[bond.toIdx]
                val steps = 8
                if (bond.order == 2) {
                    // Twin parallel glowing cyan rods for double covalent bonds
                    val offsets = listOf(-0.012f, 0.012f)
                    offsets.forEach { oz ->
                        for (s in 1 until steps) {
                            val t = s.toFloat() / steps.toFloat()
                            val px = a.x + (b.x - a.x) * t
                            val py = a.y + (b.y - a.y) * t
                            val pz = a.z + (b.z - a.z) * t + oz
                            ModelEntity(doubleBondBead, doubleBondMat).apply {
                                components.set(
                                    TransformComponent(
                                        position = Vector3(px, py, pz),
                                        rotation = EulerAngles(0f, 0f, 0f),
                                        scale = Vector3(1f, 1f, 1f)
                                    )
                                )
                                setParent(bondGroup)
                            }
                        }
                    }
                } else {
                    for (s in 1 until steps) {
                        val t = s.toFloat() / steps.toFloat()
                        val px = a.x + (b.x - a.x) * t
                        val py = a.y + (b.y - a.y) * t
                        val pz = a.z + (b.z - a.z) * t
                        ModelEntity(singleBondBead, singleBondMat).apply {
                            components.set(
                                TransformComponent(
                                    position = Vector3(px, py, pz),
                                    rotation = EulerAngles(0f, 0f, 0f),
                                    scale = Vector3(1f, 1f, 1f)
                                )
                            )
                            setParent(bondGroup)
                        }
                    }
                }
            }

            groups.add(group)
            bondGroupsAll.add(bondGroup)
            atomNodesAll.add(atomList)
            basePosAll.add(baseList)
        }
        content.addEntity(moleculeRoot)

        // Position curved 3-panel spatial laboratory cockpit
        attachments.entity("header_panel")?.let { header ->
            header.components.set(
                TransformComponent(
                    position = Vector3(0f, 0.42f, 0.02f),
                    rotation = EulerAngles(0.06f, 0f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
            content.addEntity(header)
        }
        attachments.entity("catalog_panel")?.let { left ->
            left.components.set(
                TransformComponent(
                    position = Vector3(-0.56f, -0.03f, 0.12f),
                    rotation = EulerAngles(0f, 0.24f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
            content.addEntity(left)
        }
        attachments.entity("inspector_panel")?.let { right ->
            right.components.set(
                TransformComponent(
                    position = Vector3(0.56f, -0.03f, 0.12f),
                    rotation = EulerAngles(0f, -0.24f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
            content.addEntity(right)
        }

        rig = ChemSceneRig(
            moleculeRoot = moleculeRoot,
            moleculeGroups = groups,
            bondGroups = bondGroupsAll,
            atomNodesPerMolecule = atomNodesAll,
            basePositionsPerMolecule = basePosAll
        )
    }
}
