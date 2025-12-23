package assign11;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;


/**
 * The TrackEditor class is responsible for managing the visual representation of a musical track in a grid layout.
 * It integrates with the synthesizer and sequencer to handle user input (e.g., pressing, dragging, and releasing cells)
 * for editing notes in a track. The track editor handles user interaction, drawing cells on the grid, and managing 
 * notes with a sequencer.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: December 1st, 2024
 */
public class TrackEditor extends GridCanvas {

	private SimpleSynthesizer synthesizer;
	private SimpleSequencer sequencer;
	private int trackNumber;             
    private int currentPitch = -1;    
    private List<AudioEvent> eventList = new ArrayList<>();
    private int currentInstrument;

    /**
     * Constructs a new TrackEditor with a specified width, height, track number, and synthesizer.
     * 
     * @param width the width of the editor area
     * @param height the height of the editor area
     * @param trackNumber the track number associated with the editor
     * @param synthesizer the synthesizer to use for playing notes
     */
	public TrackEditor(int width, int height, int trackNumber, SimpleSynthesizer synthesizer) {
		
		super(2000, 800, 50, 50, 1, 1);

		int rows = 100; 
        int columns = 100; 
        
        this.synthesizer = synthesizer;
        this.trackNumber = trackNumber;
        this.sequencer = new SimpleSequencer(columns); 
        this.currentPitch = -1;
        
        setRestrictions(1, -1);
        
        addMouseListener(this);
        addMouseMotionListener(this);
	}
	
	 /**
     * Sets the length of the track.
     * 
     * @param length the length of the track
     */
	public void setLength(int length) {
		sequencer.setLength(length);
		setColumns(length);
	}
	
	/**
     * Returns the length of the track.
     * 
     * @return the length of the track
     */
	public int getLength() {
		return sequencer.getLength();
	}

	/**
     * Sets the volume of the track.
     * 
     * @param volume the volume level
     */
	public void setVolume(int volume) {
		synthesizer.setVolume(trackNumber, volume);
		
	}
	
	/**
     * Returns the volume of the track.
     * 
     * @return the volume level of the track
     */
	public int getVolume() {
		return synthesizer.getVolume(trackNumber);
	}	
	
	/**
     * Mutes or unmutes the track.
     * 
     * @param mute true to mute, false to unmute
     */
	public void setMute(boolean mute) {
		synthesizer.setMute(trackNumber, mute);
	}
	
	/**
     * Sets the instrument for the track.
     * 
     * @param instrument the instrument to set for the track
     */
	public void setInstrument(int instrument) {
	    this.currentInstrument = instrument;
	    synthesizer.setInstrument(trackNumber, instrument);
	}
	
	/**
     * Returns the names of the available instruments.
     * 
     * @return a vector of instrument names
     */
	public Vector<String> getInstrumentNames() {
		return new Vector<String>(synthesizer.getInstrumentNames());
	}
	
	/**
     * Returns the sequencer associated with the track editor.
     * 
     * @return the sequencer for the track
     */

	public SimpleSequencer getSequencer() {
		return sequencer;
	}
	
	/**
     * Clears the track editor and stops the sequencer.
     */
	public void clear() {
		super.clear();
		sequencer.stop();
		sequencer.clear();
	}
	
	/**
     * Returns a fixed time for the C4 note on the track.
     * 
     * @return a fixed time for the C4 note
     */
	private double getC4TimeFromTrack() {
	    return 5.0;  
	}
	
	/**
     * Returns the width of a single cell in the grid.
     * 
     * @return the cell width
     */
	private int getCellWidth() {
	    return getWidth() / getColumns(); 
	}

	/**
     * Returns the height of a single cell in the grid.
     * 
     * @return the cell height
     */

	private int getCellHeight() {
	    return getHeight() / getRows(); 
	}

	/**
     * Returns the number of rows in the grid.
     * 
     * @return the number of rows
     */
	private int getRows() {
	    return 100; 
	}

	/**
     * Returns the number of columns in the grid.
     * 
     * @return the number of columns
     */
	private int getColumns() {
	    return 100; 
	}
	
	/**
     * Sets the events for the track editor by adding events to the sequencer and drawing corresponding cells on the grid.
     * 
     * @param newEvents the list of audio events to set
     */
	public void setEvents(BetterDynamicArray<AudioEvent> newEvents) {
		sequencer.clear();
		for (int i = 0; i < newEvents.size(); i++) {
	        AudioEvent event = newEvents.get(i);
	        if (event instanceof NoteEvent) {
	            NoteEvent noteEvent = (NoteEvent) event;
	            int trackNumber = 0; 
	            addCell(noteEvent.getPitch(), noteEvent.getTime(), noteEvent.getDuration(), trackNumber);
	        }
	    }
	    sequencer.updateSequence(newEvents);	
	}
	
	/**
     * Paints the component, including the time indicator and any other elements needed for the track editor.
     * 
     * @param g the graphics context to use for painting
     */
	public void paintComponent(Graphics g) {
	    super.paintComponent(g);

	    int width = getWidth();
	    int height = getHeight();

	    double elapsedTime = sequencer.getElapsedTime();  
	    double totalTime = sequencer.getLength();         
	    double timeIndicatorX = (elapsedTime * width) / totalTime; 

	    g.setColor(Color.RED);  
	    g.fillRect((int) timeIndicatorX, 0, 5, height);
	    
	    double C4Time = getC4TimeFromTrack();  
	    int c4PositionX = (int) ((C4Time * width) / totalTime);	    
	    
	    repaint();
	}

	/**
     * Handles the event when a cell is pressed. It starts the note and visually highlights the cell.
     * 
     * @param row the row of the cell pressed
     * @param col the column of the cell pressed
     * @param rowSpan the span of rows (not used)
     * @param colSpan the span of columns (not used)
     */
	@Override
	public void onCellPressed(int row, int col, int rowSpan, int colSpan) {
		currentPitch = row;
	    synthesizer.noteOn(trackNumber, row);

	    int velocity = 100;
	    synthesizer.noteOn(row, velocity);

	    int x = col * getCellWidth();
	    int y = (getRows() - row - 1) * getCellHeight(); 
	    int cellWidth = getCellWidth();
	    int cellHeight = getCellHeight();

	    Graphics g = getGraphics();
	    g.setColor(Color.RED);
	    g.fillRect(x, y, cellWidth, cellHeight);
	    
	    synthesizer.noteOn(row, 100);

	}
	
	/**
     * Handles the event when a cell is dragged. It updates the note and visually highlights the cell.
     * 
     * @param row the row of the cell dragged
     * @param col the column of the cell dragged
     * @param rowSpan the span of rows (not used)
     * @param colSpan the span of columns (not used)
     */
	@Override
	public void onCellDragged(int row, int col, int rowSpan, int colSpan) {
		 int velocity = 100;

		    if (row != currentPitch) {
		        synthesizer.noteOff(trackNumber, currentPitch);
		        synthesizer.noteOn(trackNumber, row);
		        currentPitch = row;
		    }

		    int x = col * getCellWidth();
		    int y = (getRows() - row - 1) * getCellHeight();
		    int cellWidth = getCellWidth();
		    int cellHeight = getCellHeight();

		    Graphics g = getGraphics();
		    g.setColor(Color.RED);
		    g.fillRect(x, y, cellWidth, cellHeight);	
	}

	/**
     * Handles the event when a cell is released. It adds a note event to the sequencer and visually highlights the cell.
     * 
     * @param row the row of the cell released
     * @param col the column of the cell released
     * @param rowSpan the span of rows (not used)
     * @param colSpan the span of columns (not used)
     */
	@Override
	public void onCellReleased(int row, int col, int rowSpan, int colSpan) {
		if (colSpan > 0) {
	        NoteEvent note = new NoteEvent(col, "NoteName", trackNumber, colSpan, row, synthesizer);
	        sequencer.add(note);

	        synthesizer.noteOff(trackNumber, row);

	        int x = col * getCellWidth();
	        int y = (getRows() - row - 1) * getCellHeight();
	        int cellWidth = getCellWidth();
	        int cellHeight = getCellHeight();

	        Graphics g = getGraphics();
	        g.setColor(Color.RED);
	        g.fillRect(x, y, cellWidth, cellHeight);
	    }		
	}

	/**
	 * Handles the event when a cell is removed. It searches through the list of events
	 * and removes the corresponding NoteEvent from the sequencer if the pitch and time
	 * match the row and column of the removed cell.
	 * 
	 * @param row the row of the cell that was removed
	 * @param col the column of the cell that was removed
	 */
	@Override
	public void onCellRemoved(int row, int col) {
		for (AudioEvent event : eventList) {
	        if (event instanceof NoteEvent) {
	            NoteEvent noteEvent = (NoteEvent) event;
	            if (noteEvent.getPitch() == row && noteEvent.getTime() == col) {
	                sequencer.remove(noteEvent);  
	                break;  
	            }
	        }
	    }

	}
	
	/**
	 * Returns the current instrument number for this track.
	 * 
	 * @return the current instrument number
	 */
	public int getInstrument() {
	    return currentInstrument;
	}
	
}
