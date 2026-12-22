package com.apexspatial.chemlabxr

import com.apexspatial.chemlabxr.model.MoleculeCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class MoleculeCatalogTest {

    @Test
    fun waterAndBenzeneMolarMassesAreAccurate() {
        val water = MoleculeCatalog.MOLECULES.first { it.id == "water" }
        val benzene = MoleculeCatalog.MOLECULES.first { it.id == "benzene" }
        assertEquals(18.015, water.molarMassGPerMol, 0.02)
        assertEquals(78.114, benzene.molarMassGPerMol, 0.05)
    }

    @Test
    fun allBondsReferenceValidAtomsWithPositiveLength() {
        for (mol in MoleculeCatalog.MOLECULES) {
            assertTrue("Molecule ${mol.id} has bonds", mol.bonds.isNotEmpty())
            for (bond in mol.bonds) {
                assertTrue(bond.fromIdx in mol.atoms.indices)
                assertTrue(bond.toIdx in mol.atoms.indices)
                val len = MoleculeCatalog.distance(mol.atoms[bond.fromIdx], mol.atoms[bond.toIdx])
                assertTrue("Bond length > 0 in ${mol.id}", len > 0.02f)
            }
        }
    }

    @Test
    fun bondOrientationQuaternionIsNormalized() {
        val q = MoleculeCatalog.quatFromUpToVector(0.3f, -0.4f, 0.5f)
        val norm = sqrt(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w)
        assertEquals(1.0f, norm, 0.0005f)
    }
}
