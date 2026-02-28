public class State {
    public int[][] grid;
    public int g_n;
    public int h_n;
    public State parent;

    public State(int[][] grid, int g_n, int h_n, State parent) {
        this.grid = grid;
        this.g_n = g_n;
        this.h_n = h_n;
        this.parent = parent;
    }

    public int[][] getGrid() {
        return grid;
    }

    public int getGn() {
        return g_n;
    }

    public int getHn() {
        return h_n;
    }

    public int getFn() {
        return (g_n + h_n);
    }

    public State getParent() {
        return parent;
    }
}
