package players;

import main.Mark;
import players.rl.RLPlayer;

public class PlayerFactory {
    public static final String PLAYER_OPTIONS = "Input / Random / Heuristic / Learning";
    private static final String PLAYER_ARGS_SEPARATOR = ";";

    /**
     * @param playerString one of the player types. Potential arguments for the type can
     *                   be supplied after the name, separated by semicolons.
     * @param mark the player's mark
     * @return a new player object
     */
    public IPlayer create(String playerString, Mark mark) {
        var args = playerString.split(PLAYER_ARGS_SEPARATOR);
        if(args.length < 1)
            return null;
        var playerType = args[0];
        return switch (playerType.toLowerCase()) {
            case "input" -> new InputPlayer(mark);
            case "random" -> new RandomPlayer();
            case "heuristic" -> new HeuristicPlayer(mark);
            case "learning" -> args.length < 2 ? null : RLPlayer.create(mark, args[1]);
            default -> null;
        };
    }

    public String[] getPlayerDescriptions(String arg0, String arg1) {
        return new String[]{
                arg0.toLowerCase().split(PLAYER_ARGS_SEPARATOR)[0],
                arg1.toLowerCase().split(PLAYER_ARGS_SEPARATOR)[0]
        };
    }
}