package util;

public class User {
	private final int id;
	private String name;
	private String email;

	public User(int id, String name, String email) {
		this.id = id;
		this.name = name;
		this.email = email;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}

	// Setters
	public boolean setName(String name) {
		if (name != null) {
			this.name = name;
			return true;
		}
		return false;
	}

	public boolean setEmail(String email) {
		if (email != null) {
			this.email = email;
			return true;
		}
		return false;
	}
	
	
}