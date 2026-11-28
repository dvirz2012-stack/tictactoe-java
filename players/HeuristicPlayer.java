package players;

import main.*;
import players.rl.RLPlayer;

import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;

public class HeuristicPlayer implements IPlayer {
    private final Mark mark;
    private final Random random = new Random();
    private final IPlayer randomPlayer = new RandomPlayer();


    public HeuristicPlayer(Mark mark) { this.mark = mark; }
    @Override
    public Coords playTurn(Board board) throws IOException {
        List<Coords> bestCoords = new ArrayList<>();
        int maxLength = 0;
        var streakInfos = Stream.concat(board.findLongestCompletableStreak(mark).stream(),
                board.findLongestCompletableStreak(mark.other()).stream()).toList();

        for (var streakInfo : streakInfos) {
            if (streakInfo.streakLength() > maxLength) {
                maxLength = streakInfo.streakLength();
                bestCoords.clear();
                bestCoords.add(streakInfo.nextCoordsInStreak());
            } else if (streakInfo.streakLength() == maxLength) {
                bestCoords.add(streakInfo.nextCoordsInStreak());
            }
        }

        if (bestCoords.isEmpty()) {
            return randomPlayer.playTurn(board);
        }

        return bestCoords.get(random.nextInt(bestCoords.size()));

    }
}