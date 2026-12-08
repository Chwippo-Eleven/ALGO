import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.StringTokenizer;

// BOJ 7576. 토마토

public class Main {
    private static final int EMPTY = -1;
    private static final int GREEN = 0; // 안 익은 초록색 토마토
    private static final int RED = 1;   // 잘 익은 빨간색 토마토

    private static final int[] dx = {-1, 1, 0, 0};
    private static final int[] dy = {0, 0, -1, 1};

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));

        StringTokenizer st = new StringTokenizer(br.readLine());

        int M = Integer.parseInt(st.nextToken());
        int N = Integer.parseInt(st.nextToken());

        // 토마토들의 정보를 2차원 배열에 저장
        int[][] tomato = new int[N][M];

        // BFS에 필요한 정보들을 입력받는 동시에 기록
        Queue<int[]> queue = new ArrayDeque<>();

        int redTomatoCount = 0;
        int totalCount = 0;

        for (int x = 0; x < N; x++) {
            st = new StringTokenizer(br.readLine());
            for (int y = 0; y < M; y++) {
                tomato[x][y] = Integer.parseInt(st.nextToken());

                if (tomato[x][y] != EMPTY) {
                    totalCount++;
                }
                if (tomato[x][y] == RED) {
                    // 잘 익었으면 큐에 넣기
                    queue.offer(new int[] {x, y});
                    redTomatoCount++;
                }
            }
        }

        // BFS Logic
        int day = 0;
        
        while ((redTomatoCount < totalCount) && !queue.isEmpty()) {
            day++;
            int size = queue.size();

            while (size-- > 0) {
                int[] loc = queue.poll();
                int x = loc[0];
                int y = loc[1];

                for (int dir = 0; dir < 4; dir++) {
                    int nx = x + dx[dir];
                    int ny = y + dy[dir];

                    if (isOut(nx, ny, N, M) || tomato[nx][ny] != GREEN) {
                        continue;
                    }

                    // 초록색 토마토인 경우에만 수행
                    tomato[nx][ny] = RED;
                    queue.offer(new int[] {nx, ny});
                    redTomatoCount++;
                }
            }
        }

        bw.write((redTomatoCount == totalCount ? day : -1) + "\n");

        bw.flush();
        bw.close();
        br.close();
    }

    private static boolean isOut(int x, int y, int N, int M) {
        return x < 0 || x >= N || y < 0 || y >= M;
    }
}
