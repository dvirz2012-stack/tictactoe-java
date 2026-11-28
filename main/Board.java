package main;

import java.util.*;


public class Board {
    public static record StreakInfo(int streakLength, Coords nextCoordsInStreak) { }

    public static final int N = 4;
    public static final int K = 3;

    private Mark[][] cells;

    public Board() {
        cells = new Mark[N][N];
        for (Mark[] cell : cells) {
            Arrays.fill(cell, Mark.BLANK);
        }
    }

    public Mark getMarkAt(int row, int col) {
        if(row < 0 || row >= N || col < 0 || col >= N) {
            return null;
        }
        return cells[row][col];
    }

    public void setMarkAt(Coords coords, Mark mark){
        int row = coords.getCoords(0);
        int col = coords.getCoords(1);
        cells[row][col] = mark;
    }

    public GameStatus gameStatus() {
        int blankPigeonholesCount = 0;
        var xStreak = findLongestCompletableStreak(Mark.X);
        var oStreak = findLongestCompletableStreak(Mark.O);

        for (var info : xStreak) {
            if (info.streakLength() == K && info.nextCoordsInStreak() == null) {
                return GameStatus.X_VICTORY;
            }
        }

        for (var info : oStreak) {
            if (info.streakLength() == K && info.nextCoordsInStreak() == null) {
                return GameStatus.O_VICTORY;
            }
        }

        for (int row = 0; row < N; row++){
            for (int col = 0; col < N; col++){
                if (cells[row][col] == Mark.BLANK){
                    blankPigeonholesCount++;
                }
            }
        }

        if (blankPigeonholesCount == 0){
            return GameStatus.DRAW;
        }
        return GameStatus.IN_PROGRESS;
    }

    public Set<StreakInfo> findLongestCompletableStreak(Mark mark){
        Set<StreakInfo> results = new HashSet<>();
        int[][] directions = {{1 , 1} , {0 , 1} , {1 , 0}, {1 , -1}};
        int longestStreak = 0;
        boolean isCompletable = false;
        for (int row = 0; row < N; row++) {
            for (int col = 0; col < N; col++) {
                for (int[] direction : directions) {
                    List<Coords> blanksInStreaks = new ArrayList<>();
                    int rowc = direction[0];
                    int colc = direction[1];
                    int streakLen = 0;
                    int i;
                    for (i = 0; i < K; i++) {
                        int nextRow = row + i * rowc;
                        int nextCol = col + i * colc;
                        if (nextRow < 0 || nextRow >= N || nextCol < 0 || nextCol >= N) {
                            break;
                        }
                        int currRow = row + i * rowc;
                        int currCol = col + i * colc;
                        if (cells[currRow][currCol] == mark.other()) {
                            break;
                        }
                        if (cells[currRow][currCol] == Mark.BLANK) {
                            blanksInStreaks.add(new Coords(currRow, currCol));
                        } else if (cells[currRow][currCol] == mark)
                            streakLen++;
                    }
                    //if this streak had mark.other, or if no longer than the longest streak so far
                        if (i < K || streakLen < longestStreak || streakLen == 0) {
                            continue;
                        }

                        if (streakLen > longestStreak) {
                            longestStreak = streakLen;
                            results.clear();
                        }
                        for (var blank : blanksInStreaks) {

                            results.add(new StreakInfo(streakLen, blank));

                        }
                        if (blanksInStreaks.isEmpty() && streakLen == K) {
                            results.add(new StreakInfo(streakLen, null));
                        }
                    }
                }
            }
        return results;
    }

    public Board clone(){

        var board = new Board();
        for (int row = 0; row < N; row++){
            for (int col = 0; col < N; col++){
                board.cells[row][col] = cells[row][col];
            }
        }
        return board;
    }

    public static Board fromHashCode(int hash) {
        var board = new Board();

        for (int row = N - 1; row >= 0; row--){
            for (int col = N - 1; col >= 0; col--){
                int remainder = hash % 3;
                hash /= 3;

                board.cells[row][col] = switch (remainder) {
                    case 2 -> Mark.O;
                    case 1 -> Mark.X;
                    default -> Mark.BLANK;
                };
            }
        }
        return board;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (Mark[] row : cells) {
            for (Mark mark : row) {
                hash = switch (mark) {
                    case Mark.O -> hash * 3 + 2;
                    case Mark.X -> hash * 3 + 1;
                    case Mark.BLANK -> hash * 3;
                };
            }
        }
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof Board other))
            return false;

        for (int i = 0; i < cells.length; i++){
            if (Arrays.compare(cells[i], other.cells[i]) != 0){
                return false;
            }
        }
        return true;
        //return Arrays.compare(cells, other.cells, Arrays::compare) == 0;
    }
}
