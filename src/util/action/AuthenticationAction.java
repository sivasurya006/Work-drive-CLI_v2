package util.action;

public enum AuthenticationAction {
	SIGNIN(1), SIGNUP(2),INVALID_OPTION(-1);
	
	private int option;
	
	AuthenticationAction(int opt) {
		this.option = opt;
	}


	public static AuthenticationAction getAction(int opt) {
		for(var action : values()) {
			if(action.option == opt)
				return action;
		}
		return INVALID_OPTION;
	}
}
