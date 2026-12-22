LowSpec - starter Fabric 1.16.5 mod (Java 8, no OpenGL changes)

HOW TO BUILD
1. Download the official Fabric example mod template (fabricmc.net/develop/template).
   Pick Minecraft 1.16.5, yarn mappings 1.16.5+build.10.
2. Delete the template's example code and mixins.
3. Copy this zip's src/ folder over the template's src/ folder.
4. Run:  gradlew build     (needs a JDK; set source/target compatibility to 8)
5. Put build/libs/lowspec-0.6.0.jar in your mods folder with Fabric Loader + Fabric API.

NOT TESTED: written without a compiler. If the build or game errors,
send me the error text and I'll fix it.

CONFIG
After the first launch, edit .minecraft/config/lowspec.properties
(all options are listed in the file), then restart.

JVM ARGUMENTS (Minecraft launcher > Installations > More options > JVM arguments)
Helps stutter on Java 8 with a 4 GB+ PC. Replace the whole line with:
-Xmx2G -Xms1G -XX:+UseG1GC -XX:MaxGCPauseMillis=50 -XX:+UnlockExperimentalVMOptions -XX:G1NewSizePercent=20 -XX:G1ReservePercent=20

IN-GAME
Options > Video Settings now opens the LowSpec screen. "Vanilla Screen..." opens the original (mipmaps, fullscreen).
"LowSpec >" has the extra options and a one-click Bamboo/Jungle preset.
The log line "[LowSpec] GL renderer ... GL version" shows what your GPU reports.
