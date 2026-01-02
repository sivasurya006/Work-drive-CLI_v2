package util.action;

public enum SharedByMeAction {

    OPEN(1),
    SHOW_ALL_FILES(2),
    VIEW_ALL_SHARED_MEMBERS(3),
    UPDATE_PERMISSION(4),
    STOP_SHARE(5),
    BACK(6),
    INVALID_OPTION(-1);

    private int option;

    SharedByMeAction(int opt) {
        this.option = opt;
    }

    public static SharedByMeAction getAction(int opt) {
        for (var action : values()) {
            if (action.option == opt)
                return action;
        }
        return INVALID_OPTION;
    }
}
