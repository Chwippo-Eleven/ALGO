import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

// BOJ 1992. 쿼드트리

public class Main {
    private static class QuadTree {
        boolean isInteger;
        Integer intValue;
        String strValue;

        QuadTree(int intValue) {
            this.isInteger = true;
            this.intValue = intValue;
            this.strValue = String.valueOf(intValue);
        }

        QuadTree(String strValue) {
            this.isInteger = false;
            this.intValue = null;
            this.strValue = strValue;
        }
    }

    private static int N;
    private static int[][] video;

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));

        N = Integer.parseInt(br.readLine());
        video = new int[N][N];

        for (int i = 0; i < N; i++) {
            String line = br.readLine();
            for (int j = 0; j < N; j++) {
                video[i][j] = line.charAt(j) - '0';
            }
        }

        bw.write(divideAndConquer() + "\n");

        bw.flush();
        bw.close();
        br.close();
    }

    private static String divideAndConquer() {
        return divideAndConquer(0, 0, N).strValue;
    }

    private static QuadTree divideAndConquer(int r, int c, int size) {
        if (size == 1) {
            return new QuadTree(video[r][c]);
        }

        int half = size / 2;

        QuadTree[] quad = {
                divideAndConquer(r,        c,        half),
                divideAndConquer(r,        c + half, half),
                divideAndConquer(r + half, c,        half),
                divideAndConquer(r + half, c + half, half),
        };

        boolean canCompress = true;
        int compressValue = video[r][c];

        StringBuilder sb = new StringBuilder();
        sb.append('(');
        for (int i = 0; i < 4; i++) {
            QuadTree qt = quad[i];
            if (!qt.isInteger || qt.intValue != compressValue) {
                canCompress = false;
            }
            sb.append(qt.strValue);
        }
        sb.append(')');

        return canCompress ? quad[0] : new QuadTree(sb.toString());
    }
}
