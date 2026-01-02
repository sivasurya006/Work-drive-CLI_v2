package app.exception;

@SuppressWarnings("serial")
public class DuplicateResourceException extends Exception {
	public DuplicateResourceException(String msg) {
		super(msg);
	}
}
