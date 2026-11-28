package main;

import players.IPlayer;
import players.PlayerFactory;
import rendering.ConsoleRenderer;
import rendering.VoidRenderer;

import java.io.IOException;

class GameArguments {
    public boolean shouldPrint;
    IPlayer[] players;
    String[] playerDescriptions;
    int roundsCount;
}

public class Tournament {
    public static void main(String[] args) throws IOException {
        var gameArgs = parseArgs(args);
        int rounds = gameArgs.roundsCount;
        int playerOneCount = 0;
        int playerTwoCount = 0;
        int drawCount = 0;
        String player1Str = gameArgs.playerDescriptions[0];
        String player2Str = gameArgs.playerDescriptions[1];
        if(player1Str.equals(player2Str)) {
            player1Str = "player 1";
            player2Str = "player 2";
        }

        for(int roundIdx = 0 ; roundIdx < rounds ; roundIdx++) {
            var gameManager = new GameManager(gameArgs.players);
            gameManager.runGame(gameArgs.shouldPrint ? new ConsoleRenderer() : new VoidRenderer());
            switch(GameManager.currStatus){
                case GameStatus.X_VICTORY -> playerOneCount++;
                case GameStatus.O_VICTORY -> playerTwoCount++;
                default -> drawCount++;
            }
            System.out.printf("%s: %.2f%%, %s: %.2f%%, draws: %.2f%% \r",
                    player1Str, 100f*playerOneCount/rounds,
                    player2Str, 100f*playerTwoCount/rounds,
                    drawCount*100f/rounds);
        }
        gameArgs.players[0].onTournamentEnd(playerOneCount, playerTwoCount, drawCount);
        gameArgs.players[1].onTournamentEnd(playerTwoCount, playerOneCount, drawCount);
    }

    private static GameArguments parseArgs(String[] args) {
        if(args.length != 4)
        {
            System.err.println("Usage: <player 1> <player 2> <rounds count> <print/noPrint>");
            System.exit(1);
        }
        //get the players and number of rounds from args
        //use the factory to get the two players. if the type is invalid, print so and exit.
        //parse the number of rounds - if an invalid positive number - print error and exit.\
        GameArguments gameArguments = new GameArguments();
        var factory = new PlayerFactory();
        IPlayer[] players = { factory.create(args[0], Mark.X), factory.create(args[1], Mark.O) };
        gameArguments.playerDescriptions = factory.getPlayerDescriptions(args[0], args[1]);
        gameArguments.players = players;
        try {
            gameArguments.roundsCount = Integer.parseInt(args[2]);
        } catch(NumberFormatException e) {
            System.err.println("Illegal number of rounds.");
            System.exit(1);
        }
        switch(args[3].toLowerCase())
        {
            case "print":
                gameArguments.shouldPrint = true;
                break;
            case "noprint":
                gameArguments.shouldPrint = false;
                break;
            default:
                System.err.println("4th argument should be print/noPrint");
                break;
        }

        if (players[0] == null || players[1] == null){
            if(players[0] != null)
                System.err.println("Invalid player 2");
            else if(players[1] != null)
                System.err.println("Invalid player 1");
            else
                System.err.println("Invalid player 1 and player 2 types");
            System.exit(1);
        }
        return gameArguments;
    }
}
