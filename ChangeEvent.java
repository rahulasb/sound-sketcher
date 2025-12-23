package assign11;

/**
 * Subclass: ChnageEvent
 * Represents a change event, which is a type of AudioEvent that includes a value to indicate a change.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: November 20th, 2024
 */
public class ChangeEvent extends AudioEvent {
	private int value;
	private SimpleSynthesizer midi1;
	
	/**
     * Constructs a ChangeEvent with the specified time, name, channel, and value.
     *
     * @param time    the time at which the change event occurs
     * @param name    the name of the change event
     * @param channel the audio channel associated with this change event
     * @param value   the value representing the change
     */
	public ChangeEvent(int time, String name, int channel, int value, SimpleSynthesizer midi1) {
		super(time, name, channel);
		this.value = value;
		this.midi1 = midi1;
	}
	
	/**
     * Returns a string representation of the ChangeEvent, including the name, channel, time, and value.
     *
     * @return a string representation of the ChangeEvent
     */
	public String toString(){
		return getName() + "[" + getChannel() + ", " + getTime() + ", " + value + "]"; 
	}
	
	/**
     * Compares this ChangeEvent to another {@link AudioEvent}. 
     * The comparison is primarily based on the event time. If the times are equal,
     * this method distinguishes between {@link NoteEvent}, {@link TrackEvent}, and other event types.
     *
     * @param o the other AudioEvent to compare to
     * @return -1 if this event occurs earlier, 1 if it occurs later, and special handling for NoteEvent and TrackEvent
     */
	public int compareTo(AudioEvent o) {
		if (this.getTime() < o.getTime())
			return -1;
		else if (this.getTime() > o.getTime())
	        return 1;
		if (o instanceof NoteEvent || o instanceof TrackEvent) {
            return -1;
        }
		return 0;
	}

	/**
     * N/A.
     */
	public void execute() {
		
	}

	/**
     * Completes the change event. This implementation does nothing, but subclasses may override this method to provide functionality.
     */
	public void complete() {
		//nothing
	}

	/**
     * Cancels the change event. This implementation does nothing, but subclasses may override this method to provide functionality.
     */
	public void cancel() {
		//nothing
	}
	
	/**
	 * Gets the value associated with this change event.
	 * 
	 * @return the value of the change event
	 */
	public int getValue() {
	    return this.value; 
	}
	
	/**
	 * Gets the duration of this change event. Change events have no duration, so this always returns 0.
	 * 
	 * @return 0, as change events have no duration
	 */
	public int getDuration() {
	    return 0; 
	}
	
	/**
	 * Gets the type of this event as a string.
	 * 
	 * @return "change" to indicate this is a change event
	 */
	public String getType() {
        return "change";
    }
	
}
