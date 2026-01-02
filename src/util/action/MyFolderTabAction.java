package util.action;

public enum MyFolderTabAction {
     CREATE(1), OPEN(2), CHANGE_FOLDER(3), BACK(4), INVALID_OPTION(-1);
	
	private int option;
	
	MyFolderTabAction(int opt) {
		this.option = opt;
	}


	public static MyFolderTabAction getAction(int opt) {
		for(var action : values()) {
			if(action.option == opt)
				return action;
		}
		return INVALID_OPTION;
	}
}
