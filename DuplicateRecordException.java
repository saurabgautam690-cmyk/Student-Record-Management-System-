/** Thrown when adding a student whose ID already exists. */
public class DuplicateRecordException extends Exception {
    public DuplicateRecordException(String id) { super("A record with ID " + id + " already exists."); }
}
