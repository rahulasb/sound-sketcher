package assign11;

/**
 * Subclass: TrackEvent
 * Represents a track event, which is a type of AudioEvent that contains a sequence of other audio events and a duration.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: December 1st, 2024
 */
public class TrackEvent extends AudioEvent {
	private int duration;
    private SimpleSequencer sequencer;

    /**
     * Constructs a TrackEvent with the specified time, name, channel, duration, and sequence of audio events.
     *
     * @param time     the time at which the track event occurs
     * @param name     the name of the track event
     * @param channel  the audio channel associated with this track event
     * @param duration the duration of the track
     * @param simpleSequencer an array of {@link AudioEvent} objects that make up the sequence of the track
     */
    public TrackEvent(int time, String name, int channel, int duration, SimpleSequencer sequencer) {
        super(time, name, channel);
        this.duration = duration;
        this.sequencer = sequencer;
    }
   
    /**
     * Gets the sequence of audio events that make up this track event.
     *
     * @return an array of {@link AudioEvent} objects
     */
    public SimpleSequencer getSequence() {
    	return sequencer;
    }
    
    /**
     * Returns a string representation of the TrackEvent, including the name, channel, time, duration,
     * and the number of events in the sequence. It also lists each event in the sequence.
     *
     * @return a string representation of the TrackEvent
     */
    public String toString() {
    	StringBuilder result = new StringBuilder(
                getName() + "[" + getChannel() + ", " + getTime() + ", " + duration + ", " + sequencer.getEventCount() + "]"
            );

            for (AudioEvent event : sequencer) {
                result.append("\n").append("- ").append(event.toString());
            }

            return result.toString();
    }
    
    /**
     * Compares this TrackEvent to another {@link AudioEvent}.
     * The comparison is primarily based on the event time. If the times are equal,
     * this method distinguishes between {@link NoteEvent} and {@link ChangeEvent}.
     *
     * @param o the other AudioEvent to compare to
     * @return -1 if this event occurs earlier, 1 if it occurs later, and special handling for NoteEvent and ChangeEvent
     */
	public int compareTo(AudioEvent o) {
		if (this.getTime() < o.getTime())
			return -1;
		else if (this.getTime() > o.getTime())
	        return 1;
		if (o instanceof NoteEvent) {
            return 1; 
        } else if (o instanceof ChangeEvent) {
            return 1; 
        }
		return 0;
	}

	/**
     * Executes the track event, which in this case prints the string representation of the event and its sequence.
     */
	public void execute() {
        sequencer.start();
		
	}

	/**
     * Completes the track event. This implementation does nothing, but subclasses may override this method to provide functionality.
     */
	public void complete() {
		// Nothing
		
	}

	/**
     * Cancels the track event. This method also cancels all events in the sequence if the sequence is not null.
     */
	public void cancel() {
        sequencer.stop();
    }
	
	/**
     * Returns 0 for the value, as getValue
     */
	public int getValue() {
	    return 0; 
	}
	
	/**
     * Getter method that returns duration.
     */
	public int getDuration() {
	    return this.duration; 
	}
	
	/**
     * Getter method that returns the track, in the name of type. 
     */
	public String getType() {
	    return "track";
	}
}
