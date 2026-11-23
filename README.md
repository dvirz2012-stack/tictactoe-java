# Tic-Tac-Toe in Java

Welcome! This is a console Tic-Tac-Toe game written in Java. You can play against a friend, challenge the computer, or sit back and let two computer players battle it out while you watch the numbers roll in :)

One of those players can even **learn** from its own games. It starts out clueless and gets better over time, just like the rest of us.

```
     0         1         2
          |         |
   X   X  |         |   OOO
0    X    |         |  O   O
   X   X  |         |   OOO
          |         |
 ---------+---------+----------
```

Yes, the X's and O's are big. We believe every move deserves to be seen.

## Features

- A big ASCII-art board in the terminal, with row and column numbers so nobody gets lost.
- Four player types that you can mix and match however you like:

  | Type | How it plays |
  |------|--------------|
  | `Input` | That's you. Type the coordinates of your move and hope for the best. |
  | `Random` | Picks a random empty cell. No strategy, only vibes. |
  | `Heuristic` | Blocks you when you are one move away from winning, and otherwise keeps building its own longest line. Rude, but effective. |
  | `Learning` | A simple reinforcement-learning player. It explores randomly at first, remembers which moves led to wins, losses and draws, and slowly starts choosing the moves with the best track record. |

- Tournament mode, which plays hundreds or thousands of games between two players without drawing the board and shows live win percentages. Great for settling arguments about which bot is the best :)

## Requirements

- **Java 21 or newer.** The code uses modern `switch` and `record` features, so older versions will complain.
- **[Gson](https://github.com/google/gson)**, a JSON library used by the `Learning` player. Download the `gson-x.y.z.jar` file and keep it somewhere you can find it. The IntelliJ project expects it at `~/Downloads/gson-2.14.0.jar`.

## How to Run

### In IntelliJ IDEA

Open the folder as a project, make sure the Gson jar is added as a library, and run `GameManager` for a single game or `Tournament` for many games.

### From the Command Line

First, compile the project. Replace the path with wherever your Gson jar lives:

```bash
javac -cp path/to/gson.jar -d out *.java util/*.java
```

On macOS and Linux, separate classpath entries with `:`. On Windows, use `;` instead.

**To play a single game:**

```bash
java -cp out:path/to/gson.jar GameManager
```

The game will ask you to choose a player type for X and for O (`Input`, `Random`, `Heuristic` or `Learning`). X always goes first, because someone has to.

**To run a tournament:**

```bash
java -cp out:path/to/gson.jar Tournament <player1> <player2> <rounds>
```

For example:

```bash
java -cp out:path/to/gson.jar Tournament heuristic random 1000
```

Player 1 plays X and player 2 plays O. The score updates live as the games run, and looks something like this:

```
heuristic: 97.65%, random: 0.30%
```

Whatever is missing from 100% ended in a draw.

## How to Enter a Move

When it's your turn as an `Input` player, type the **row** and then the **column** as a two-digit number with no space in between:

| You type | Cell |
|----------|------|
| `00` | Top left |
| `11` | Center |
| `12` | Middle row, right column |
| `22` | Bottom right |

If you pick a cell that is outside the board or already taken, the game will politely ask you to try again. Nice try though :)

## Sample Results

These come from one test run. Every run is a little different, since the players use randomness.

| Matchup | Rounds | Player 1 (X) wins | Player 2 (O) wins |
|---------|--------|-------------------|-------------------|
| Heuristic vs Random | 2,000 | 97.7% | 0.3% |
| Learning vs Random | 5,000 | 66.3% | 21.9% |
| Random vs Random | 2,000 | 58.3% | 29.2% |

Fun fact: even two random players are not equal. X wins about twice as often, simply because it gets to move first.

One thing to keep in mind is that the Learning player only improves during a single run. Every time the program starts, it forgets everything and starts again from zero. Poor guy.

## Project Structure

| File | Purpose |
|------|---------|
| `GameManager.java` | Runs a single game. Its `main` starts an interactive game. |
| `Tournament.java` | Runs many games between two players and prints the win rates. |
| `Board.java` | The 3×3 board, win and draw detection, and finding streaks. |
| `Mark.java`, `GameStatus.java`, `Coords.java` | The basic types: X, O and blank, the game result, and a cell position. |
| `IPlayer.java` | The interface that every player implements. |
| `InputPlayer.java`, `RandomPlayer.java`, `HeuristicPlayer.java`, `RLPlayer.java` | The four player types. |
| `PlayerFactory.java` | Creates a player from its name. |
| `IRenderer.java`, `ConsoleRenderer.java`, `VoidRenderer.java` | Draws the board, or skips drawing it during tournaments. |
| `util/` | Small helpers, such as `lerp` and a pair of floats. |
| `scores.json` | The moves from the last game played by the Learning player. |
| `Drafts.java`, `Terminology.txt` | Practice exercises and Java notes. Not part of the game, but part of the journey :) |

Enjoy the game, and may your diagonals always be complete!

Made by **Dan Nirel** and **Dvir** (You can search up **DanoGameLab** in your browser, it's really cool!) **:)**
