# Altar Progress

A client-side Minecraft mod that shows a progress bar for [Blood Magic](https://www.curseforge.com/minecraft/mc-mods/blood-magic)'s Blood Altar while you look at it.

![Preview of the bar](preview.png)

- Shows what's in the altar, what it's turning into, LP progress and time left
- Counts the whole stack, and starts again when a slate moves on to the next tier
- Turns red and shows how much more LP is needed if the altar can't finish
- Works for any altar recipe and reads the costs from the game, so modpack changes are picked up
- No sigil needed, and servers don't need the mod installed

## Moving the bar

Type `/altarbar`, drag the bar, click **Apply** to save and lock it, then **OK** to close.

## Requirements

Minecraft 1.20.1, Forge 47+, Blood Magic 3.3+. Made for the Project Infinity 0.1 modpack.

## Building

Run `gradlew build` with Java 17. The jar ends up in `build/libs`.

## Licence

MIT. Made by dragon87tamer. Blood Magic is by WayofTime and isn't included here.
