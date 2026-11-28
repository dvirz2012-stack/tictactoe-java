package main;

import java.util.Objects;

public record Coords(int row, int col) {

    public int getCoords(int dim){
        if (dim == 0){
            return this.row;
        } else if (dim == 1){
            return this.col;
        }
        throw new IllegalArgumentException("dim must be 0 or 1");
    }

    @Override
    public int hashCode(){
        return Objects.hash(row, col);
    }

    @Override
    public boolean equals(Object obj){
        if (!(obj instanceof Coords(int row1, int col1))){
            return false;
        }
        return row1 == row && col1 == col;
    }

    @Override
    public String toString() {
        return String.format("(%d, %d)", row, col);
    }
}