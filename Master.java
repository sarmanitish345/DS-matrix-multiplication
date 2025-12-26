import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Master {

    public static int[][] multiplyNormal(int[][] A, int[][] B) {
        int r = A.length;
        int m = B.length;
        int c = B[0].length;
        int[][] C = new int[r][c];

        for (int i = 0; i < r; i++) {
            for (int k = 0; k < m; k++) {
                int aik = A[i][k];
                for (int j = 0; j < c; j++) {
                    C[i][j] += aik * B[k][j];
                }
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

    public static boolean matricesEqual(int[][] X, int[][] Y) {
        if (X.length != Y.length || X[0].length != Y[0].length) return false;
        for (int i = 0; i < X.length; i++)
            for (int j = 0; j < X[0].length; j++)
                if (X[i][j] != Y[i][j]) return false;
        return true;
    }

    static class WorkerConn {
        Socket socket;
        DataOutputStream out;
        DataInputStream in;

        WorkerConn(Socket s, DataOutputStream o, DataInputStream i) {
            socket = s; out = o; in = i;
        }
    }

    static class Partial {
        int startRow;
        int[][] block;
        Partial(int s, int[][] b) { startRow = s; block = b; }
    }

    public static void main(String[] args) throws Exception {

        int WORKERS = 4;
        String[] host = {"localhost", "localhost", "localhost", "localhost"};
        int[] ports = {5000, 5001, 5002, 5003};

        int n = 2000;  
        int m = 2000;

        System.out.println("Generating matrices...");
        int[][] A = MatrixUtils.generateMatrix(n, m);
        int[][] B = MatrixUtils.generateMatrix(m, n);

        System.out.println("\n===== MATRIX A =====");
        MatrixUtils.printMatrixSummary(A,6,6);
        System.out.println("\n===== MATRIX B =====");
        MatrixUtils.printMatrixSummary(B,6,6);

        System.out.println("Running NORMAL multiplication...");
        long t0 = System.nanoTime();
        int[][] C_normal = multiplyNormal(A, B);
        System.out.println("===== RESULT (NORMAL) =====");
        MatrixUtils.printMatrixSummary(C_normal,6,6);
        long t1 = System.nanoTime();
        System.out.println("Normal time = " + (t1 - t0) / 1_000_000 + " ms");

        // Connect to workers and send B ONCE
        List<WorkerConn> workers = new ArrayList<>();
        for (int i = 0; i < WORKERS; i++) {
            Socket s = new Socket(host[i], ports[i]);
            s.setTcpNoDelay(true);

            DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
            DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()));

            writeMatrix(out, B);
            workers.add(new WorkerConn(s, out, in));
        }

        System.out.println("\nDistributed multiplication starting...");
        long d0 = System.nanoTime();

        ExecutorService exec = Executors.newFixedThreadPool(WORKERS);
        List<Future<Partial>> futures = new ArrayList<>();

        int rowsPerWorker = n / WORKERS;

        for (int w = 0; w < WORKERS; w++) {
            int start = w * rowsPerWorker;
            int end = (w == WORKERS - 1) ? n : start + rowsPerWorker;

            WorkerConn wc = workers.get(w);
            int[][] A_block = Arrays.copyOfRange(A, start, end);

            futures.add(exec.submit(() -> {
                writeMatrix(wc.out, A_block);
                int[][] result = readMatrix(wc.in);
                return new Partial(start, result);
            }));
        }

        int[][] C_dist = new int[n][n];

        for (Future<Partial> f : futures) {
            Partial p = f.get();
            for (int i = 0; i < p.block.length; i++)
                C_dist[p.startRow + i] = p.block[i];
        }
        System.out.println("===== RESULT (DISTRIBUTED) =====");
        MatrixUtils.printMatrixSummary(C_dist,6,6);

        long d1 = System.nanoTime();
        System.out.println("Distributed time = " + (d1 - d0) / 1_000_000 + " ms");

        // Tell workers to terminate
        for (WorkerConn wc : workers) {
            writeMatrix(wc.out, null);
            wc.socket.close();
        }
        exec.shutdown();

        // verify
        System.out.println("Correct = " + matricesEqual(C_normal, C_dist));
    }
}
