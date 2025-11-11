import java.util.Objects;

public class BoxCoord implements Comparable<BoxCoord> {
    public final int r;
    public final int c;

    public BoxCoord(int r, int c) {
        this.r = r;
        this.c = c;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BoxCoord bc = (BoxCoord) o;
        return r == bc.r && c == bc.c;
    }

    @Override
    public int hashCode() {
        return Objects.hash(r, c);
    }

    @Override
    public int compareTo(BoxCoord other) {
        if (this.r != other.r) return Integer.compare(this.r, other.r);
        return Integer.compare(this.c, other.c);
    }
}
