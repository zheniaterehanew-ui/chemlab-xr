# ChemLab XR — Native PICO OS 6 Volumetric 3D Molecular & Thermal Chemistry Studio

**Competition:** Build with AI — PICO Space Program (Devpost)  
**Tracks:** Best Android Track Submission (Native Spatial SDK, Kotlin) + Best Use of Agentic Workflow (`@picoxr/pico-cli` + Google Antigravity)  
**License:** MIT (`LICENSE`)

![ChemLab XR Floating 3D Caffeine Molecule in PICO OS 6](demo/chemlab_hero.png)

---

## Overview

**ChemLab XR** transforms any physical room into a volumetric **3D Molecular Chemistry Laboratory** on PICO OS 6. Instead of squinting at flat 2D textbook bond diagrams, learners and researchers inspect floating **CPK-colored 3D PBR molecules**, switch instantaneously between **Ball-and-Stick** and **Van der Waals Space-Filling** models, excite real-time **3D thermal kinetic vibrations (`0 K` – `900 K`)**, and test their spatial geometry intuition with a built-in **Interactive 3D Lab Quiz**.

| Van der Waals Space-Filling & Thermal Lab | 6DoF Volumetric 3D Crystal Lattice Parallax |
| :---: | :---: |
| ![Space-Filling Mode](demo/chemlab_vdw.png) | ![Diamond Lattice 3D Parallax](demo/chemlab_parallax.png) |

---

## Key Spatial Features

- **6 Authentic 3D Molecular Structures (`MoleculeCatalog.kt`):**
  - **Caffeine ($\text{C}_8\text{H}_{10}\text{N}_4\text{O}_2$):** Fused bicyclic xanthine core with twin glowing double covalent bonds, 4 Nitrogens, 2 carbonyl Oxygens, and 3 methyl groups.
  - **Benzene ($\text{C}_6\text{H}_6$):** Planar hexagonal $sp^2$ aromatic ring with $120.0^\circ$ bond angles and alternating double bonds.
  - **Diamond Lattice ($\text{C}_{14}$):** True 3D tetrahedral $sp^3$ crystal network ($109.5^\circ$ angles in all 3 axes).
  - **Ethanol ($\text{C}_2\text{H}_5\text{OH}$)**, **Methane ($\text{CH}_4$)**, and **Water ($\text{H}_2\text{O}$, $104.5^\circ$ bent lone-pair geometry)**.
- **True 3D Volumetric Covalent Bonds (`HomeVolume.kt`):** Every single metallic covalent bond and twin glowing cyan double bond is interpolated in 3D between exact atomic coordinates, with instant group toggling between Ball-and-Stick and Van der Waals Space-Filling modes.
- **Live Render & Thermal Modes:** Toggle **Ball & Stick** $\leftrightarrow$ **Van der Waals Space-Filling** radii, step temperature (`0K` frozen → `300K` → `600K` → `900K` kinetic oscillation), toggle **Auto Spin** or step `45°` rotations.
- **Curved 3-Panel Spatial Cockpit (`ChemLabPanels.kt`):** Glassmorphic PICO `Material.Regular` `AttachmentPanel`s (`header_panel`, `catalog_panel`, `inspector_panel`) with full spatial accessibility semantics (`contentDescription`) verified live via `pico-cli interact`.

---

## Testing Instructions for Judges
1. Download **`ChemLabXR-v1.0.apk`** from GitHub Releases (or build via `./gradlew testDebugUnitTest assembleDebug`).
2. Install & launch on PICO OS 6 Emulator or headset:
   ```bash
   pico-cli app install ChemLabXR-v1.0.apk --replace
   pico-cli app launch com.apexspatial.chemlabxr
   ```
3. Switch between **Caffeine**, **Benzene**, and **Diamond Lattice** on the left wing, toggle **Space-Filling** and **900K** thermal vibration, and answer the 3D geometry quiz on the right wing!
