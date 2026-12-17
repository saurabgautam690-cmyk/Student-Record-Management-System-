/** Thrown when a requested student ID does not exist. */
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String id) { super("No record found with ID: " + id); }
}
