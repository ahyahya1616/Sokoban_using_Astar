import java.util.*;

public class SokobanSolver {

    // --- SYMBOLES DU JEU ---
    public static final char WALL = '■';
    public static final char TARGET = 'T';
    public static final char PLAYER = '@';
    public static final char FLOOR = '□';
    public static final char PLAYER_ON_TARGET = '+';

    // Symboles de caisses selon l’énoncé
    public static final char BOX = '$';
    public static final char BOX_ON_TARGET = '*';

    public static final Set<Character> ALL_BOX_SYMBOLS =
            new HashSet<>(Arrays.asList('$', '*'));


    public static final int[][] DIRS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    public static final String[] DIR_NAMES = {"UP", "DOWN", "LEFT", "RIGHT"};

    // --------- METHODES PRINCIPALES ------------------

    public static void solve(String[] level, String name) {
        long startTime = System.currentTimeMillis();
        SokobanState initialState = new SokobanState(level);
        if (initialState.isGoal()) {
            System.out.println(name + " : Déjà résolu!");
            return;
        }

        PriorityQueue<SokobanState> openList = new PriorityQueue<>(Comparator.comparingInt(s -> s.f_cost));
        Set<String> closedList = new HashSet<>();
        openList.add(initialState);

        int exploredNodes = 0;

        while (!openList.isEmpty()) {
            SokobanState current = openList.poll();
            exploredNodes++;

            if (closedList.contains(current.getUniqueKey())) continue;

            if (current.isGoal()) {
                long endTime = System.currentTimeMillis();
                System.out.println("\n" + name + " - Solution trouvée!");
                System.out.println("Temps de résolution: " + (endTime - startTime) + " ms");
                System.out.println("Nombre de nœuds explorés par A*: " + exploredNodes);
                printSolution(current, initialState);
                return;
            }

            closedList.add(current.getUniqueKey());

            for (SokobanState nextState : current.generateSuccessors()) {
                if (!closedList.contains(nextState.getUniqueKey())) {
                    openList.add(nextState);
                }
            }
        }
        System.out.println("\n" + name + " - Solution non trouvée!");
    }

    private static void printSolution(SokobanState goalState, SokobanState initialState) {
        LinkedList<SokobanState> solutionStates = new LinkedList<>();
        SokobanState current = goalState;

        while (current != null) {
            solutionStates.addFirst(current);
            current = current.parent;
        }

        System.out.println("Longueur de la solution en coût g (tous mouvements): " + goalState.g_cost);
        System.out.println("Chemin complet (MOVE et PUSH) avec visualisation:");

        System.out.println("\n--- ÉTAT INITIAL ---");
        displayBoard(initialState.board);

        int step = 0;
        // On commence à 1 pour la première action (le premier état de solutionStates est l'état initial)
        for (int i = 1; i < solutionStates.size(); i++) {
            SokobanState s = solutionStates.get(i);
            if (s.action != null) {
                step++;
                System.out.println("\nStep " + step + " - " + s.action + " (g=" + s.g_cost + ", h=" + s.h_cost + ", f=" + s.f_cost + ")");
                displayBoard(s.board);
            }
        }
        System.out.println("\n--- FIN DE LA SOLUTION ---");
    }

    private static void displayBoard(char[][] board) {
        for (char[] row : board) {
            for (char cell : row) System.out.print(cell);
            System.out.println();
        }
    }

    public static boolean isValid(int r, int c, int rows, int cols) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    public static boolean isBoxSymbol(char c) {
        return ALL_BOX_SYMBOLS.contains(c);
    }

    public static char getBoxName(char c) {
        return c;
    }

}
