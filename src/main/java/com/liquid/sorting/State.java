package com.liquid.sorting;

import java.util.Arrays;

/**
 * Класс для представления состояния головоломки
 */
public class State {
    private final int[][] tubes;
    private final int numTubes;
    private final int tubeCapacity;
    private final int hashCode;
    private State parent;
    private int[] move;
    
    public State(int[][] tubes, int numTubes, int tubeCapacity) {
        this.numTubes = numTubes;
        this.tubeCapacity = tubeCapacity;
        this.tubes = new int[numTubes][];
        for (int i = 0; i < numTubes; i++) {
            this.tubes[i] = tubes[i].clone();
        }
        this.hashCode = computeHashCode();
    }
    
    public State(State other) {
        this.numTubes = other.numTubes;
        this.tubeCapacity = other.tubeCapacity;
        this.tubes = new int[numTubes][];
        for (int i = 0; i < numTubes; i++) {
            this.tubes[i] = other.tubes[i].clone();
        }
        this.hashCode = computeHashCode();
    }
    
    private int computeHashCode() {
        int hash = 17;
        for (int i = 0; i < numTubes; i++) {
            hash = hash * 31 + Arrays.hashCode(tubes[i]);
        }
        return hash;
    }
    
    public int[][] getTubes() {
        return tubes;
    }
    
    public int getNumTubes() {
        return numTubes;
    }
    
    public int getTubeCapacity() {
        return tubeCapacity;
    }
    
    public State getParent() {
        return parent;
    }
    
    public void setParent(State parent) {
        this.parent = parent;
    }
    
    public int[] getMove() {
        return move;
    }
    
    public void setMove(int from, int to) {
        this.move = new int[]{from, to};
    }
    
    public int getTubeCount(int tubeIndex) {
        return tubes[tubeIndex][tubeCapacity];
    }
    
    public int getTopColor(int tubeIndex) {
        int count = getTubeCount(tubeIndex);
        if (count == 0) return -1;
        return tubes[tubeIndex][count - 1];
    }
    
    public int getTopSequence(int tubeIndex) {
        int count = getTubeCount(tubeIndex);
        if (count == 0) return 0;
        
        int topColor = getTopColor(tubeIndex);
        int sequence = 1;
        for (int i = count - 2; i >= 0; i--) {
            if (tubes[tubeIndex][i] == topColor) {
                sequence++;
            } else {
                break;
            }
        }
        return sequence;
    }
    
    public void makeMove(int from, int to, int amount) {
        int topColor = getTopColor(from);
        int fromCount = tubes[from][tubeCapacity];
        int toCount = tubes[to][tubeCapacity];
        
        for (int i = 0; i < amount; i++) {
            // Добавляем в целевую пробирку
            tubes[to][toCount + i] = topColor;
            
            // Убираем из исходной пробирки
            fromCount--;
        }
        
        tubes[to][tubeCapacity] = toCount + amount;
        tubes[from][tubeCapacity] = fromCount;
    }
    
    public State makeMoveNew(int from, int to, int amount) {
        State newState = new State(this);
        newState.makeMove(from, to, amount);
        return newState;
    }
    
    public String encode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < numTubes; i++) {
            for (int j = 0; j < tubes[i][tubeCapacity]; j++) {
                sb.append(tubes[i][j]).append(',');
            }
            sb.append(';');
        }
        return sb.toString();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        State state = (State) o;
        return hashCode == state.hashCode && Arrays.deepEquals(tubes, state.tubes);
    }
    
    @Override
    public int hashCode() {
        return hashCode;
    }
}

