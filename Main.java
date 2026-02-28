import java.util.*;

public class Main {
    private static final int GRID_SIZE = 3;
    private int[][] goalState = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}};
    private static PriorityQueue<State> frontier = new PriorityQueue<>(Comparator.comparing(State::getFn)); // queue sorted by fn
    private static ArrayList<State> exploredSet = new ArrayList<>();

    /* inputs from menu options */
    public static int[][] generateRandomPuzzle() {

        int rows = 3;
        int cols = 3;

        List<Integer> numbers = Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8);
        Collections.shuffle(numbers);

        int[][] puzzle = new int[rows][cols];

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                puzzle[i][j] = numbers.get(i * 3 + j);
            }
        }

        if (!checkValidGrid(puzzle)) {
            System.out.println("Invalid puzzle, regenerating...");
            return generateRandomPuzzle();
        }

        System.out.println("Initial puzzle: ");
        printState(puzzle);
        return puzzle;

    }

    public static void getUserPuzzle(int[][] userPuzzle) {

        if (!checkValidGrid(userPuzzle)) {
            System.out.print("Your puzzle is unsolvable.");
        }
        System.out.print("Initial Puzzle: \n");
        printState(userPuzzle);

    }

    /* puzzle can only be solved if the number of inversions is odd */
    private static int countInversions(int[] arr) {
        int count = 0;
        for (int i = 0; i < 9; i++) {
            for (int j = i+1; j < 9; j++) {
                if (arr[j] > 0 && arr[i] > 0 && arr[i] > arr[j]) {
                    count++;
                }
            }
        }
        return count;
    }

    private static boolean checkValidGrid(int[][] grid) {
        int[] numbers = new int[9];
        int k = 0;

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                numbers[k++] = grid[i][j];
            }
        }
        int inversions = countInversions(numbers);
        return (inversions % 2 == 0);
    }

    /* status of the puzzle */
    private static void printState(int[][] current) {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                System.out.print(current[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println();
    }

    public boolean checkIfSolved(int[][] current, int[][] solution) {
        for(int i = 0; i < GRID_SIZE; i++) {
            for(int j = 0; j < GRID_SIZE; j++) {
                if (current[i][j] != solution[i][j]) {
                    return false;
                }
            }
        }
        return true;
    }

    /* puzzle solving logic */

    private int[][] moveTile(int[][] current, int x1, int y1, int x2, int y2) {
        int[][] nextGrid = new int[GRID_SIZE][];
        for (int i = 0; i < GRID_SIZE; i++) {
            nextGrid[i] = current[i].clone();
        }

        int temp = nextGrid[x1][y1];
        nextGrid[x1][y1] = nextGrid[x2][y2];
        nextGrid[x2][y2] = temp;

        return nextGrid;
    }

    private int calculateHeuristic(int[][] grid, int searchFunc) {
        int h_n = 0;
        switch (searchFunc) {
            // h1 function
            case 1:
                for (int i = 0; i < GRID_SIZE; i++) {
                    for (int j = 0; j < GRID_SIZE; j++) {
                        if (grid[i][j] != 0 && grid[i][j] != goalState[i][j]) {
                            h_n++;
                        }
                    }
                }
                break;
            // h2 function
            case 2:
                for (int i = 0; i < GRID_SIZE; i++) {
                    for (int j = 0; j < GRID_SIZE; j++) {
                        int target = grid[i][j];
                        if (target == 0) {
                            continue; // skip the blank
                        }
                        for (int k = 0; k < GRID_SIZE; k++) {
                            for (int s = 0; s < GRID_SIZE; s++) {
                                if (goalState[k][s] == target) {
                                    h_n += Math.abs(k-i) + Math.abs(s-j);
                                }
                            }
                        }
                    }
                }
                break;
            default:
                System.out.println("Please select a valid function, 1 or 2: ");
                break;
        }
        return h_n;
    }

    public void solvePuzzle(int[][] puzzle, int searchFunc) {

        // reset between runs
        frontier.clear();
        exploredSet.clear();

        long startTime = System.currentTimeMillis();
        int nodesExplored = 0;

        // find h_n for the start state
        int h_n = calculateHeuristic(puzzle, searchFunc);

        State start = new State(puzzle, 0, h_n, null);
        frontier.add(start);

        while(!frontier.isEmpty()) {
            State current = frontier.poll();

            if (checkIfSolved(current.getGrid(), goalState)) {
                long endTime = System.currentTimeMillis();

                System.out.println("Solved");
                List<int[][]> path = new ArrayList<>();
                State step = current;
                while (step != null) {
                    path.add(step.getGrid());
                    step = step.getParent();
                }
                Collections.reverse(path);
                int stepNumber = 1;
                for (int i = 1; i < path.size(); i++) {
                    System.out.println("Step: " + stepNumber);
                    printState(path.get(i));
                    stepNumber++;
                }

                System.out.println("Search cost: " + nodesExplored);
                System.out.println("Time taken: " + (endTime - startTime) + "ms");
                return;
            }
            exploredSet.add(current);
            for (State child : getFrontier(current, searchFunc)) {
                nodesExplored++;
                if (!containsChild(child)) {
                    frontier.add(child);
                }
            }



        }
        System.out.println("No solution found.");
    }

    /* frontier implementation, known states but not explored yet */
    private ArrayList<State> getFrontier(State current, int searchFunc) {
        int[][] moves = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // up down left right

        ArrayList<State> frontier = new ArrayList<>();
        int[][] currentState = current.getGrid();
        int g_n = current.getGn();
        int position_x = -1;
        int position_y = -1;

        // find where the empty space is
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (currentState[i][j] == 0) {
                    position_x = i;
                    position_y = j;
                }
            }
        }

        for (int[] move : moves) {
            int changeX = position_x + move[0];
            int changeY = position_y + move[1];

            if(changeX < 0 || changeX >= GRID_SIZE || changeY < 0 || changeY >= GRID_SIZE) {
                continue;
            }

            int[][] nextGrid = moveTile(currentState, changeX, changeY, position_x, position_y);
            int h_n = calculateHeuristic(nextGrid, searchFunc);
            frontier.add(new State(nextGrid, g_n+1, h_n, current));
        }
        return frontier;
    }

    /* explored set implementation, checks if we explored node already */
    private boolean containsChild(State state) {
        int[][] child = state.getGrid();

        // if next node is the same, it was already explored
        for (State next : exploredSet) {
            int[][] temp = next.getGrid();
            boolean identical = true;
            for (int i = 0; i < GRID_SIZE; i++) {
                for (int j = 0; j < GRID_SIZE; j++) {
                    if (child[i][j] != temp[i][j]) {
                        identical = false;
                    }
                }
            }
            if (identical) {
                return true;
            }
        }
        return false;
    }

    public static void menu() {
        Scanner sc = new Scanner(System.in);

        System.out.println("----- 8 Puzzle -----");
        System.out.println("1. Random 8 Puzzle");
        System.out.println("2. Enter your own 8 puzzle");
        System.out.println("3. Exit");
        System.out.println("Please choose an option 1-3.");

        int choice = sc.nextInt();
        int[][] userPuzzle = null;
        switch (choice) {
            case 1:
                userPuzzle = generateRandomPuzzle();
                break;
            case 2:
                userPuzzle = new int[3][3];
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        System.out.print("Please enter the number at index [" + i + "][" + j + "]:");
                        userPuzzle[i][j] = sc.nextInt();
                    }
                }
                getUserPuzzle(userPuzzle);
                break;
            case 3:
                System.out.println("Goodbye!");
                return;
            default:
                System.out.println("Please choose an option 1-3.");
                menu();
                return;
        }

        System.out.println("Choose heuristic: ");
        System.out.println("1. H1");
        System.out.println("2. H2");
        int heuristic = sc.nextInt();

        Main solver = new Main();
        solver.solvePuzzle(userPuzzle, heuristic);

    }
    public static void main(String[] args) {
        menu();
    }
}
