package assign11;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.InputMismatchException;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTabbedPane;
import javax.swing.JToggleButton;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * A frame that represents the main window for the Sound Sketcher application.
 * It manages the main song panel, control panels, and track panels.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: December 1st, 2024
 * 
 */
public class SoundSketcherFrame extends JFrame implements ActionListener, ChangeListener {

	private SongPanel songPanel;
	private BetterDynamicArray<TrackPanel> trackPanels;
	private final int maxTracks = 16;
	private boolean addingTrack;
	private JToggleButton playStopButton;
	private JToggleButton loopToggleButton;
	private JSlider tempoSlider;
	private JPanel controlPanel;
	private final int panelWidth = 800;
	private final int panelHeight = 400;
	private JTabbedPane tracksPane;
	private SimpleSynthesizer midi0;
	private JMenuBar menuBar;
	private JMenu fileMenu;
	private JMenuItem saveMenuItem;
	private JMenuItem loadMenuItem;
	private BetterDynamicArray<TrackPanel> tracks;
	private SimpleSynthesizer synthesizer;
	private int currentTempo;

	/**
	 * Constructs a new SoundSketcherFrame, setting up the main layout, control
	 * panel,
	 * and track management.
	 */
	public SoundSketcherFrame() {
		this.trackPanels = new BetterDynamicArray<>();
		this.songPanel = new SongPanel(panelWidth, panelHeight);
		midi0 = new SimpleSynthesizer();

		setPreferredSize(new Dimension(1000, 900));
		setTitle("🎵 Sound Sketcher Pro - Create Amazing Music! 🎹");
		setBackground(new Color(20, 20, 40));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		songPanel = new SongPanel(panelWidth, panelHeight);

		trackPanels = new BetterDynamicArray<>();
		TrackPanel initialTrackPanel = new TrackPanel(panelWidth, panelHeight, 0, midi0);
		trackPanels.add(initialTrackPanel);

		tracksPane = new JTabbedPane();
		tracksPane.addTab("Song", songPanel);
		tracksPane.addTab("Track 0", trackPanels.get(0));
		tracksPane.addTab("Add Track", new JPanel());
		tracksPane.setSelectedIndex(1);
		addingTrack = false;
		tracksPane.addChangeListener(this);

		controlPanel = new JPanel(new GridLayout(1, 5));
		controlPanel.setBackground(new Color(50, 50, 80));
		controlPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(100, 100, 150), 2));

		playStopButton = new JToggleButton("▶ PLAY / ⏸ STOP");
		playStopButton.setBackground(new Color(60, 180, 100));
		playStopButton.setForeground(Color.WHITE);
		playStopButton.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
		playStopButton.setFocusPainted(false);
		playStopButton.setBorder(javax.swing.BorderFactory.createLineBorder(Color.WHITE, 2));
		playStopButton.addActionListener(this);
		controlPanel.add(playStopButton);

		loopToggleButton = new JToggleButton("🔁 LOOP ALL");
		loopToggleButton.setBackground(new Color(80, 130, 230));
		loopToggleButton.setForeground(Color.WHITE);
		loopToggleButton.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
		loopToggleButton.setBorder(javax.swing.BorderFactory.createLineBorder(Color.WHITE, 2));
		loopToggleButton.setFocusPainted(false);
		loopToggleButton.addActionListener(this);
		controlPanel.add(loopToggleButton);

		JPanel tempoContainer = new JPanel();
		tempoContainer.setLayout(new BoxLayout(tempoContainer, BoxLayout.Y_AXIS));
		tempoContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
		tempoContainer.setBackground(new Color(50, 50, 80));
		JPanel tempoSubContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
		tempoSubContainer.setBackground(new Color(50, 50, 80));
		JLabel tempoLabel = new JLabel("🎵 TEMPO (BPM):");
		tempoLabel.setForeground(new Color(255, 220, 120));
		tempoLabel.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
		tempoSubContainer.add(tempoLabel);
		tempoSlider = new JSlider(0, 100, 10);
		tempoSlider.setPreferredSize(new Dimension(170, 40));
		tempoSlider.setMajorTickSpacing(20);
		tempoSlider.setMinorTickSpacing(5);
		tempoSlider.setPaintTicks(true);
		tempoSlider.setPaintLabels(true);
		tempoSlider.addChangeListener(this);
		tempoSubContainer.add(tempoSlider);
		tempoContainer.add(tempoSubContainer);
		tempoContainer.add(Box.createVerticalStrut(5));
		controlPanel.add(tempoContainer);

		JPanel mainPanel = new JPanel(new BorderLayout());
		mainPanel.add(controlPanel, BorderLayout.SOUTH);
		mainPanel.add(tracksPane, BorderLayout.CENTER);

		setContentPane(mainPanel);
		pack();
		setVisible(true);

		setupMenu();

		JMenuBar menuBar = new JMenuBar();
		JMenu fileMenu = new JMenu("File");

		JMenuItem saveItem = new JMenuItem("Save Song");
		saveItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				saveSong();
			}
		});
		fileMenu.add(saveItem);

		JMenuItem loadItem = new JMenuItem("Load Song");
		loadItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				loadSong();
			}
		});
		fileMenu.add(loadItem);

		menuBar.add(fileMenu);
		setJMenuBar(menuBar);
		this.tracks = new BetterDynamicArray<>();
		this.synthesizer = new SimpleSynthesizer();
		this.currentTempo = 60;

	}

	/**
	 * Sets up the menu bar with File menu containing Save and Load options.
	 */
	private void setupMenu() {
		menuBar = new JMenuBar();
		fileMenu = new JMenu("File");

		saveMenuItem = new JMenuItem("Save");
		saveMenuItem.addActionListener(this);
		fileMenu.add(saveMenuItem);

		loadMenuItem = new JMenuItem("Load");
		loadMenuItem.addActionListener(this);
		fileMenu.add(loadMenuItem);

		menuBar.add(fileMenu);
		setJMenuBar(menuBar);
	}

	/**
	 * Adds a new track panel to the next tab if possible.
	 * This is only possible if the number of tracks is less than the maximum.
	 * If it is not possible, this has no effect.
	 */
	public void addTrack() {
		addingTrack = true;
		if (trackPanels.size() < maxTracks) {
			TrackPanel newTrack = new TrackPanel(panelWidth, panelHeight, trackPanels.size(), midi0);
			newTrack.setTempo(tempoSlider.getValue());
			newTrack.setLoop(loopToggleButton.isSelected());
			trackPanels.add(newTrack);
			tracksPane.insertTab("Track " + (trackPanels.size() - 1), null,
					trackPanels.get(trackPanels.size() - 1), null,
					tracksPane.getTabCount() - 1);
		}
		tracksPane.setSelectedIndex(tracksPane.getTabCount() - 2);
		addingTrack = false;
	}

	/**
	 * Handles state changes for UI components.
	 * 
	 * @param e The ChangeEvent object.
	 */
	@Override
	public void stateChanged(ChangeEvent e) {
		if ((e.getSource() == tracksPane) && (tracksPane.getSelectedIndex() == tracksPane.getTabCount() - 1)
				&& !addingTrack)
			addTrack();
	}

	/**
	 * Handles action events for UI components.
	 * 
	 * @param e The ActionEvent object.
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		Object source = e.getSource();
		if (source == playStopButton) {
			boolean isPlaying = playStopButton.isSelected();
			for (int i = 0; i < trackPanels.size(); i++) {
				if (isPlaying) {
					trackPanels.get(i).play();
				} else {
					trackPanels.get(i).stop();
				}
			}
		} else if (source == loopToggleButton) {
			boolean isLooping = loopToggleButton.isSelected();
			for (int i = 0; i < trackPanels.size(); i++) {
				trackPanels.get(i).setLoop(isLooping);
			}
		}

		if (source == saveMenuItem) {
			saveFile();
		} else if (source == loadMenuItem) {
			loadFile();
		}

	}

	/**
	 * Loads a song from a selected file.
	 * Displays success message with the tempo or an error message if loading fails.
	 */
	private void loadSong() {
		JFileChooser fileChooser = new JFileChooser();
		int returnValue = fileChooser.showOpenDialog(this);
		if (returnValue == JFileChooser.APPROVE_OPTION) {
			File file = fileChooser.getSelectedFile();
			try {
				int tempo = SongFiles.readFile(file, synthesizer, tracks, songPanel, 800, 200);
				JOptionPane.showMessageDialog(this, "Song loaded successfully. Tempo: " + tempo);
			} catch (Exception e) {
				JOptionPane.showMessageDialog(this,
						"Error loading file: " + e.getMessage(),
						"Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	/**
	 * Saves the current song to a file.
	 * Shows a file chooser dialog and ensures the file has a .song extension.
	 */
	private void saveSong() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setFileFilter(new FileNameExtensionFilter("Song files", "song"));
		int returnValue = fileChooser.showSaveDialog(this);

		if (returnValue == JFileChooser.APPROVE_OPTION) {
			try {
				File file = fileChooser.getSelectedFile();
				if (!file.getName().toLowerCase().endsWith(".song")) {
					file = new File(file.getAbsolutePath() + ".song");
				}
				int tempo = getCurrentTempo();
				SongFiles.writeFile(file, tempo, tracks, songPanel);
				JOptionPane.showMessageDialog(this, "Song saved successfully.");
			} catch (RuntimeException e) {
				JOptionPane.showMessageDialog(this,
						"Error saving file: " + e.getMessage(),
						"Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	/**
	 * Saves the current song to a file.
	 * Shows a file chooser dialog and handles file writing operations.
	 * Displays success or error messages accordingly.
	 */
	private void saveFile() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setFileFilter(new FileNameExtensionFilter("Song files", "song"));
		int returnValue = fileChooser.showSaveDialog(this);

		if (returnValue == JFileChooser.APPROVE_OPTION) {
			try {
				File file = fileChooser.getSelectedFile();
				if (!file.getName().toLowerCase().endsWith(".song")) {
					file = new File(file.getAbsolutePath() + ".song");
				}

				if (trackPanels == null || songPanel == null) {
					throw new IOException("Track panels or song panel not initialized");
				}

				try (FileWriter writer = new FileWriter(file)) {
					SongFiles.writeFile(file, getCurrentTempo(), trackPanels, songPanel);
					JOptionPane.showMessageDialog(this, "Song saved successfully.");
				}
			} catch (IOException e) {
				JOptionPane.showMessageDialog(this,
						"Error saving file: " + e.getMessage(),
						"Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	/**
	 * Loads a song from a file.
	 * Clears existing tracks and song data before loading new content.
	 * Updates the UI components with the loaded data.
	 */
	private void loadFile() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setFileFilter(new FileNameExtensionFilter("Song files", "song"));
		int returnValue = fileChooser.showOpenDialog(this);

		if (returnValue == JFileChooser.APPROVE_OPTION) {
			try {
				File file = fileChooser.getSelectedFile();

				tracks.clear();
				trackPanels.clear();
				songPanel.clear();

				int tempo = SongFiles.readFile(file, synthesizer, tracks, songPanel, panelWidth, panelHeight);

				for (int i = 0; i < tracks.size(); i++) {
					TrackPanel track = tracks.get(i);
					trackPanels.add(track);
				}

				setTempoSlider(tempo);
				currentTempo = tempo;
				updateTabs();

				songPanel.setTrackList(tracks);

				JOptionPane.showMessageDialog(this, "Song loaded successfully.");
			} catch (Exception e) {
				JOptionPane.showMessageDialog(this,
						"Error processing file: " + e.getMessage(),
						"Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	/**
	 * Updates the tempo slider to accommodate a new tempo value.
	 * Adjusts the slider's minimum and maximum values if necessary.
	 *
	 * @param newTempo The new tempo value to set
	 */
	private void setTempoSlider(int newTempo) {
		if (newTempo < tempoSlider.getMinimum()) {
			tempoSlider.setMinimum(newTempo);
		}
		if (newTempo > tempoSlider.getMaximum()) {
			tempoSlider.setMaximum(newTempo);
		}
		tempoSlider.setValue(newTempo);
	}

	/**
	 * Updates the tabbed pane after loading a file.
	 * Removes all old tracks and adds new tracks from the loaded file.
	 */
	private void updateTabs() {
		addingTrack = true;
		while (tracksPane.getTabCount() > 2) {
			tracksPane.remove(1);
		}
		for (int trackNumber = 0; trackNumber < tracks.size(); trackNumber++) {
			TrackPanel trackPanel = tracks.get(trackNumber);
			tracksPane.insertTab("Track " + trackNumber, null, trackPanel, null, trackNumber + 1);
		}
		tracksPane.setSelectedIndex(1);
		addingTrack = false;
	}

	/**
	 * Gets the current tempo value.
	 *
	 * @return The current tempo value
	 */
	public int getCurrentTempo() {
		return currentTempo;
	}

}
