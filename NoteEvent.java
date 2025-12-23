package assign11;

/**
 * Subclass NoteEvent
 * Represents a note event, which is a type of AudioEvent that includes a duration and pitch.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: December 1st, 2024
 * 
 */
public class NoteEvent extends AudioEvent {
	private int duration;
    private int pitch;
    private SimpleSynthesizer midi2;
    
    /**
     * Constructs a NoteEvent with the specified time, instrument name, channel, duration, and pitch.
     *
     * @param time       the time at which the note event occurs
     * @param instrument the instrument name associated with this note event
     * @param channel    the audio channel for this note event
     * @param duration   the duration of the note
     * @param pitch      the pitch of the note
     */
	public NoteEvent(int time, String instrument, int channel, int duration, int pitch, SimpleSynthesizer midi2) {
		super(time, instrument, channel);
		this.duration = duration;
		this.pitch = pitch;
		this.midi2 = midi2;
	}
	
	/**
	 * Compares this NoteEvent to another AudioEvent.
	 * The comparison is primarily based on the event time. If the times are equal,
	 * ChangeEvents take priority over NoteEvents, and NoteEvents take priority over TrackEvents.
	 *
	 * @param o the AudioEvent to compare with
	 * @return -1 if this event occurs earlier, 1 if it occurs later, and special handling for ties
	 */
	public int compareTo(AudioEvent o) {
		
		if (this.getTime() < o.getTime())
			return -1;
		else if (this.getTime() > o.getTime())
            return 1;
		
		if (o instanceof ChangeEvent) 
            return 1; 
         else if (o instanceof TrackEvent) 
            return -1; 
        
		return 0;
		
	}
	
	/**
     * Gets the pitch of the note.
     *
     * @return the pitch of the note
     */
    public int getPitch() {
        return pitch;
    }

    /**
     * Returns a string representation of the NoteEvent, including the instrument name, channel, time, duration, and pitch.
     *
     * @return a string representation of the NoteEvent
     */
    public String toString() {
    	return getName() + "[" + getChannel() + ", " + getTime() + ", " + duration + ", " + pitch + "]";
    }
    
    /**
     * N/A.
     */
	public void execute() {
		if (midi2 != null) { 
			midi2.noteOn(getChannel(), getPitch()); 
		}
	}

	/**
     * Completes the note event. This implementation does nothing, but subclasses may override this method to provide functionality.
     */
 	public void complete() {
		if (midi2 != null) {
			midi2.noteOff(getChannel(), getPitch());
		}
	}

    /**
     * Cancels the note event. This implementation does nothing, but subclasses may override this method to provide functionality.
     */
	public void cancel() {
		if (midi2 != null) { 
	        midi2.noteOff(getChannel(), getPitch());
	    }
	}
    
	/**
	 * Gets the value of this event, which returns the pitch for NoteEvents.
	 *
	 * @return the pitch value of this note event
	 */
	public int getValue() {
	    return this.pitch;
	}

	/**
	 * Gets the duration of this note event.
	 *
	 * @return the duration of the note in beats
	 */
	public int getDuration() {
	    return this.duration;
	}
	
	/**
	 * Gets the type of this event as a string.
	 * 
	 * @return "note" to indicate this is a note event
	 */
	public String getType() {
        return "note";
    }
    
}
