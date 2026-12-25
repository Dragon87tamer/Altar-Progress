package io.github.dragon87tamer.altarprogress;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

/** The mod's front door. Forge creates this once at startup; everything else hangs off events. */
@Mod(AltarProgress.MODID)
public class AltarProgress
{
	public static final String MODID = "altarprogress";

	public AltarProgress()
	{
		// Creates config/altarprogress-client.toml, which remembers where you put the bar.
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, BarConfig.SPEC);
	}
}
