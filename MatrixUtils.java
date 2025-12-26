// import java.io.Serializable;
// import java.util.Random;

// public class MatrixUtils {

//     public static int[][] generateMatrix(int rows, int cols) {
//         Random rand = new Random();
//         int[][] m = new int[rows][cols];
//         for (int i = 0; i < rows; i++)
//             for (int j = 0; j < cols; j++)
//                 m[i][j] = rand.nextInt(10);
//         return m;
//     }

//     public static void printMatrix(int[][] m) {
//         for (int[] row : m) {
//             for (int v : row)
//                 System.out.printf("%4d", v);
//             System.out.println();
//         }
//     }
// }
import java.util.Random;

public class MatrixUtils {

    public static int[][] generateMatrix(int rows, int cols) {
        Random rand = new Random();
        int[][] m = new int[rows][cols];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                m[i][j] = rand.nextInt(10);
        return m;
    }

    public static void printMatrix(int[][] m) {
        if (m == null) { System.out.println("null"); return; }
        int rows = m.length;
        int cols = m[0].length;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++)
                System.out.printf("%6d", m[i][j]);
            System.out.println();
        }
    }

    // Light print for very large matrices (prints shape and first few entries)
    public static void printMatrixSummary(int[][] m, int showRows, int showCols) {
        if (m == null) { System.out.println("null"); return; }
        System.out.println("Matrix shape: " + m.length + " x " + m[0].length);
        int r = Math.min(showRows, m.length);
        int c = Math.min(showCols, m[0].length);
        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++)
                System.out.printf("%6d", m[i][j]);
            if (c < m[0].length) System.out.print("  ...");
            System.out.println();
        }
        if (r < m.length) System.out.println("...");
    }
}
