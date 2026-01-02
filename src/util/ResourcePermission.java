package util;

public enum ResourcePermission {
	VIEW(1), WRITE(2), SHARE(3), INVALID_OPTION(-1);

	private int option;

	ResourcePermission(int opt) {
		this.option = opt;
	}

	public static ResourcePermission getAction(int opt) {
		for (var action : values()) {
			if (action.option == opt)
				return action;
		}
		return INVALID_OPTION;
	}
}
