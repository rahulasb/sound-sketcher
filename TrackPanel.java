package assign11;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.SpinnerListModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * A panel representing an individual track within the Sound Sketcher
 * application.
 * It contains controls for muting, volume adjustment, and instrument selection.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: December 1st, 2024
 * 
 */
public class TrackPanel extends SketchingPanel implements ActionListener, ChangeListener {

    private TrackEditor trackEditor;
    private JPanel controlPanel;
    private JToggleButton muteUn;
    private JSpinner trackLength;
    private JSlider volumeSlider;
    private JComboBox<String> instrumentComboBox;
    private int instrument;
    private List<AudioEvent> audioEvents;
    private int trackNumber;

    /**
     * Constructs a new TrackPanel with specified dimensions and track number.
     * 
     * @param height      The height of the panel.
     * @param width       The width of the panel.
     * @param trackNumber The track number.
     */
    public TrackPanel(int height, int width, int trackNumber, SimpleSynthesizer midi3) {

        setLayout(new BorderLayout());

        trackEditor = new TrackEditor(width - 50, height, trackNumber, midi3);
        trackEditor.setBackground(Color.darkGray);
        add(trackEditor, BorderLayout.CENTER);

        controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setPreferredSize(new Dimension(180, height));
        controlPanel.setBackground(new Color(45, 45, 75)); // Lighter dark blue-purple
        controlPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(80, 80, 120), 2));

        JPanel muteContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        muteContainer.setBackground(new Color(45, 45, 75));
        muteUn = new JToggleButton("🔇 MUTE / 🔊 UNMUTE");
        muteUn.setPreferredSize(new Dimension(160, 55));
        muteUn.setBackground(new Color(220, 70, 70));
        muteUn.setForeground(Color.WHITE);
        muteUn.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
        muteUn.setFocusPainted(false);
        muteUn.setBorder(javax.swing.BorderFactory.createLineBorder(Color.WHITE, 2));
        muteUn.addActionListener(this);
        muteContainer.add(muteUn);
        controlPanel.add(muteContainer);

        JPanel trackContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        trackContainer.setBackground(new Color(45, 45, 75));
        Integer[] lengthOptions = { 4, 8, 16, 32, 64, 128, 256, 512 };
        trackLength = new JSpinner(new SpinnerListModel(lengthOptions));
        trackLength.setPreferredSize(new Dimension(70, 25));
        trackLength.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
        trackLength.addChangeListener(this);
        trackContainer.add(trackLength);
        JPanel setTrackContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        setTrackContainer.setBackground(new Color(45, 45, 75));
        JLabel trackLabel = new JLabel("📏 TRACK LENGTH:");
        trackLabel.setForeground(new Color(160, 230, 255));
        trackLabel.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
        setTrackContainer.add(trackLabel);
        setTrackContainer.add(trackLength);
        controlPanel.add(setTrackContainer);

        JPanel volumeContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        volumeContainer.setBackground(new Color(45, 45, 75));
        JLabel volumeLabel = new JLabel("🔊 VOLUME:");
        volumeLabel.setForeground(new Color(255, 200, 120));
        volumeLabel.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        volumeContainer.add(volumeLabel);
        volumeSlider = new JSlider(0, 100, trackEditor.getVolume());
        volumeSlider.setPreferredSize(new Dimension(145, 40));
        volumeSlider.setMajorTickSpacing(20);
        volumeSlider.setMinorTickSpacing(5);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.addChangeListener(this);
        volumeContainer.add(volumeSlider);
        controlPanel.add(volumeContainer);

        JPanel instrumentContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        instrumentContainer.setBackground(new Color(45, 45, 75));
        instrumentComboBox = new JComboBox<>(trackEditor.getInstrumentNames());
        instrumentComboBox.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        instrumentComboBox.addActionListener(this);
        instrumentContainer.add(instrumentComboBox);
        JPanel setInstrument = new JPanel(new FlowLayout(FlowLayout.LEFT));
        setInstrument.setBackground(new Color(45, 45, 75));
        JLabel instrumentLabel = new JLabel("🎹 INSTRUMENT:");
        instrumentLabel.setForeground(new Color(220, 170, 255));
        instrumentLabel.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
        setInstrument.add(instrumentLabel);
        setInstrument.add(instrumentComboBox);
        controlPanel.add(setInstrument);

        add(controlPanel, BorderLayout.EAST);

        this.audioEvents = new ArrayList<>();

        this.instrument = trackEditor.getInstrument();
        this.trackNumber = trackNumber;
        trackLength.setValue(4);
        trackEditor.setLength(4);
    }

    /**
     * Retrieves the volume of the track.
     * 
     * @return The current volume level.
     */
    public int getVolume() {
        return trackEditor.getVolume();
    }

    /**
     * Sets the volume of the track.
     * 
     * @param volume The volume level to set.
     */
    public void setVolume(int volume) {
        trackEditor.setVolume(volume);
        volumeSlider.setValue(volume);
    }

    /**
     * Retrieves the current instrument index.
     * 
     * @return The instrument index.
     */
    public int getInstrument() {
        return trackEditor.getInstrument(); // Get from trackEditor instead of local field
    }

    /**
     * Sets the instrument for the track.
     * 
     * @param instrument The instrument index to set.
     */
    public void setInstrument(int instrument) {
        this.instrument = instrument;
        trackEditor.setInstrument(instrument);
        if (instrumentComboBox.getSelectedIndex() != instrument) {
            instrumentComboBox.setSelectedIndex(instrument);
        }
    }

    /**
     * Retrieves the sequencer for this track panel.
     * 
     * @return A SimpleSequencer object.
     */
    @Override
    public SimpleSequencer getSequencer() {
        return trackEditor.getSequencer();
    }

    /**
     * Sets the length of the track.
     * 
     * @param length The length to set.
     */
    @Override
    public void setLength(int length) {
        trackEditor.setLength(length);
        trackLength.setValue(length);
    }

    /**
     * Sets the audio events in this track.
     * 
     * @param events The audio events to set.
     */
    @Override
    public void setEvents(BetterDynamicArray<AudioEvent> events) {
        trackEditor.setEvents(events);

    }

    /**
     * Clears the track panel's contents.
     */
    @Override
    public void clear() {
        trackEditor.clear();

    }

    /**
     * Handles state changes for UI components.
     * 
     * @param e The ChangeEvent object.
     */
    @Override
    public void stateChanged(ChangeEvent e) {
        if (e.getSource() == trackLength) {
            int newLength = (int) trackLength.getValue();
            trackEditor.setLength(newLength);
        } else if (e.getSource() == volumeSlider) {
            int newVolume = volumeSlider.getValue();
            setVolume(newVolume);
        }
    }

    /**
     * Handles action events for UI components.
     * 
     * @param e The ActionEvent object.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == muteUn) {
            boolean isMuted = muteUn.isSelected();
            trackEditor.setMute(isMuted);
        } else if (source == instrumentComboBox) {
            int selectedInstrument = instrumentComboBox.getSelectedIndex();
            setInstrument(selectedInstrument);

            requestFocus();
        }
    }

    /**
     * Sets the track number for this panel.
     * 
     * @param trackNumber The track number to set
     */
    public void setTrackNumber(int trackNumber) {
        this.trackNumber = trackNumber;
    }

    /**
     * Retrieves the track number of this panel.
     * 
     * @return The current track number
     */
    public int getTrackNumber() {
        return trackNumber;
    }

    /**
     * Gets the total number of audio events in this track's sequencer.
     * 
     * @return The count of audio events
     */
    public int getAudioEventCount() {
        return getSequencer().getAllEvents().size();
    }

    /**
     * Retrieves all audio events in this track as a List.
     * 
     * @return A List containing all AudioEvents in the track
     */
    public List<AudioEvent> getAudioEvents() {
        BetterDynamicArray<AudioEvent> events = getSequencer().getAllEvents();
        List<AudioEvent> audioEventList = new ArrayList<>();
        for (int i = 0; i < events.size(); i++) {
            audioEventList.add(events.get(i));
        }
        return audioEventList;
    }

    /**
     * Adds a new audio event to this track's sequencer.
     * 
     * @param event The AudioEvent to add
     */
    public void addAudioEvent(AudioEvent event) {
        getSequencer().add(event);
    }

    /**
     * Retrieves all events from the track editor's sequencer.
     * 
     * @return A BetterDynamicArray containing all AudioEvents, or an empty array if
     *         the track editor or sequencer is null
     */
    public BetterDynamicArray<AudioEvent> getEvents() {
        if (trackEditor != null && trackEditor.getSequencer() != null) {
            return trackEditor.getSequencer().getAllEvents();
        }
        return new BetterDynamicArray<>();
    }

    /**
     * Gets the length of the track in beats.
     * 
     * @return The current length of the track
     */
    public int getLength() {
        return trackEditor.getLength();
    }
}
