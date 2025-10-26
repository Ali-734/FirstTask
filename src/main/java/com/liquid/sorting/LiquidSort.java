package com.liquid.sorting;

import java.util.List;

/**
 * Главный класс для запуска программы
 */
public class LiquidSort {
    
    public static void main(String[] args) {
        long startTime = System.currentTimeMillis();
        
        // Параметры головоломки: 10 пробирок, 8 цветов
        int numTubes = 10;
        int tubeCapacity = 4;
        
        // Начальная конфигурация
        int[][] initialData = new int[][] {
            {1, 1, 2, 2},  // Цвета 1 и 2
            {3, 3, 4, 4},  // Цвета 3 и 4
            {5, 5, 6, 6},  // Цвета 5 и 6
            {7, 7, 8, 8},  // Цвета 7 и 8
            {1, 2, 3, 4},  // Смешанные
            {5, 6, 7, 8},  // Смешанные
            {2, 1, 4, 3},  // Смешанные
            {6, 5, 8, 7},  // Смешанные
            {0, 0, 0, 0},  // Пустая
            {0, 0, 0, 0}   // Пустая
        };
        
        // Создаем начальное состояние
        State initialState = PuzzleSolver.createInitialState(initialData, numTubes, tubeCapacity);
        
        // Выводим начальную конфигурацию
        printConfiguration(initialState, "Initial configuration");
        
        // Ищем решение
        System.out.println("\nSearching for solution...");
        List<int[]> moves = PuzzleSolver.solveWithDFS(initialState, 30);
        long elapsedTime = System.currentTimeMillis() - startTime;
        
        // Если DFS не нашел решение, пробуем BFS
        if (moves == null) {
            System.out.println("DFS didn't find solution. Trying BFS...");
            moves = PuzzleSolver.solveWithBFS(initialState);
            elapsedTime = System.currentTimeMillis() - startTime;
        }
        
        // Выводим результат
        printResult(moves, elapsedTime);
    }
    
    /**
     * Выводит текущую конфигурацию пробирок
     */
    private static void printConfiguration(State state, String title) {
        System.out.println(title + ":");
        for (int i = 0; i < state.getNumTubes(); i++) {
            System.out.print("Tube " + i + ": ");
            int count = state.getTubeCount(i);
            for (int j = 0; j < count; j++) {
                System.out.print(state.getTubes()[i][j] + " ");
            }
            System.out.println();
        }
    }
    
    /**
     * Выводит результат поиска решения
     */
    private static void printResult(List<int[]> moves, long timeElapsed) {
        if (moves == null) {
            System.out.println("\nSolution not found.");
        } else {
            System.out.println("\n✓ Solution found in " + timeElapsed + " ms with " + moves.size() + " moves:");
            System.out.println("Moves (from, to):");
            
            for (int i = 0; i < moves.size(); i++) {
                System.out.print("(" + moves.get(i)[0] + "," + moves.get(i)[1] + ") ");
                if ((i + 1) % 8 == 0) System.out.println();
            }
            
            System.out.println("\n");
        }
    }
}
