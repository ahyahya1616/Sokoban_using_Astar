import java.nio.file.*;
import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        String levelPath = "src/levels/level1.txt";

        try {
            List<String> lines = Files.readAllLines(Paths.get(levelPath));
            String[] level = lines.toArray(new String[0]);

            System.out.println("--- Résolution Sokoban depuis fichier ---");
            SokobanSolver.solve(level, "Level 1");

        } catch (IOException e) {
            System.out.println("Erreur lors de la lecture du fichier : " + e.getMessage());
        }
    }
}
