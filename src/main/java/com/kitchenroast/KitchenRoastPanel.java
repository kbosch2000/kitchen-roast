package com.kitchenroast;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.PluginPanel;

class KitchenRoastPanel extends PluginPanel
{
	private final Path soundsDirectory;
	private final Runnable testSound;
	private final JLabel status = new JLabel();

	KitchenRoastPanel(Path soundsDirectory, Runnable testSound)
	{
		super(false);
		this.soundsDirectory = soundsDirectory;
		this.testSound = testSound;

		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		final JLabel title = new JLabel("<html><b>Kitchen Roast</b><br>Add WAV files, then burn dinner.</html>");
		add(title, BorderLayout.NORTH);

		final JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
		final JButton openFolder = new JButton("Open sounds folder");
		openFolder.addActionListener(event -> openSoundsFolder());
		buttons.add(openFolder);

		final JButton test = new JButton("Test random sound");
		test.addActionListener(event -> testSound.run());
		buttons.add(test);
		add(buttons, BorderLayout.CENTER);

		status.setText("<html>Folder:<br>" + soundsDirectory + "</html>");
		add(status, BorderLayout.SOUTH);
	}

	void setStatus(String message)
	{
		SwingUtilities.invokeLater(() -> status.setText("<html>" + message + "</html>"));
	}

	private void openSoundsFolder()
	{
		try
		{
			Desktop.getDesktop().open(soundsDirectory.toFile());
			setStatus("Opened sounds folder.");
		}
		catch (IOException | RuntimeException ex)
		{
			setStatus("Could not open folder:<br>" + soundsDirectory);
		}
	}
}
