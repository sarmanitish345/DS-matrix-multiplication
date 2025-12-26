import java.io.Serializable;

public class Job implements Serializable {
    public int[][] A_part;   // subset of rows of A
    public int[][] B;        // full matrix B
    public int startRow;     // where to place in final C

    public Job(int[][] A_part, int[][] B, int startRow) {
        this.A_part = A_part;
        this.B = B;
        this.startRow = startRow;
    }
}
