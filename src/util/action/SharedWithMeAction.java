package util.action;

public enum SharedWithMeAction {

	OPEN(1),BACK(2), INVALID_OPTION(-1);

	private int option;

	SharedWithMeAction(int opt) {
		this.option = opt;
	}

	public static SharedWithMeAction getAction(int opt) {
		for (var action : values()) {
			if (action.option == opt)
				return action;
		}
		return INVALID_OPTION;
	}

}
