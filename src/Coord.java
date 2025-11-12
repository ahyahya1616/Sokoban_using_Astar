
import java.util.Objects;

//La classe Coord est une structure de données générique qui stocke une simple paire de coordonnées (r, c) (ligne, colonne)
// et est principalement utilisée pour définir les emplacements statiques des cibles (TARGETS) sur le plateau.
class Coord implements Comparable<Coord> {
    public final int r;
    public final int c;

    public Coord(int r, int c) {
        this.r = r;
        this.c = c;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coord coord = (Coord) o;
        return r == coord.r && c == coord.c;
    }

    @Override
    public int hashCode() {
        return Objects.hash(r, c);
    }

    @Override
    public int compareTo(Coord other) {
        if (this.r != other.r) {
            return Integer.compare(this.r, other.r);
        }
        return Integer.compare(this.c, other.c);
    }
}
