Methodologist Template Project
==============================
This project is a template for creating a V-SUM with IO and HVAC domain models.

## Build

```bash
mvn clean verify
```

## Project Structure

### Model
Contains two EMF models in ecore format:
- **io.ecore** - IO automation system model (AutomationSystem, FireDamper, Sensor, Actuator, etc.)
- **hvac.ecore** - HVAC system model (AirSystem, Room, Duct, FireDamper, Position, Size, etc.)

### Consistency
Contains reactions for model synchronization:
- **io2hvacReactions.reactions** - Synchronizes IO model changes to HVAC model
  - Creates AirSystem when AutomationSystem is inserted
  - Creates HVAC FireDamper when IO FireDamper is inserted
  - Supports symbolic execution with domain constraints for position validation

### ViewType
Contains view type definitions for creating views of the VSUM.

### Vsum
Contains VSUM usage examples and tests:
- **Test.java** - FireDamper insertion with position parameters
- **VSUMRunner.java** - Simple runner for VSUM operations
- **VSUMExampleTest.java** - Unit tests for VSUM functionality

## Symbolic Execution Support

The reactions file includes domain constraint annotations for Galette/CoCoPath:

```
// Process user choice with symbolic execution
// X-axis domain: x >= 0 AND x <= roomSize.length AND x >= ductPos.x AND x <= (ductPos.x + ductSize.length)
// Y-axis domain: y >= 0 AND y <= roomSize.width AND y >= ductPos.y AND y <= (ductPos.y + ductSize.width)
// Z-axis domain: z >= 0 AND z <= roomSize.height AND z >= ductPos.z AND z <= (ductPos.z + ductSize.height)
```

## Useful Links
- [Maven Build Parent](https://github.com/vitruv-tools/Maven-Build-Parent/blob/main/readme.md)
- [EMF Template](https://github.com/vitruv-tools/EMF-Template/blob/main/readme.md)
