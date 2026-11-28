package players.rl;

import main.Board;
import main.Coords;
import util.FloatPair;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

class RlIo {
    public void writeScores(String filename,
                            Map<main.Board, Map<Coords, FloatPair>> moveScores) throws IOException {
        //        try (FileWriter writer = new FileWriter(prevScoresFilepath)){
//            GSON.toJson(history, writer);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
        try (var dos = new DataOutputStream(new FileOutputStream(filename))) {
            dos.writeByte(Board.N);
            dos.writeInt(moveScores.size());
            for (Board b : moveScores.keySet()) {
                var movesForB = moveScores.get(b);
                dos.writeInt(movesForB.size());
                dos.writeInt(b.hashCode());
                for (Coords c : movesForB.keySet()) {
                    //row will be in left 4 bits, col in right 4 bits
                    byte coords = (byte)((c.getCoords(0) << 4) + c.getCoords(1));
                    dos.writeByte(coords);
                    dos.writeFloat(movesForB.get(c).num1());
                    dos.writeFloat(movesForB.get(c).num2());
                }
            }
        }
    }

    ////change reading to first read N, and then read coords correctly.
    ////if the read N is not Board.N, throw IllegalArg
    public Map<Board, Map<Coords, FloatPair>> readScores(String filename) throws IOException, IllegalArgumentException {
        var moveScoresBuilder = new HashMap<Board, Map<Coords, FloatPair>>();
        try (var dis = new DataInputStream(new FileInputStream(filename))) {
            var n = dis.readByte();
            if (n != (byte)Board.N)
                throw new IllegalArgumentException();
            int moveScoresSize = dis.readInt();
            for (int board = 0; board < moveScoresSize; board++) {
                int movesCountForThisBoard = dis.readInt();
                int currBoardHash = dis.readInt();
                var currBoard = Board.fromHashCode(currBoardHash);
                for (int putCoordsAndFloat = 0; putCoordsAndFloat < movesCountForThisBoard; putCoordsAndFloat++) {
                    var currCoordsByte = dis.readByte();
                    int currRow = (currCoordsByte >> 4);
                    int currCol = currCoordsByte & 0x0F;
                    var currCoords = new Coords(currRow, currCol);
                    float currFloatPairSum = dis.readFloat();
                    float currFloatPairCount = dis.readFloat();
                    var currFloatPair = new FloatPair(currFloatPairSum, currFloatPairCount);
                    var boardChoices = moveScoresBuilder.computeIfAbsent(currBoard, k -> new HashMap<>());
                    boardChoices.put(currCoords, currFloatPair);
                }
            }
        }
        return moveScoresBuilder;
    }

    public boolean verify(String filepath) {
        //scenarios:
        // path is legal and file exists and regular and can be read => wouldn't have gotten here, read would have been successful
        // path is legal and file exists and regular and can't be read => X
        // path is legal and file exists and is not regular (shortcut etc.) or is directory => X
        // path is legal and file doesn't exist AND can't be created => X
        // path is legal and file doesn't exist AND can be created => V
        // path is illegal => X
        var path = Path.of(filepath);
        boolean exists = Files.exists(path);
        //note we reached verify if read has failed.
        //thus, if the read failed but the file does exist, then we cannot use it.
        if(exists)
            return false;
        //here we know the path doesn't exist
        try {
            Files.createFile(path);
        } catch (IOException e) {
            return false; //then file doesn't exist but cannot be created
        }
        //then file doesn't exist but can be created
        return true;
    }
}
