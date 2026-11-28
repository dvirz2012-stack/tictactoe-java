package players.rl;

import main.*;
import players.IPlayer;
import players.RandomPlayer;
import util.FloatPair;
import util.MathExtension;
import com.google.gson.*;

import java.io.IOException;
import java.util.*;

public class RLPlayer implements IPlayer {
    //==== types ====
    private static record Choice(main.Board board, Coords coords) { }
    private static record MoveInfo(int boardHash, int row, int col, Float score) {

        public String showMoveInfo() {
            if (score > 0) ////change to String.format
                return "[ Move On: row " + row + " column " + col + " ] On board " + boardHash + " Score: " + score;
            else if (score < 0)
                return "[ Move On: row " + row + " column " + col + " ] On board " + boardHash + ": resulted in a loss or draw. Score: " + score;

            return "";

        }
    }

    //==== constants ====
    private static final float LEARN_DECAY = .5f;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    //==== private fields ====
    private final RlIo io = new RlIo();
    private final Mark mark;
    private Map<main.Board, Map<Coords, FloatPair>> moveScores;
    private final List<Choice> history = new ArrayList<>();
    private final IPlayer explorationPlayer;
    private final Random random = new Random();
    private final String scoresFilepath;

    /*the class needs:
    * file that saves all scores for all moves for all boards
    * save the history of the current game
     */

    //==== static methods ====

    public static IPlayer create(Mark mark, String args) {
        //calculations show that for N=6 the hard disk requirements would be too big
        if(Board.N >= 6)
            return null;

        Map<main.Board, Map<Coords, FloatPair>> moveScores = null;
        var io = new RlIo();
        try {
            moveScores = io.readScores(args);
        } catch(IOException _) {
            if(!io.verify(args))
                return null;
        }
        return new RLPlayer(mark, moveScores, args);
    }

    //==== public methods ====


    @Override
    public Coords playTurn(main.Board board) throws IOException {
        float timesPlayedCurrBoard = 0;
        var movesForBoard = moveScores.getOrDefault(board, null);
        if (movesForBoard != null) {
            for (Coords c : movesForBoard.keySet()) {
                var currMoveCount = movesForBoard.get(c).num2();
                timesPlayedCurrBoard += currMoveCount;
            }
        }

        float explorationChance = MathExtension.lerp(1, 0, (float) (timesPlayedCurrBoard + 1) / (1000 * main.Board.N));
        boolean exploreOrExploit = random.nextFloat() < explorationChance;
        Coords coords;
        if(exploreOrExploit)
            coords = explorationPlayer.playTurn(board);
        else
            coords = chooseBestMove(board);
        history.add(new Choice(board.clone(), coords));

        ////main.Board b = new main.Board();
        ////b.setMarkAt(new main.Coords(0, 0), main.Mark.X);
        ////b.setMarkAt(new main.Coords(0, 2), main.Mark.O);
        ////b.setMarkAt(new main.Coords(2, 2), main.Mark.O);
        ////b.setMarkAt(new main.Coords(1, 1), main.Mark.X);
        ////b.setMarkAt(new main.Coords(1, 0), main.Mark.X);
        ////if (board.equals(b)){
        ////    int x = 3;
        ////}


        return coords;

    }

    @Override
    public void onGameEnd(GameStatus finalStatus) {
        float learningWeight = 1f;
        for(int i = history.size() - 1 ; i >= 0 ; i--) {
            var choice = history.get(i);
            var row = choice.coords.getCoords(0);
            var col = choice.coords.getCoords(1);
            var boardHash = choice.board.hashCode();
            var boardChoices = moveScores.putIfAbsent(choice.board, new HashMap<>());
            if(boardChoices == null)
                boardChoices = moveScores.get(choice.board);
            var currChoiceScore = boardChoices.putIfAbsent(choice.coords, new FloatPair(0f, 0f));

            if (currChoiceScore == null){
                currChoiceScore = new FloatPair(0f, 0f);
            }
            var floatPairForCoords = getFloatPairForCoords(finalStatus, learningWeight, currChoiceScore);
            boardChoices.put(choice.coords, floatPairForCoords);
            learningWeight *= LEARN_DECAY;
        }
        history.clear();
    }

    public void onTournamentEnd(int gamesWon, int gamesLost, int gamesDraw)
    {
        try {
            io.writeScores(scoresFilepath, moveScores);
        } catch(IOException _) {
            System.err.printf("Failed to write to file '%s'\n", moveScores);
        }
    }

    private FloatPair getFloatPairForCoords(GameStatus finalStatus, float learningWeight, FloatPair currChoiceScore) {
        var contributionToScore = 0f;
        boolean isWin = (finalStatus == GameStatus.O_VICTORY && mark == Mark.O) ||
                (finalStatus == GameStatus.X_VICTORY && mark == Mark.X);
        boolean isLose = !isWin && finalStatus != GameStatus.DRAW;
        if(isWin)
            contributionToScore = 1f * learningWeight;
        else if(isLose) //then we lost
            contributionToScore = -1f * learningWeight;
        else //then draw
            contributionToScore = -.5f * learningWeight;
        var floatPairForSumming = new FloatPair(currChoiceScore.num1() + contributionToScore
                , currChoiceScore.num2() + 1);
        return floatPairForSumming;
    }

    //==== private methods =====

    private RLPlayer(Mark mark, Map<Board, Map<Coords, FloatPair>> moveScores, String scoresFilepath) {
        this.mark = mark;
        this.scoresFilepath = scoresFilepath;
        explorationPlayer = new RandomPlayer();
        this.moveScores = moveScores != null ? moveScores : new HashMap<>();
    }

    private Coords chooseBestMove(main.Board board) throws IOException {
        var movesForBoard = moveScores.getOrDefault(board, null);
        if (movesForBoard == null) {
            return explorationPlayer.playTurn(board);
        }
        Coords bestMove = null;
        float bestMoveScore = Float.NEGATIVE_INFINITY;
        for (Coords c : movesForBoard.keySet()) {
            var currMoveAvg = floatPairAvg(movesForBoard.get(c));
            if (bestMoveScore < currMoveAvg) {
                bestMoveScore = currMoveAvg;
                bestMove = c;
            }
        }
        return bestMove;
    }

    private static float floatPairAvg(FloatPair pair) { return pair.num1() / pair.num2(); }
}
