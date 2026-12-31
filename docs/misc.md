# Configuring Debug Journal colors

---
If you want to change the colors of machine states, you can do it in `assets/mipp/journal_palette.json`:
```json
{
  "tick_crafting":      "FF1FD056",
  "working":            "FF289930",
  "low_energy":         "FF9ED85B",
  "overdriving_idle":   "FFE67B0F",
  "redstone":           "FF870808",
  "multiple_recipes":   "FFAF60C8",
  "no_energy":          "FFCC3824",
  "no_inputs":          "FFCE203A",
  "output_full":        "FFDEBC01",
  "condition":          "FFD05310",
  "no_recipe":          "FF9CA3AA",
  "invalid_shape":      "FFCA0A87",
  "energy_output_full": "FFD99842",
  "producing_energy":   "FF10B56C",
  "no_data":            "FF5F616B"
}
```
The following formats are supported: `RRGGBB`, `#RRGGBB`, `0xRRGGBB`, `AARRGGBB`, `#AARRGGBB`, `0xAARRGGBB`.


# Toolbox item ticking

---
Your item needs to tick (similar to the Steam Mining Drill from MI) inside a toolbox? add it to the `#mipp:toolbox_ticking` tag. 