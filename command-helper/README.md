# Command Helper (client-side, Minecraft 26.3, Fabric)

Adds a **Command Helper** button to the chat screen and to command block /
command block minecart screens. Click it, pick a template, and the command is
typed in for you. The part you need to change (the dialogue text, an item name,
coordinates...) is already selected - just start typing.

- Client-only. Adds no commands, blocks, items or data.
- Everything it inserts is plain vanilla command text, so your map works for
  players who do NOT have the mod.
- Chat gets a leading `/`; command blocks don't.

## Your own templates
Create `config/commandhelper_templates.json` in your Minecraft folder. Same
format as `src/main/resources/assets/commandhelper/templates.json`: a list of
categories, each with entries of `label`, `command`, optional `note`. Wrap the
part to pre-select in `<<` and `>>`.

## Building the .jar without installing anything
1. Make a free GitHub account, create a new repository, and upload everything in this folder (keep the `.github` folder).
2. Open the repo's **Actions** tab, choose **Build mod**, press **Run workflow**.
3. When it finishes, open the run and download **command-helper-jar** (a zip with the .jar inside).
4. Put the .jar in your `mods` folder (Fabric loader 0.19.5+, Minecraft 26.3).
