import java.io.*;
import java.util.*;

// BOJ 14502. 연구소

public class Main {
    private static final int EMPTY = 0;
    private static final int WALL  = 1;
    private static final int VIRUS = 2;

    private static final int[] dx = {-1, 1, 0, 0};
    private static final int[] dy = {0, 0, -1, 1};

    private static class Coord {
        int x;
        int y;

        Coord(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));

        StringTokenizer st = new StringTokenizer(br.readLine());

        int N = Integer.parseInt(st.nextToken());
        int M = Integer.parseInt(st.nextToken());

        int[][] lab = new int[N][M];

        List<Coord> emptyList = new ArrayList<>();
        List<Coord> virusList = new ArrayList<>();

        for (int x = 0; x < N; x++) {
            st = new StringTokenizer(br.readLine());
            for (int y = 0; y < M; y++) {
                lab[x][y] = Integer.parseInt(st.nextToken());

                if (lab[x][y] == EMPTY) emptyList.add(new Coord(x, y));
                if (lab[x][y] == VIRUS) virusList.add(new Coord(x, y));
            }
        }

        int emptyArea = emptyList.size();
        int maxSafeArea = 0;

        for (int i = 0; i < emptyArea - 2; i++) {
            Coord w1 = emptyList.get(i);
            lab[w1.x][w1.y] = WALL;

            for (int j = i + 1; j < emptyArea - 1; j++) {
                Coord w2 = emptyList.get(j);
                lab[w2.x][w2.y] = WALL;

                for (int k = j + 1; k < emptyArea; k++) {
                    Coord w3 = emptyList.get(k);
                    lab[w3.x][w3.y] = WALL;

                    int safeArea = bfs(clone(lab), emptyArea - 3, virusList);
                    maxSafeArea = Math.max(maxSafeArea, safeArea);

                    lab[w3.x][w3.y] = EMPTY;
                }

                lab[w2.x][w2.y] = EMPTY;
            }

            lab[w1.x][w1.y] = EMPTY;
        }

        bw.write(maxSafeArea + "\n");

        bw.flush();
        bw.close();
        br.close();
    }

    private static int bfs(int[][] lab, int emptyArea, List<Coord> virusList) {
        int N = lab.length;
        int M = lab[0].length;

        int safeArea = emptyArea;
        Queue<Coord> queue = new ArrayDeque<>(virusList);

        while (!queue.isEmpty()) {
            Coord curr = queue.poll();

            for (int d = 0; d < 4; d++) {
                int nx = curr.x + dx[d];
                int ny = curr.y + dy[d];

                if (isOut(nx, ny, N, M) || lab[nx][ny] != EMPTY) continue;

                lab[nx][ny] = VIRUS;
                safeArea--;
                queue.offer(new Coord(nx, ny));
            }
        }

        return safeArea;
    }

    private static boolean isOut(int x, int y, int N, int M) {
        return x < 0 || x >= N || y < 0 || y >= M;
    }

    private static int[][] clone(int[][] arr) {
        int n = arr.length;
        int[][] copy = new int[n][];
        for (int i = 0; i < n; i++) {
            copy[i] = arr[i].clone();
        }
        return copy;
    }
}
