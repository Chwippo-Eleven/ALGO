import java.io.*;
import java.util.*;

public class Main{
    static int R, C;
    static int[][] map;
    static int[][] day;
    static boolean[][] v;
    static int[] dr = {-1, 1, 0, 0};
    static int[] dc = {0, 0, -1, 1};
    static int res = -1;
    static ArrayDeque<int[]> q;
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());

        C = Integer.parseInt(st.nextToken());
        R = Integer.parseInt(st.nextToken());

        map = new int[R][C];
        day = new int[R][C];
        q = new ArrayDeque<>();
        v = new boolean[R][C];

        boolean flag = true;
        for (int r = 0; r < R; r++){
            st = new StringTokenizer(br.readLine());
            for (int c = 0; c < C; c++){
                map[r][c] = Integer.parseInt(st.nextToken());
                if (map[r][c] == 0){
                    flag = false;
                }
                if (map[r][c] == 1){
                    v[r][c] = true;
                    q.offerLast(new int[] {r, c});
                }
            }
        }

        bfs();
        if (flag){
            System.out.println(0);
        } else {
            if (checkMap()){
                System.out.println(res);
            } else {
                System.out.println(-1);
            }
        }


    }
    public static void bfs(){

        while (!q.isEmpty()){
            int[] cur = q.pollFirst();
            for (int i = 0; i < 4; i++){
                int nr = cur[0] + dr[i];
                int nc = cur[1] + dc[i];

                if (!isIn(nr, nc)) continue;
                if (v[nr][nc]) continue;
                if (map[nr][nc] == -1) continue;

                v[nr][nc] = true;
                q.offerLast(new int[] {nr, nc});
                day[nr][nc] = day[cur[0]][cur[1]] + 1;
                res = Math.max(res, day[nr][nc]);
            }
        }
    }
    public static boolean isIn(int r, int c){
        return r >= 0 && r < R && c >= 0 && c < C;
    }
    public static boolean checkMap(){

        for (int r = 0; r < R; r++){
            for (int c = 0; c < C; c++){
                if (map[r][c] == 0 && !v[r][c]){
                    return false;
                }
            }
        }
        return true;
    }
}