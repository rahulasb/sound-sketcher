package assign11;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.SpinnerListModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * A panel representing the main song editing area, containing control buttons 
 * and a song editor.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: December 1st, 2024
 */
public class SongPanel extends SketchingPanel implements ActionListener , ChangeListener {

	private SongEditor songEditor;
    private JPanel controlPanel;
    private JToggleButton playStopButton;
    private JToggleButton loopToggleButton;
    private JSpinner lengthSpinner;
    private JLabel lengthLabel;
    private List<AudioEvent> audioEvents;
    
    /**
     * Constructs a new SongPanel with specified dimensions.
     * 
     * @param width  The width of the panel.
     * @param height The height of the panel.
     */
	public SongPanel(int width, int height) {
		
		setLayout(new BorderLayout());

        songEditor = new SongEditor(width - 50, height);
        songEditor.setBackground(Color.darkGray);
        add(songEditor, BorderLayout.CENTER);

        controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setPreferredSize(new Dimension(140, height));
        controlPanel.setBackground(Color.lightGray);
                
        JPanel playStopContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        playStopContainer.setBackground(Color.lightGray);
        playStopButton = new JToggleButton("Play/Stop");
        playStopButton.setPreferredSize(new Dimension(120, 50));
        playStopButton.addActionListener(this);
        playStopContainer.add(playStopButton);
        controlPanel.add(playStopContainer);
        
        JPanel loopContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        loopContainer.setBackground(Color.lightGray);
        loopToggleButton = new JToggleButton("Loop Feature");
        loopToggleButton.setPreferredSize(new Dimension(120, 55));
        loopContainer.add(loopToggleButton);
        loopToggleButton.addActionListener(this);
        controlPanel.add(loopContainer);
        
        JPanel lengthSpinnerContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lengthSpinnerContainer.setBackground(Color.lightGray);
        Integer[] lengthOptions = {4, 8, 16, 32, 64, 128, 256, 512};
        lengthSpinner = new JSpinner(new SpinnerListModel(lengthOptions));
        lengthSpinner.setPreferredSize(new Dimension(60, 20));
        lengthSpinner.addChangeListener(this);
        lengthSpinnerContainer.add(lengthSpinner);
        JPanel setLengthLabelContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        setLengthLabelContainer.setBackground(Color.lightGray); 
        setLengthLabelContainer.add(new JLabel("Set Length:"));
        setLengthLabelContainer.add(lengthSpinner);
        controlPanel.add(setLengthLabelContainer);
        JPanel lengthLabelContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lengthLabelContainer.setBackground(Color.lightGray);
        
        lengthLabel = new JLabel("Song Length");
        lengthLabelContainer.add(lengthLabel);
        controlPanel.add(lengthLabelContainer);
        
        setVisible(true);
        add(controlPanel, BorderLayout.EAST);
        
	}
	
	/**
     * Retrieves the sequencer for this panel.
     * 
     * @return A SimpleSequencer object.
     */
	@Override
	public SimpleSequencer getSequencer() {
        return songEditor.getSequencer();
	}

	/**
     * Sets the length of the song.
     * 
     * @param length The length to set.
     */
	@Override
	public void setLength(int length) {
		songEditor.setLength(length);
        lengthSpinner.setValue(length);		
	}

	/**
     * Sets the audio events in this panel.
     * 
     * @param events The audio events to set.
     */
	@Override
	public void setEvents(BetterDynamicArray<AudioEvent> events) {
        songEditor.setEvents(events);		
	}

	/**
     * Clears the panel's contents.
     */
	@Override
	public void clear() {
        songEditor.clear();		
	}

	/**
     * Sets the track list for the song panel.
     * 
     * @param trackList The track list to set.
     */
	public void setTrackList(BetterDynamicArray<TrackPanel> trackList) {
        songEditor.setTrackList(trackList);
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
            if (playStopButton.isSelected()) {
                play();
                playStopButton.setText("Stop");
            } else {
                stop();
                playStopButton.setText("Play");
            }
        } else if (source == loopToggleButton) {
            setLoop(loopToggleButton.isSelected());
        }		
	}

	/**
     * Handles state changes for UI components.
     * 
     * @param e The ChangeEvent object.
     */
	@Override
	public void stateChanged(ChangeEvent e) {
		 if (e.getSource() == lengthSpinner) {
	            int newLength = (int) lengthSpinner.getValue();
	            setLength(newLength);
	        }
	    		
	}
	
	/**
	 * Returns the count of audio events in this panel.
	 * 
	 * @return The number of audio events.
	 */
	public int getAudioEventCount() {
        return audioEvents.size();
    }
	
	/**
	 * Returns the list of audio events in this panel.
	 * 
	 * @return List of AudioEvent objects.
	 */
	public List<AudioEvent> getAudioEvents() {
        return audioEvents; 
    }
	
	/**
	 * Adds an audio event to this panel's list of events.
	 * 
	 * @param event The AudioEvent to add.
	 */
	public void addAudioEvent(AudioEvent event) {
        audioEvents.add(event); 
    }

}
