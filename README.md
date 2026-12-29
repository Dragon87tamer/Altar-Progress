# Altar Progress

A client-side Minecraft mod that shows a progress bar for [Blood Magic](https://www.curseforge.com/minecraft/mc-mods/blood-magic)'s Blood Altar while you look at it.

![Preview of the bar](preview.png)

- Shows what's in the altar, what it's turning into, LP progress and time left
- Counts the whole stack, and starts again when a slate moves on to the next tier
- Turns red and shows how much more LP is needed if the altar can't finish
- Works for any altar recipe and reads the costs from the game, so modpack changes are picked up
- Can be pinned to your screen, so you can keep an eye on it from anywhere
- No sigil needed, and servers don't need the mod installed

## Pinning an altar

Look at an altar and press **Alt+P** to pin it in a small box on your screen. Press it again to unpin. You can change the key in Options > Controls > Altar Progress.

The box stays up when you walk away or change dimension. A `~` means the numbers are estimated, because the altar is out of range.

## Moving the bar and the pinned box

Type `/altarbar`, drag either one, click **Apply** to save and lock them, then **OK** to close.

## Requirements

Minecraft 1.20.1, Forge 47+, Blood Magic 3.3+.

## Licence

MIT. Made by dragon87tamer. Blood Magic is by WayofTime and isn't included here.
