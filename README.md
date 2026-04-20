# Kitchen Roast

Kitchen Roast is a RuneLite external plugin that plays a random local WAV file when you burn food while cooking.

The plugin does not include audio clips. Add your own `.wav` files to:

`%USERPROFILE%\.runelite\kitchen-roast\sounds`

## Features

- Detects burned-food game messages while cooking
- Plays a random local `.wav` clip
- Sidebar tab with `Open sounds folder` and `Test random sound`
- Config for enable/disable, volume, cooldown, trigger chance, and empty-folder warning

## Audio

Kitchen Roast ships without any bundled audio. Supply your own local `.wav` files in the sounds folder above.

Use the Kitchen Roast sidebar tab to open the sounds folder or test a random sound.

## Run locally

```powershell
.\gradlew.bat run
```

Gradle will provision a compatible JDK automatically if one is not already available.
