package com.kitchenroast;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.file.Paths;
import org.junit.Test;

public class KitchenRoastMessageTest
{
	@Test
	public void detectsCookingBurnMessages()
	{
		assertTrue(KitchenRoastPlugin.isBurnMessage("You accidentally burn the shrimps."));
		assertTrue(KitchenRoastPlugin.isBurnMessage("<col=ef1020>You burn the lobster.</col>"));
	}

	@Test
	public void ignoresOtherMessages()
	{
		assertFalse(KitchenRoastPlugin.isBurnMessage("You successfully cook the lobster."));
		assertFalse(KitchenRoastPlugin.isBurnMessage("Your fire has burned out."));
		assertFalse(KitchenRoastPlugin.isBurnMessage(null));
	}

	@Test
	public void detectsWavFilesCaseInsensitively()
	{
		assertTrue(KitchenRoastSoundPlayer.isWav(Paths.get("roast.WAV")));
		assertFalse(KitchenRoastSoundPlayer.isWav(Paths.get("roast.mp3")));
	}
}
