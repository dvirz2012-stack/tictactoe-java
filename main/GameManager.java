package main;

import players.IPlayer;
import players.PlayerFactory;
import rendering.ConsoleRenderer;
import rendering.IRenderer;

import java.io.IOException;
import java.util.*;
public class GameManager {
    private final IPlayer[] players;
    public static GameStatus currStatus;
    public GameManager(IPlayer[] players) {
        this.players = players;
    }

    public static void main(String[] args) throws IOException {
        IPlayer[] players = createPlayers();
        var gameStatus = new GameManager(players).runGame(new ConsoleRenderer());
        switch(gameStatus){
            case GameStatus.X_VICTORY:
                System.out.println("x won.");
                break; 
            
            case GameStatus.O_VICTORY:
                System.out.println("o won."); 
                break;
            case GameStatus.DRAW:
                System.out.println("The game has ended in a draw."); 
                break;
            case GameStatus.IN_PROGRESS:
                break;
        }
    }
    
    public GameStatus runGame(IRenderer renderer) throws IOException {
        Board board = new Board();

        Mark[] marks = new Mark[]{Mark.X , Mark.O};

        renderer.render(board);
        currStatus = GameStatus.IN_PROGRESS;
        for (int round = 0; currStatus == GameStatus.IN_PROGRESS ; round++){
            Coords coords = players[round % 2].playTurn(board);
            if(board.getMarkAt(coords.getCoords(0), coords.getCoords(1)) != Mark.BLANK) {
                System.err.printf("Player %s chose occupied coords %s", marks[round % 2], coords);
                renderer.render(board);
                System.exit(-1);
            }
            board.setMarkAt(coords, marks[round % 2]);
            renderer.render(board);
            currStatus = board.gameStatus();
        }
        for(var player : players)
            player.onGameEnd(currStatus);
        return currStatus;
    }

    private static IPlayer[] createPlayers() {
        Scanner scanner = new Scanner(System.in);
        PlayerFactory factory = new PlayerFactory();
        Mark[] marks = { Mark.X, Mark.O };
        IPlayer[] players = new IPlayer[marks.length];
        
        for (int i = 0; i < marks.length; i++) {
            Mark mark = marks[i];
            IPlayer player = null;
            while(player == null) {
                System.out.printf("Choose player type for %s (%s): ", mark, PlayerFactory.PLAYER_OPTIONS);
                String type = scanner.nextLine();
                player = factory.create(type, mark);
            }
            players[i] = player;

            player.setMark(mark);
        }
        return players;
    }
}

/*
1) delete "moves". train learning against itself. how does it play vs. input?
2) make heuristic non-deterministic. it still plays according to the exact same rules,
but when multiple options are equally good, it can potentially choose any of them.
3) what are the percentages of learning vs. heuristic?
4) does this improve the playing capabilites of the learning player against input?
*/


/*
primitives in java: basic built in types: char, int, double, float, bool, long

private void foo(int x) {
    x = 4;
}

int y = 5;
foo(y);

private void openBox(Box box) {
    box.open();
}

Box box = new Box();
openBox(box);

 HashMap<Integer, main.Board>
int y = 4;
Integer x = y;//(int)
int z = x;
x = null;
z = null;
 */