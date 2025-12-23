package assign11;
/**
 * 
 * Parent  class 
 * Represents an abstract audio event with a specific time, name, and channel.
 * This class implements the Comparable interface for comparing audio events by time.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: December 1st, 2024
 * 
 */
public abstract class AudioEvent implements Comparable<AudioEvent> {

	private int time;
	private String name;
	private int channel;
	
	/**
     * Constructs an AudioEvent with the specified time, name, and channel.
     *
     * @param time    the time at which the audio event occurs
     * @param name    the name of the audio event
     * @param channel the audio channel associated with the event
     */
	public AudioEvent(int time, String name, int channel) {
		
		this.time = time;
		this.name = name;
		this.channel = channel;
		
	}
	
	/**
     * Gets the time at which this audio event occurs.
     *
     * @return the time of the audio event
     */
	public int getTime() {
		return time;
	}
	
	/**
     * Gets the name of this audio event.
     *
     * @return the name of the audio event
     */
	public String getName() {
		return name;
	}
	
	/**
     * Gets the audio channel associated with this audio event.
     *
     * @return the channel of the audio event
     */
	public int getChannel() {
		return channel;
	}
	
	/**
	 * Gets the type of this event based on the class name.
	 * This is a helper method that converts the class name to lowercase.
	 * 
	 * @return the event type as a lowercase string
	 */
	public String getEventType() {
	    return this.getClass().getSimpleName().toLowerCase(); 
	}
	
	/**
     * Executes the audio event. Subclasses must define the specific behavior of the event when it is executed.
     */
	public abstract void execute();
	
	/**
     * Completes the audio event. Subclasses must define the specific behavior of the event when it is completed.
     */
    public abstract void complete();
    
    /**
     * Cancels the audio event. Subclasses must define the specific behavior of the event when it is canceled.
     */
    public abstract void cancel();
    
    /**
     * Gets the type of the audio event. This method should be implemented by subclasses to return their specific type
     * 
     * @return a string representing the type of audio event
     */
    public abstract String getType();
    
    /**
     * Gets the value associated with this audio event.
     * For NoteEvents, this returns the pitch.
     * For ChangeEvents, this returns the change value.
     * For TrackEvents, this returns 0.
     * 
     * @return the value associated with this audio event
     */
    public abstract int getValue();
    
    /**
     * Gets the duration of this audio event.
     * For NoteEvents and TrackEvents, this returns their duration.
     * For ChangeEvents, this returns 0.
     * 
     * @return the duration of this audio event
     */
    public abstract int getDuration();
	
}
