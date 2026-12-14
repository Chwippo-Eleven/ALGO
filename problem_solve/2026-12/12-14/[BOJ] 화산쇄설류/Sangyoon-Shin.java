import java.io.*;
import java.util.*;

public class Main {
    static int m, n, v, x, y, max, t;
    static int[][] height;
    static int[][] timeToSpread;
    static boolean[][] isVolcano;
    static ArrayDeque<int[]> volcanoes;
    static int[] dr = {-1, 1, 0, 0};
    static int[] dc = {0, 0, -1, 1};
    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st;

        st = new StringTokenizer(br.readLine());
        m = Integer.parseInt(st.nextToken());
        n = Integer.parseInt(st.nextToken());
        v = Integer.parseInt(st.nextToken());

        height = new int[m][n];
        timeToSpread = new int[m][n];
        isVolcano = new boolean[m][n];
        volcanoes = new ArrayDeque<>();

        st = new StringTokenizer(br.readLine());
        x = Integer.parseInt(st.nextToken()) - 1;
        y = Integer.parseInt(st.nextToken()) - 1;

        for (int r = 0; r < m; r++){
            st = new StringTokenizer(br.readLine());
            for (int c = 0; c < n; c++){
                height[r][c] = Integer.parseInt(st.nextToken());
            }
        }

        for (int r = 0; r < m; r++){
            for (int c = 0; c < n; c++){
                timeToSpread[r][c] = Integer.MAX_VALUE;
            }
        }

        for (int i = 0; i < v; i++){
            st = new StringTokenizer(br.readLine());
            int vr = Integer.parseInt(st.nextToken()) - 1;
            int vc = Integer.parseInt(st.nextToken()) - 1;
            int time = Integer.parseInt(st.nextToken());

            isVolcano[vr][vc] = true;
            volcanoes.offerLast(new int[] {vr, vc});
            timeToSpread[vr][vc] = time;
        }

        // 화산의 각 위치에서 다른 모든 지점에 도달할 수 있는 최소시간 기록해두기
        spread();

        // 탈출
        max = height[x][y];
        t = 0;
        move();

        System.out.println(max + " " + t);
    }
    public static void spread(){

        while (!volcanoes.isEmpty()){
            int[] cur = volcanoes.pollFirst();
            int r = cur[0];
            int c = cur[1];
            for (int i = 0; i < 4; i++){
                int nr = r + dr[i];
                int nc = c + dc[i];
                if (!isIn(nr, nc)) continue;

                if (timeToSpread[nr][nc] > timeToSpread[r][c] + 1) {
                    timeToSpread[nr][nc] = timeToSpread[r][c] + 1;
                    volcanoes.offerLast(new int[] {nr, nc});
                }
            }
        }
    }
    public static void move(){
        ArrayDeque<int[]> q = new ArrayDeque<>();
        boolean[][] visited = new boolean[m][n];
        q.offerLast(new int[] {x, y, 0});
        visited[x][y] = true;

        while (!q.isEmpty()){
            int[] cur = q.pollFirst();
            for (int i = 0; i < 4; i++){
                int nr = cur[0] + dr[i];
                int nc = cur[1] + dc[i];

                if (!isIn(nr, nc)) continue;
                if (isVolcano[nr][nc]) continue;
                if (visited[nr][nc]) continue;
                if (cur[2] + 1 >= timeToSpread[nr][nc]) continue;

                if (height[nr][nc] > max){
                    max = height[nr][nc];
                    t = cur[2] + 1;
                }

                q.offerLast(new int[] {nr, nc, cur[2] + 1});
                visited[nr][nc] = true;
            }

        }

    }
    public static boolean isIn(int r, int c){
        return r >= 0 && r < m && c >= 0 && c < n;
    }
}