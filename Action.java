/** One recorded action (so it can be undone). */
class Action {
    String type;     // BUY, SELL, ADD_PLAYER, DELETE_PLAYER
    Player player;
    String text;     // readable description for the change log

    /** Creates an action record. */
    Action(String type, Player player, String text) {
        this.type = type;
        this.player = player;
        this.text = text;
    }
}
