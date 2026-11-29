# Nova GUI (Fabric, Minecraft 1.21.4)

Dark ClickGUI: left sidebar with categories, two columns of animated module cards,
right-click a card to expand its settings (switch / slider / mode).

## Build
1. Install JDK 21 and Gradle 8.12+ (or just open the folder in IntelliJ IDEA - it imports Gradle projects).
2. In this folder run once:  `gradle wrapper --gradle-version 8.12`
3. Then:  `./gradlew build`   (Windows: `gradlew.bat build`)
4. Jar: `build/libs/novagui-1.0.0.jar` (not the -sources one). Put it in `.minecraft/mods`
   together with Fabric Loader 0.16+ and Fabric API for 1.21.4.

## Use
- Right Shift - open / close (rebind in Controls).
- Left click a card - toggle. Right click - expand settings.
- Mouse wheel - scroll. Drag slider to change numbers.

## Notes
- Modules in `ModuleManager` are placeholders (they only hold state). Read `module.enabled`
  and the setting values from your own code to give them behaviour.
- Colours: `Theme.java`. Size: constants at the top of `ClickGuiScreen.java`.
- Rounded corners are drawn with plain fills (no shader), so they are not anti-aliased.
- Other MC versions: change versions in `gradle.properties`. From 1.21.9 the Screen input
  methods (mouseClicked/keyPressed) take Click/KeyInput objects and must be adapted.
