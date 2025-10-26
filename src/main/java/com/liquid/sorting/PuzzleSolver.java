package com.liquid.sorting;

import java.util.*;

/**
 * Класс для решения головоломки с жидкостями
 */
public class PuzzleSolver {
    
    /**
     * Проверяет, является ли состояние решенным
     */
    public static boolean isSolved(State state) {
        Set<Integer> completed = new HashSet<>();
        int numColors = 0;
        
        for (int i = 0; i < state.getNumTubes(); i++) {
            int count = state.getTubeCount(i);
            if (count == 0) continue;
            if (count != state.getTubeCapacity()) return false;
            
            int color = state.getTubes()[i][0];
            for (int j = 0; j < state.getTubeCapacity(); j++) {
                if (state.getTubes()[i][j] != color) return false;
            }
            
            if (completed.contains(color)) return false;
            completed.add(color);
            numColors++;
        }
        
        // Проверяем что все цвета решены
        return numColors == 8; // 8 различных цветов для упрощенной версии
    }
    
    /**
     * Поиск решения через DFS
     */
    public static List<int[]> solveWithDFS(State initialState, int maxDepth) {
        return dfsSearch(initialState, maxDepth, new HashSet<>());
    }
    
    private static List<int[]> dfsSearch(State state, int remainingDepth, Set<String> visited) {
        if (remainingDepth <= 0) return null;
        if (isSolved(state)) return new ArrayList<>();
        
        String key = state.encode();
        if (visited.contains(key)) return null;
        visited.add(key);
        
        for (int from = 0; from < state.getNumTubes(); from++) {
            if (state.getTubeCount(from) == 0) continue;
            
            int topColor = state.getTopColor(from);
            int sequence = state.getTopSequence(from);
            
            for (int to = 0; to < state.getNumTubes(); to++) {
                if (from == to || state.getTubeCount(to) == state.getTubeCapacity()) continue;
                
                int topTarget = state.getTopColor(to);
                if (topTarget != -1 && topTarget != topColor) continue;
                
                int amount = Math.min(sequence, state.getTubeCapacity() - state.getTubeCount(to));
                if (amount <= 0) continue;
                
                State newState = state.makeMoveNew(from, to, amount);
                List<int[]> result = dfsSearch(newState, remainingDepth - 1, visited);
                
                if (result != null) {
                    List<int[]> path = new ArrayList<>();
                    path.add(new int[]{from, to});
                    path.addAll(result);
                    return path;
                }
            }
        }
        
        return null;
    }
    
    /**
     * Поиск решения через BFS
     */
    public static List<int[]> solveWithBFS(State initialState) {
        Queue<State> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        
        queue.add(initialState);
        visited.add(initialState.encode());
        
        int processed = 0;
        while (!queue.isEmpty() && processed < 10000) {
            State current = queue.poll();
            processed++;
            
            if (isSolved(current)) {
                List<int[]> path = reconstructPath(current);
                System.out.println("BFS: processed " + processed + " states");
                return path;
            }
            
            for (int from = 0; from < current.getNumTubes(); from++) {
                if (current.getTubeCount(from) == 0) continue;
                
                int topColor = current.getTopColor(from);
                int sequence = current.getTopSequence(from);
                
                for (int to = 0; to < current.getNumTubes(); to++) {
                    if (from == to || current.getTubeCount(to) == current.getTubeCapacity()) continue;
                    
                    int topTarget = current.getTopColor(to);
                    if (topTarget != -1 && topTarget != topColor) continue;
                    
                    int amount = Math.min(sequence, current.getTubeCapacity() - current.getTubeCount(to));
                    if (amount <= 0) continue;
                    
                    State newState = current.makeMoveNew(from, to, amount);
                    String key = newState.encode();
                    
                    if (!visited.contains(key)) {
                        visited.add(key);
                        newState.setParent(current);
                        newState.setMove(from, to);
                        queue.add(newState);
                    }
                }
            }
        }
        
        return null;
    }
    
    /**
     * Восстанавливает путь от конечного состояния до начального
     */
    private static List<int[]> reconstructPath(State goal) {
        List<int[]> path = new ArrayList<>();
        State current = goal;
        
        while (current.getMove() != null) {
            path.add(current.getMove());
            current = current.getParent();
        }
        
        Collections.reverse(path);
        return path;
    }
    
    /**
     * Преобразует массив начальных данных в состояние
     */
    public static State createInitialState(int[][] initialData, int numTubes, int tubeCapacity) {
        int[][] tubes = new int[numTubes][tubeCapacity + 1];
        
        for (int i = 0; i < numTubes; i++) {
            int count = 0;
            for (int j = 0; j < tubeCapacity; j++) {
                if (initialData[i][j] != 0) {
                    tubes[i][count++] = initialData[i][j];
                }
            }
            tubes[i][tubeCapacity] = count;
        }
        
        return new State(tubes, numTubes, tubeCapacity);
    }
}

