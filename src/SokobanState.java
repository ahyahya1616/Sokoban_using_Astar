import java.util.*;

class SokobanState {

    private static char[][] STATIC_BOARD;
    private static Set<Coord> TARGETS = new HashSet<>();
    private int rows, cols;

    public char[][] board;
    public int playerR, playerC;
    public Set<BoxCoord> boxCoords; // Set de BoxCoord pour suivre les positions des caisses

    public int g_cost;
    public int h_cost;
    public int f_cost;

    public SokobanState parent;
    public String action;

    /**
     * @brief Constructeur initial.
     */
    public SokobanState(String[] level) {
        this.rows = level.length;
        this.cols = level[0].length();
        this.board = new char[rows][cols];
        this.boxCoords = new HashSet<>();

        if (STATIC_BOARD == null) {
            STATIC_BOARD = new char[rows][cols];
        }

        // Analyse de la carte de niveau initiale
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char cell = level[r].charAt(c);

                // Définition de la grille statique
                if (cell == SokobanSolver.WALL) {
                    STATIC_BOARD[r][c] = SokobanSolver.WALL;
                }
                else if (cell == SokobanSolver.TARGET
                        || cell == SokobanSolver.PLAYER_ON_TARGET
                        || cell == SokobanSolver.BOX_ON_TARGET) {
                    STATIC_BOARD[r][c] = SokobanSolver.TARGET;
                    TARGETS.add(new Coord(r, c));
                }
                else {
                    STATIC_BOARD[r][c] = SokobanSolver.FLOOR;
                }

                // Définition des éléments mobiles
                if (cell == SokobanSolver.PLAYER || cell == SokobanSolver.PLAYER_ON_TARGET) {
                    this.playerR = r;
                    this.playerC = c;
                    this.board[r][c] = cell;
                }
                else if (SokobanSolver.isBoxSymbol(cell)) {
                    this.boxCoords.add(new BoxCoord(r, c));
                    this.board[r][c] = cell;
                }
                else {
                    this.board[r][c] = cell;
                }
            }
        }

        this.g_cost = 0;
        this.h_cost = calculateHeuristic();
        this.f_cost = this.g_cost + this.h_cost;
    }

    /**
     * @brief Constructeur de copie.
     */
    public SokobanState(SokobanState other) {
        this.rows = other.rows;
        this.cols = other.cols;
        this.g_cost = other.g_cost;
        this.parent = other;
        this.action = other.action;

        // Copie profonde du plateau
        this.board = new char[rows][cols];
        for (int i = 0; i < rows; i++) {
            System.arraycopy(other.board[i], 0, this.board[i], 0, cols);
        }

        // Copie profonde des caisses
        this.boxCoords = new HashSet<>();
        for (BoxCoord box : other.boxCoords) {
            this.boxCoords.add(new BoxCoord(box.r, box.c));
        }
        this.playerR = other.playerR;
        this.playerC = other.playerC;
    }

    // Clé unique pour éviter les doublons d’états
    public String getUniqueKey() {
        StringBuilder sb = new StringBuilder();
        sb.append("P").append(playerR).append(",").append(playerC);

        List<BoxCoord> sortedBoxes = new ArrayList<>(boxCoords);
        Collections.sort(sortedBoxes);

        for (BoxCoord c : sortedBoxes) {
            sb.append("_B(").append(c.r).append(",").append(c.c).append(")");
        }
        return sb.toString();
    }

    // Vérifie si toutes les caisses sont sur des cibles
    public boolean isGoal() {
        for (BoxCoord box : boxCoords) {
            if (!TARGETS.contains(new Coord(box.r, box.c))) {
                return false;
            }
        }
        return true;
    }

    // Heuristique : somme des distances de Manhattan entre caisses et cibles
    private int calculateHeuristic() {
        int h = 0;

        for (BoxCoord box : boxCoords) {
            int minManhattan = Integer.MAX_VALUE;

            for (Coord target : TARGETS) {
                if (!(box.r == target.r && box.c == target.c)) {
                    int manhattan = Math.abs(box.r - target.r) + Math.abs(box.c - target.c);
                    if (manhattan < minManhattan) {
                        minManhattan = manhattan;
                    }
                } else {
                    minManhattan = 0;
                    break;
                }
            }
            h += minManhattan;
        }
        return h;
    }

    // Génère les successeurs possibles
    public List<SokobanState> generateSuccessors() {
        List<SokobanState> successors = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            int dr = SokobanSolver.DIRS[i][0];
            int dc = SokobanSolver.DIRS[i][1];
            String actionDirection = SokobanSolver.DIR_NAMES[i];

            int nextPR = playerR + dr;
            int nextPC = playerC + dc;

            if (!SokobanSolver.isValid(nextPR, nextPC, rows, cols) ||
                    STATIC_BOARD[nextPR][nextPC] == SokobanSolver.WALL) {
                continue;
            }

            char cellAtNextPos = this.board[nextPR][nextPC];

            // --- Cas 1 : Poussée de caisse ---
            if (SokobanSolver.isBoxSymbol(cellAtNextPos)) {
                int targetR = nextPR + dr;
                int targetC = nextPC + dc;

                if (SokobanSolver.isValid(targetR, targetC, rows, cols) &&
                        STATIC_BOARD[targetR][targetC] != SokobanSolver.WALL &&
                        !SokobanSolver.isBoxSymbol(this.board[targetR][targetC])) {

                    SokobanState newState = new SokobanState(this);
                    newState.g_cost = this.g_cost + 1;

                    // Déclare oldBoxPos (position actuelle de la caisse)
                    Coord oldBoxPos = new Coord(nextPR, nextPC);

                    // Trouver la caisse à pousser
                    BoxCoord boxToPush = newState.boxCoords.stream()
                            .filter(b -> b.r == oldBoxPos.r && b.c == oldBoxPos.c)
                            .findFirst()
                            .orElse(null);

                    if (boxToPush == null) continue;

                    newState.action = "PUSH " + actionDirection;

                    Coord oldPlayerPos = new Coord(playerR, playerC);
                    Coord newBoxPos = new Coord(targetR, targetC);

                    // Mise à jour de la caisse
                    newState.boxCoords.remove(boxToPush);
                    newState.boxCoords.add(new BoxCoord(newBoxPos.r, newBoxPos.c));

                    // Mise à jour du joueur
                    newState.playerR = nextPR;
                    newState.playerC = nextPC;

                    // Mise à jour du plateau - ancienne position du joueur
                    newState.board[oldPlayerPos.r][oldPlayerPos.c] =
                            (STATIC_BOARD[oldPlayerPos.r][oldPlayerPos.c] == SokobanSolver.TARGET)
                                    ? SokobanSolver.TARGET
                                    : SokobanSolver.FLOOR;

                    // Mise à jour du plateau - ancienne position de la caisse (maintenant le joueur)
                    newState.board[oldBoxPos.r][oldBoxPos.c] =
                            (STATIC_BOARD[oldBoxPos.r][oldBoxPos.c] == SokobanSolver.TARGET)
                                    ? SokobanSolver.PLAYER_ON_TARGET
                                    : SokobanSolver.PLAYER;

                    // Nouvelle position de la caisse (sur cible ou non)
                    char newBoxChar = (STATIC_BOARD[newBoxPos.r][newBoxPos.c] == SokobanSolver.TARGET)
                            ? SokobanSolver.BOX_ON_TARGET
                            : SokobanSolver.BOX;

                    newState.board[newBoxPos.r][newBoxPos.c] = newBoxChar;

                    newState.h_cost = newState.calculateHeuristic();
                    newState.f_cost = newState.g_cost + newState.h_cost;

                    successors.add(newState);
                }
            }

            // --- Cas 2 : Mouvement simple ---
            else {
                SokobanState newState = new SokobanState(this);
                newState.g_cost = this.g_cost + 1;
                newState.action = "MOVE " + actionDirection;

                Coord oldPlayerPos = new Coord(playerR, playerC);

                newState.playerR = nextPR;
                newState.playerC = nextPC;

                newState.board[oldPlayerPos.r][oldPlayerPos.c] =
                        (STATIC_BOARD[oldPlayerPos.r][oldPlayerPos.c] == SokobanSolver.TARGET)
                                ? SokobanSolver.TARGET
                                : SokobanSolver.FLOOR;

                newState.board[nextPR][nextPC] =
                        (STATIC_BOARD[nextPR][nextPC] == SokobanSolver.TARGET)
                                ? SokobanSolver.PLAYER_ON_TARGET
                                : SokobanSolver.PLAYER;

                newState.h_cost = newState.calculateHeuristic();
                newState.f_cost = newState.g_cost + newState.h_cost;

                successors.add(newState);
            }
        }

        return successors;
    }

}
