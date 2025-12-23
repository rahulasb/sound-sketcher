package assign11;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

/**
 * SongEditor is a class that allows editing and managing a musical sequence with multiple tracks.
 * It provides functionality for adding, editing, and removing events on a grid canvas that
 * represents a sequence of musical notes. It also handles user interaction with the grid to
 * modify the music composition.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: November 20th, 2024
 */
public class SongEditor extends GridCanvas {
	
	private SimpleSequencer sequencer;
	private BetterDynamicArray<TrackPanel> trackPanels;
    private int width, height;
    private int currentTrack;
    private List<AudioEvent> eventList = new ArrayList<>();
	
    /**
     * Constructs a new SongEditor with the given width and height.
     * Initializes the sequencer and track panels.
     * 
     * @param width the width of the SongEditor
     * @param height the height of the SongEditor
     */
	public SongEditor(int width, int height) {
		
		super(2000, 800, 50, 50, 1, 1);
		
		
		int rows = 100; 
        int columns = 100;
		 
	    this.width = width;
	    this.height = height;

	    int initialLength = 120;  
	    sequencer = new SimpleSequencer(initialLength);

	    trackPanels = new BetterDynamicArray<>();
	    SimpleSynthesizer midi3 = new SimpleSynthesizer();

	    for (int i = 0; i < 10; i++) { 
	    	trackPanels.add(new TrackPanel(height, width, i, midi3));
	    }

	    setLength(initialLength);
	    setRows(trackPanels.size());  

	    addMouseListener(this);
	    addMouseMotionListener(this);

	}
	
	/**
     * Sets the length of the sequencer and updates the columns of the grid.
     * 
     * @param length the length of the sequencer
     */
	public void setLength(int length) {
		sequencer.setLength(length);
		setColumns(length);
	}
	
	/**
     * Gets the length of the sequencer.
     * 
     * @return the length of the sequencer
     */
	public int getLength() {
		return sequencer.getLength();
	}
	
	/**
     * Gets the sequencer instance used by this SongEditor.
     * 
     * @return the sequencer instance
     */
	public SimpleSequencer getSequencer() {
		return sequencer;
	}
	
	/**
     * Clears the current SongEditor, stopping and clearing the sequencer.
     */
	public void clear() {
		super.clear();
		sequencer.stop();
		sequencer.clear();
	}
	
	/**
     * Sets the events for the sequencer, adding TrackEvents to the sequence.
     * 
     * @param newEvents a list of AudioEvent objects to be added to the sequencer
     */
	public void setEvents(BetterDynamicArray<AudioEvent> newEvents) {
		for (int i = 0; i < newEvents.size(); i++) {
	        AudioEvent event = newEvents.get(i); 
	        if (event instanceof TrackEvent) {
	            TrackEvent trackEvent = (TrackEvent) event;
	            sequencer.add(trackEvent); 
	        }
	    }
		sequencer.updateSequence(newEvents);
	}

	/**
     * Sets the list of track panels for the SongEditor.
     * 
     * @param trackList a BetterDynamicArray of TrackPanel objects
     */
	public void setTrackList(BetterDynamicArray<TrackPanel> trackList) {
	    trackPanels = trackList;
	    this.height = trackList.size(); 
	    repaint();
	}
	
	/**
     * Paints the SongEditor component, displaying the current state of the grid and any events.
     * It also updates the time indicator for the current playback position.
     * 
     * @param g the Graphics object used to paint the component
     */
	@Override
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
     * Gets the time for note C4 on the track.
     * 
     * @return the time for note C4
     */
	private double getC4TimeFromTrack() {
	    return 5.0;  
	}

	/**
     * Gets the width of a cell in the grid.
     * 
     * @return the width of a cell
     */
	public int getCellWidth() {
	    return getWidth() / getColumns(); 
	}

	/**
     * Gets the height of a cell in the grid.
     * 
     * @return the height of a cell
     */
	public int getCellHeight() {
	    return getHeight() / getRows(); 
	}
	
	/**
     * Gets the number of rows in the grid, corresponding to the number of track panels.
     * 
     * @return the number of rows in the grid
     */
	public int getRows() {
	    return trackPanels.size(); 
	}

	/**
     * Gets the number of columns in the grid, corresponding to the length of the sequencer.
     * 
     * @return the number of columns in the grid
     */
	public int getColumns() {
	    return sequencer.getLength(); 
	}
	
	/**
     * Handles the event when a cell is pressed by the user.
     * 
     * @param row the row of the pressed cell
     * @param col the column of the pressed cell
     * @param rowSpan the number of rows spanned by the cell (for multi-cell events)
     * @param colSpan the number of columns spanned by the cell (for multi-cell events)
     */
	@Override
	public void onCellPressed(int row, int col, int rowSpan, int colSpan) {
		currentTrack = row;

	    int cellX = col * getCellWidth();
	    int cellY = (getRows() - row - 1) * getCellHeight(); 
	    int cellWidth = getCellWidth();
	    int cellHeight = getCellHeight();

	    repaint(cellX, cellY, cellWidth, cellHeight);
	}
	
	 /**
     * Handles the event when a cell is dragged by the user.
     * 
     * @param row the row of the dragged cell
     * @param col the column of the dragged cell
     * @param rowSpan the number of rows spanned by the dragged cell (for multi-cell events)
     * @param colSpan the number of columns spanned by the dragged cell (for multi-cell events)
     */
	@Override
	public void onCellDragged(int row, int col, int rowSpan, int colSpan) {
		if (row != currentTrack && row < trackPanels.size()) {
	        currentTrack = row;
	        setRestrictions(1, trackPanels.get(currentTrack).getSequencer().getLength());
	    }

	    int cellX = col * getCellWidth();
	    int cellY = (getRows() - row - 1) * getCellHeight();
	    int cellWidth = getCellWidth();
	    int cellHeight = getCellHeight();

	    repaint(cellX, cellY, cellWidth, cellHeight);
		
	}
	
	 /**
     * Handles the event when a cell is released by the user.
     * 
     * @param row the row of the released cell
     * @param col the column of the released cell
     * @param rowSpan the number of rows spanned by the released cell (for multi-cell events)
     * @param colSpan the number of columns spanned by the released cell (for multi-cell events)
     */
	@Override
	public void onCellReleased(int row, int col, int rowSpan, int colSpan) {
		if (colSpan > 0) {
			TrackEvent event = new TrackEvent(col, "NoteName", currentTrack, colSpan, trackPanels.get(currentTrack).getSequencer());
	        sequencer.add(event);
	        int cellX = col * getCellWidth();
	        int cellY = (getRows() - row - 1) * getCellHeight();
	        repaint(cellX, cellY, getCellWidth(), getCellHeight());
		}

	}

	/**
     * Handles the event when a cell is removed by the user.
     * 
     * @param row the row of the removed cell
     * @param col the column of the removed cell
     */
	@Override
	public void onCellRemoved(int row, int col) {
		for (AudioEvent event : eventList) {
	        if (event instanceof TrackEvent) {
	        	TrackEvent noteEvent = (TrackEvent) event;
	            if (noteEvent.getChannel() == row && noteEvent.getTime() == col) {
	                sequencer.remove(noteEvent);  
	                break;  
	            }
	        }
	    }

	}
	
	/**
     * Clears all cells on the grid and resets the SongEditor.
     */
	private void clearCells() { 
		clear(); 
	}
}
	


