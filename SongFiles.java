package assign11;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
import javax.swing.JOptionPane;

/**
 * A utility class for reading and writing song files.
 * This class provides static methods to save and load song data including tracks,
 * audio events, and song settings.
 * 
 * @author: Rahul Adhini Satheesh Babu
 * @version: December 1st, 2024
 */
public class SongFiles {
    
	/**
     * Writes song data to a file in the specified format.
     * The method saves tempo, tracks, and all audio events contained within the tracks and song.
     *
     * @param file   The file to write the song data to
     * @param tempo  The tempo of the song
     * @param tracks The collection of track panels containing song data
     * @param song   The song panel containing overall song information
     * @throws RuntimeException if there is an error writing to the file
     */
	public static void writeFile(File file, int tempo, BetterDynamicArray<TrackPanel> tracks, SongPanel song) {
	    try (FileWriter writer = new FileWriter(file)) {
	        StringBuilder sb = new StringBuilder();
	        
	        sb.append(tempo).append("\n");
	        sb.append(tracks.size()).append("\n");
	        
	        for (int i = 0; i < tracks.size(); i++) {
	            TrackPanel track = tracks.get(i);
	            
	            sb.append("track" + i).append("\n");
	            sb.append(i).append("\n");
	            sb.append(track.getInstrument()).append("\n");
	            sb.append(track.getVolume()).append("\n");
	            sb.append(track.getLength()).append("\n");
	            
	            SimpleSequencer sequencer = track.getSequencer();
	            BetterDynamicArray<AudioEvent> events = sequencer.getAllEvents();
	            sb.append(events.size()).append("\n");
	            
	            for (int j = 0; j < events.size(); j++) {
	                AudioEvent event = events.get(j);
	                sb.append(event.getType()).append("\n");
	                sb.append(event.getName()).append("\n");
	                sb.append(event.getTime()).append("\n");
	                sb.append(event.getChannel()).append("\n");
	                
	                if (event instanceof NoteEvent) {
	                    NoteEvent noteEvent = (NoteEvent) event;
	                    sb.append(noteEvent.getPitch()).append("\n");
	                    sb.append(noteEvent.getDuration()).append("\n");
	                } else if (event instanceof ChangeEvent) {
	                    ChangeEvent changeEvent = (ChangeEvent) event;
	                    sb.append(changeEvent.getValue()).append("\n");
	                    sb.append("0\n"); 
	                } else if (event instanceof TrackEvent) {
	                    TrackEvent trackEvent = (TrackEvent) event;
	                    sb.append("0\n"); 
	                    sb.append(trackEvent.getDuration()).append("\n");
	                }
	            }
	        }
	        
	        sb.append("song\n");
	        sb.append(song.getLength()).append("\n");
	        
	        SimpleSequencer songSequencer = song.getSequencer();
	        BetterDynamicArray<AudioEvent> songEvents = songSequencer.getAllEvents();
	        sb.append(songEvents.size()).append("\n");
	        
	        for (int i = 0; i < songEvents.size(); i++) {
	            AudioEvent event = songEvents.get(i);
	            sb.append(event.getType()).append("\n");
	            sb.append(event.getName()).append("\n");
	            sb.append(event.getTime()).append("\n");
	            sb.append(event.getChannel()).append("\n");
	            
	            if (event instanceof NoteEvent) {
	                NoteEvent noteEvent = (NoteEvent) event;
	                sb.append(noteEvent.getPitch()).append("\n");
	                sb.append(noteEvent.getDuration()).append("\n");
	            } else if (event instanceof ChangeEvent) {
	                ChangeEvent changeEvent = (ChangeEvent) event;
	                sb.append(changeEvent.getValue()).append("\n");
	                sb.append("0\n");
	            } else if (event instanceof TrackEvent) {
	                TrackEvent trackEvent = (TrackEvent) event;
	                sb.append("0\n");
	                sb.append(trackEvent.getDuration()).append("\n");
	            }
	        }
	        writer.write(sb.toString());
	    } catch (IOException e) {
	        throw new RuntimeException("Error writing to file: " + e.getMessage());
	    }
	}

	/**
     * Reads song data from a file and populates the tracks and song panel.
     * Clears existing data in tracks and song panel before loading new data.
     *
     * @param file        The file to read song data from
     * @param synthesizer The synthesizer to use for creating audio events
     * @param tracks      The collection of track panels to populate
     * @param song        The song panel to populate
     * @param width       The width for new track panels
     * @param height      The height for new track panels
     * @return           The tempo value read from the file
     * @throws RuntimeException if there is an error reading from the file
     */
    public static int readFile(File file, SimpleSynthesizer synthesizer, 
            BetterDynamicArray<TrackPanel> tracks, SongPanel song, int width, int height) {
        try (Scanner scanner = new Scanner(file)) {
            tracks.clear();
            song.clear();
            
            int tempo = scanner.nextInt();
            scanner.nextLine(); 
            
            int numTracks = scanner.nextInt();
            scanner.nextLine();
            
            for (int i = 0; i < numTracks; i++) {
                String trackIdentifier = scanner.nextLine();
                int trackNumber = scanner.nextInt();
                scanner.nextLine();
                
                int instrument = scanner.nextInt();
                scanner.nextLine();
                
                int volume = scanner.nextInt();
                scanner.nextLine();
                
                int trackLength = scanner.nextInt();
                scanner.nextLine();
                
                TrackPanel track = new TrackPanel(height, width, trackNumber, synthesizer);
                track.setInstrument(instrument);
                track.setVolume(volume);
                track.setLength(trackLength);
                track.setTempo(tempo);
                
                int eventCount = scanner.nextInt();
                scanner.nextLine();
                
                for (int j = 0; j < eventCount; j++) {
                    AudioEvent event = readEventBlock(scanner, synthesizer);
                    track.getSequencer().add(event);
                }
                
                tracks.add(track);
            }
            
            String songIdentifier = scanner.nextLine(); 
            int songLength = scanner.nextInt();
            scanner.nextLine();
            
            song.setLength(songLength);
            song.setTempo(tempo);
            
            int songEventCount = scanner.nextInt();
            scanner.nextLine();
            
            BetterDynamicArray<AudioEvent> songEvents = new BetterDynamicArray<>();
            for (int i = 0; i < songEventCount; i++) {
                AudioEvent event = readEventBlock(scanner, synthesizer);
                songEvents.add(event);
            }
            song.setEvents(songEvents);
            
            return tempo;
        } catch (Exception e) {
            throw new RuntimeException("Error reading file: " + e.getMessage());
        }
    }
    
    /**
     * Helper method to write an audio event block to the StringBuilder.
     * Writes the event type, name, time, channel, value, and duration.
     *
     * @param sb     The StringBuilder to append the event data to
     * @param event  The audio event to write
     */
    private static void writeEventBlock(StringBuilder sb, AudioEvent event) {
        sb.append(event.getType()).append("\n");
        sb.append(event.getName()).append("\n");
        sb.append(event.getTime()).append("\n");
        sb.append(event.getChannel()).append("\n");
        sb.append(event.getValue()).append("\n");
        sb.append(event.getDuration()).append("\n");
    }
    
    /**
     * Helper method to read an audio event block from the scanner.
     * Creates and returns the appropriate type of AudioEvent based on the event type read.
     *
     * @param scanner     The scanner to read event data from
     * @param synthesizer The synthesizer to use for creating audio events
     * @return           The created AudioEvent object
     * @throws RuntimeException if an unknown event type is encountered
     */
    private static AudioEvent readEventBlock(Scanner scanner, SimpleSynthesizer synthesizer) {
        String eventType = scanner.nextLine();
        String eventName = scanner.nextLine();
        int eventTime = scanner.nextInt();
        scanner.nextLine();
        int eventChannel = scanner.nextInt();
        scanner.nextLine();
        int value = scanner.nextInt();
        scanner.nextLine();
        int duration = scanner.nextInt();
        scanner.nextLine();
        
        switch (eventType) {
            case "note":
                return new NoteEvent(eventTime, eventName, eventChannel, duration, value, synthesizer);
            case "change":
                return new ChangeEvent(eventTime, eventName, eventChannel, value, synthesizer);
            case "track":
                return new TrackEvent(eventTime, eventName, eventChannel, duration, null); 
            default:
                throw new RuntimeException("Unknown event type: " + eventType);
        }
    }
}
