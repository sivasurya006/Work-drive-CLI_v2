package util.action;

public enum HomeAction {
	
	MY_FOLDER(1), SHARED_WITH_ME(2), SHARED_BY_ME(3), LOGOUT(4), EXIT(5), INVALID_OPTION(-1);
	
	private int option;
	
	HomeAction(int opt) {
		this.option = opt;
	}


	public static HomeAction getAction(int opt) {
		for(var action : values()) {
			if(action.option == opt)
				return action;
		}
		return INVALID_OPTION;
	}
}
