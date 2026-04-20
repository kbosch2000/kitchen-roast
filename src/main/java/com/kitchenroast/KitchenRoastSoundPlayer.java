package com.kitchenroast;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class KitchenRoastSoundPlayer
{
	private final Path soundsDirectory;
	private final Random random;

	KitchenRoastSoundPlayer(Path soundsDirectory, Random random)
	{
		this.soundsDirectory = soundsDirectory;
		this.random = random;
	}

	boolean hasSounds()
	{
		return !wavFiles().isEmpty();
	}

	Path randomSound()
	{
		final List<Path> sounds = wavFiles();
		if (sounds.isEmpty())
		{
			return null;
		}

		return sounds.get(random.nextInt(sounds.size()));
	}

	boolean playRandom(int volume)
	{
		final Path sound = randomSound();
		if (sound == null)
		{
			return false;
		}

		play(sound, volume);
		return true;
	}

	private void play(Path sound, int volume)
	{
		if (volume <= 0)
		{
			return;
		}

		try
		{
			final AudioInputStream stream = AudioSystem.getAudioInputStream(sound.toFile());
			final Clip clip = AudioSystem.getClip();
			clip.addLineListener(event ->
			{
				if (event.getType() == LineEvent.Type.STOP || event.getType() == LineEvent.Type.CLOSE)
				{
					clip.close();
					try
					{
						stream.close();
					}
					catch (IOException ex)
					{
						log.debug("Unable to close sound stream", ex);
					}
				}
			});
			clip.open(stream);
			applyVolume(clip, volume);
			clip.start();
		}
		catch (IOException | LineUnavailableException | UnsupportedAudioFileException | RuntimeException ex)
		{
			log.warn("Unable to play Kitchen Roast sound {}", sound, ex);
		}
	}

	private void applyVolume(Clip clip, int volume)
	{
		if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN))
		{
			return;
		}

		final FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
		final float normalized = Math.max(0, Math.min(100, volume)) / 100f;
		final float decibels = normalized == 0f ? gain.getMinimum() : (float) (20.0 * Math.log10(normalized));
		gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
	}

	private List<Path> wavFiles()
	{
		final List<Path> files = new ArrayList<>();
		try
		{
			if (!Files.isDirectory(soundsDirectory))
			{
				return files;
			}

			Files.list(soundsDirectory)
				.filter(Files::isRegularFile)
				.filter(KitchenRoastSoundPlayer::isWav)
				.sorted()
				.forEach(files::add);
		}
		catch (IOException ex)
		{
			log.warn("Unable to list Kitchen Roast sounds in {}", soundsDirectory, ex);
		}
		return files;
	}

	static boolean isWav(Path path)
	{
		final Path fileName = path.getFileName();
		return fileName != null && fileName.toString().toLowerCase().endsWith(".wav");
	}
}
