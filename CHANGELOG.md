# Changelog

## [0.2.4-beta]

### Changed
- Removed Blockbench metadata-based texture offsets. Texture movement is now calculated automatically from model face UV data, eliminating manual per-block offset metadata.
- Simplified block model metadata by removing obsolete texture-movement rules.


## [0.2.3-beta]

### Added
- Added shapeless crafting recipes for all Copycat blocks, including the vertical gearbox variants. Create: Connected recipes are generated only when that mod is installed.
- Added the Copycat Depot block.
- Added optional compatibility with Create: Connected.
  - Added four Create: Connected blocks, available when Create: Connected is installed:
    - Inverted Clutch
    - Inverted Gearshift
    - Parallel Gearbox
    - Six-Way Gearbox

### Changed
- Updated several block models to improve their visual appearance.

### Fixed
- Fixed the issue where the "Hide Indicators" setting was reset when using a wrench.
