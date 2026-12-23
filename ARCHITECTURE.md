# ChemLab XR — Spatial Molecular Architecture

## 3D Geometry & Rendering Decisions (PICO Spatial SDK 6.3.4)
- **Atomic & Bond Representation:** Uses calibrated `MeshResource.createSphere` atoms (CPK color palette) paired with 3D-interpolated sphere-bead bond chains rather than raw procedural cylinders, preventing viewport triangle clipping across wide viewing angles in PICO OS 6.3.1.
- **Thermal Kinetic Simulation:** Molecular vibration amplitude scales smoothly with temperature (`100 K – 900 K`) while pacing spatial transform updates cleanly to keep compositor frame times rock-solid.
- **Spatial Controls:** Side-mounted Compose `AttachmentPanel` (`1140 px` height) provides instant switching between H2O, CH4, CO2, NH3, and Benzene with Van der Waals vs. Ball-and-Stick views.

## Pure-Kotlin Verification
All molecular geometry coordinates, bond lengths, VSEPR bond angles, and thermal energy calculations live in pure Kotlin modules covered by automated JUnit tests.
