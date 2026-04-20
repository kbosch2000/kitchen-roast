package com.kitchenroast;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class KitchenRoastPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(KitchenRoastPlugin.class);
		RuneLite.main(args);
	}
}
