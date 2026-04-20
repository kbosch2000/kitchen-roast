package com.kitchenroast;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup("kitchenroast")
public interface KitchenRoastConfig extends Config
{
	@ConfigItem(
		keyName = "enabled",
		name = "Enabled",
		description = "Play a roast sound when you burn food."
	)
	default boolean enabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "volume",
		name = "Volume",
		description = "Sound volume for roast clips."
	)
	@Range(min = 0, max = 100)
	@Units(Units.PERCENT)
	default int volume()
	{
		return 80;
	}

	@ConfigItem(
		keyName = "cooldownSeconds",
		name = "Cooldown",
		description = "Minimum time between roast sounds."
	)
	@Range(min = 0, max = 60)
	@Units(Units.SECONDS)
	default int cooldownSeconds()
	{
		return 3;
	}

	@ConfigItem(
		keyName = "triggerChance",
		name = "Trigger chance",
		description = "Chance to play a sound when food burns."
	)
	@Range(min = 1, max = 100)
	@Units(Units.PERCENT)
	default int triggerChance()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "warnWhenEmpty",
		name = "Warn when empty",
		description = "Show a quiet chat message when no WAV files are in the sounds folder."
	)
	default boolean warnWhenEmpty()
	{
		return true;
	}
}
