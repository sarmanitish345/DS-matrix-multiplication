import java.io.*;
import java.net.*;

public class Worker {

    public static int[][] multiply(int[][] A, int[][] B) {
        int r = A.length;
        int m = B.length;
        int c = B[0].length;

        int[][] C = new int[r][c];

        for (int i = 0; i < r; i++) {
            for (int k = 0; k < m; k++) {
                int aik = A[i][k];
                for (int j = 0; j < c; j++)
                    C[i][j] += aik * B[k][j];
            }
        }
        return C;
    }

    public static int[][] readMatrix(DataInputStream in) throws IOException {
        int rows = in.readInt();
        if (rows == -1) return null;
        int cols = in.readInt();
        int[][] M = new int[rows][cols];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                M[i][j] = in.readInt();
        return M;
    }

    public static void writeMatrix(DataOutputStream out, int[][] M) throws IOException {
        if (M == null) {
            out.writeInt(-1);
            out.flush();
            return;
        }
        out.writeInt(M.length);
        out.writeInt(M[0].length);
        for (int[] row : M)
            for (int v : row)
                out.writeInt(v);
        out.flush();
    }

    public static void main(String[] args) throws Exception {

        int port = Integer.parseInt(args[0]);
        ServerSocket server = new ServerSocket(port);

        System.out.println("Worker started on port " + port);

        while (true) {
            Socket s = server.accept();
            s.setTcpNoDelay(true);

            DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
            DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));

            int[][] B = readMatrix(in);  // read B once

            while (true) {
                int[][] Ablock = readMatrix(in);
                if (Ablock == null) break;  // terminate

                int[][] Cblock = multiply(Ablock, B);
                writeMatrix(out, Cblock);
            }

            s.close();
        }
    }
}
