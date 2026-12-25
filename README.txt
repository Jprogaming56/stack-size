Stack Sizes (Forge 1.19.2). This is source code; build it into a jar first.

Build on your PC (needs Java 17 JDK)
  1. Download the Forge 1.19.2 MDK from files.minecraftforge.net and unzip it.
  2. Delete its src folder, then copy this src folder and build.gradle into it.
  3. In that folder run:  gradlew build     (Mac/Linux: ./gradlew build)
  4. Put build/libs/stacksizes-1.19.2-1.2.0.jar in your mods folder.

Or build on GitHub
  Upload these files (including the .github folder) to a new repository,
  open the Actions tab, and download the stacksizes-jar result.

Config
  Run the game once, then edit config/stacksizes-common.toml.
