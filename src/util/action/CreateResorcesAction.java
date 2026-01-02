package util.action;

public enum CreateResorcesAction {
   CREATE_FILE(1),CREATE_FOLDER(2),BACK(3),INVALID_OPTION(-1);
	private int option;
	
	CreateResorcesAction(int opt) {
		this.option = opt;
	}


	public static CreateResorcesAction getAction(int opt) {
		for(var action : values()) {
			if(action.option == opt)
				return action;
		}
		return INVALID_OPTION;
	}
}
