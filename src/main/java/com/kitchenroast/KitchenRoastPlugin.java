package com.kitchenroast;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Random;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;

@Slf4j
@PluginDescriptor(
	name = "Kitchen Roast",
	description = "Plays a local sound clip when you burn food while cooking.",
	tags = {"audio", "burn", "cooking", "food", "sound"}
)
public class KitchenRoastPlugin extends Plugin
{
	private static final String EMPTY_WARNING = "Kitchen Roast: add .wav files to the sounds folder.";

	@Inject
	private Client client;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private KitchenRoastConfig config;

	private final Random random = new Random();
	private Path soundsDirectory;
	private KitchenRoastSoundPlayer soundPlayer;
	private KitchenRoastPanel panel;
	private NavigationButton navButton;
	private Instant lastRoast = Instant.EPOCH;
	private boolean warnedEmpty;

	@Override
	protected void startUp()
	{
		soundsDirectory = defaultSoundsDirectory();
		try
		{
			Files.createDirectories(soundsDirectory);
		}
		catch (IOException ex)
		{
			log.warn("Unable to create Kitchen Roast sounds directory {}", soundsDirectory, ex);
		}

		soundPlayer = new KitchenRoastSoundPlayer(soundsDirectory, random);
		panel = new KitchenRoastPanel(soundsDirectory, this::testSound);
		navButton = NavigationButton.builder()
			.tooltip("Kitchen Roast")
			.icon(createIcon())
			.priority(5)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		log.debug("Kitchen Roast started");
	}

	@Override
	protected void shutDown()
	{
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
		}
		navButton = null;
		panel = null;
		soundPlayer = null;
		warnedEmpty = false;
		lastRoast = Instant.EPOCH;
		log.debug("Kitchen Roast stopped");
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (!config.enabled() || event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}

		if (isBurnMessage(event.getMessage()))
		{
			maybeRoast();
		}
	}

	private void maybeRoast()
	{
		if (soundPlayer == null || isOnCooldown() || random.nextInt(100) >= config.triggerChance())
		{
			return;
		}

		if (!soundPlayer.playRandom(config.volume()))
		{
			warnEmptyOnce();
			return;
		}

		lastRoast = Instant.now();
		if (panel != null)
		{
			panel.setStatus("Roasted.");
		}
	}

	private boolean isOnCooldown()
	{
		return Duration.between(lastRoast, Instant.now()).getSeconds() < config.cooldownSeconds();
	}

	private void testSound()
	{
		if (soundPlayer == null)
		{
			return;
		}

		if (soundPlayer.playRandom(config.volume()))
		{
			if (panel != null)
			{
				panel.setStatus("Played a random sound.");
			}
			return;
		}

		warnEmptyOnce();
		if (panel != null)
		{
			panel.setStatus("No WAV files found.<br>" + soundsDirectory);
		}
	}

	private void warnEmptyOnce()
	{
		if (!config.warnWhenEmpty() || warnedEmpty || client == null)
		{
			return;
		}

		warnedEmpty = true;
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", EMPTY_WARNING, null);
	}

	static boolean isBurnMessage(String message)
	{
		if (message == null)
		{
			return false;
		}

		final String normalized = message
			.replaceAll("<[^>]*>", "")
			.toLowerCase(Locale.ROOT)
			.trim();

		return normalized.startsWith("you accidentally burn")
			|| normalized.startsWith("you burn");
	}

	static Path defaultSoundsDirectory()
	{
		return Paths.get(System.getProperty("user.home"), ".runelite", "kitchen-roast", "sounds");
	}

	private static BufferedImage createIcon()
	{
		final BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		final Graphics2D graphics = image.createGraphics();
		graphics.setColor(new Color(39, 37, 34));
		graphics.fillRoundRect(1, 1, 14, 14, 4, 4);
		graphics.setColor(new Color(229, 83, 57));
		graphics.fillOval(4, 3, 8, 8);
		graphics.setColor(new Color(255, 196, 87));
		graphics.fillRect(7, 8, 2, 5);
		graphics.setColor(new Color(246, 240, 219));
		graphics.drawLine(4, 13, 12, 13);
		graphics.dispose();
		return image;
	}

	@Provides
	KitchenRoastConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(KitchenRoastConfig.class);
	}
}
