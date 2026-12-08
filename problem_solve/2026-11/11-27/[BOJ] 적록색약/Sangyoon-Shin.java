package Graph_DFS_BFS;

import java.io.*;
import java.util.*;

public class BOJ10026{
    static int n;
    static char[][] map, tmp;
    static boolean[][] v;
    static int[] dr = {-1, 1, 0, 0};
    static int[] dc = {0, 0, -1, 1};
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        n = Integer.parseInt(br.readLine());
        map = new char[n][n];
        for (int i = 0; i < n; i++){
            String s = br.readLine();
            for (int j = 0; j < n; j++){
                map[i][j] = s.charAt(j);
            }
        }

        tmp = copy(map);
        v = new boolean[n][n];
        int cnt1 = 0;
        for (int i = 0; i < n; i++){
            for (int j = 0; j < n; j++){
                if (!v[i][j]){
                    cnt1++;
                    bfs1(i, j, map[i][j]);
                }

            }
        }


        tmp = copy(map);
        v = new boolean[n][n];
        int cnt2 = 0;
        for (int i = 0; i < n; i++){
            for (int j = 0; j < n; j++){
                if (!v[i][j]){
                    cnt2++;
                    bfs2(i, j, map[i][j]); // 적록색약 -> 빨강, 초록을 같은거로 봐주기
                }
            }
        }

        System.out.println(cnt1 + " " + cnt2);

    }
    public static char[][] copy(char[][] origin){

        char[][] tmp = new char[n][n];
        for (int i = 0; i < n; i++){
            for (int j = 0; j < n; j++){
                tmp[i][j] = origin[i][j];
            }
        }
        return tmp;
    }
    public static void bfs1(int r, int c, char color){

        ArrayDeque<int[]> q = new ArrayDeque<>();
        v[r][c] = true;
        q.offerLast(new int[] {r, c, map[r][c]});

        while (!q.isEmpty()){
            int[] cur = q.pollFirst();
            for (int i = 0; i < 4; i++){
                int nr = cur[0] + dr[i];
                int nc = cur[1] + dc[i];
                if (!isIn(nr, nc)) continue;
                if (v[nr][nc]) continue;
                if (map[nr][nc] != color) continue;

                v[nr][nc] = true;
                q.offerLast(new int[] {nr, nc, map[nr][nc]});
            }
        }
    }
    public static boolean isIn(int r, int c){
        return r >= 0 && r < n && c >= 0 && c < n;
    }
    public static void bfs2(int r, int c, char color){
        ArrayDeque<int[]> q = new ArrayDeque<>();
        v[r][c] = true;
        q.offerLast(new int[] {r, c, map[r][c]});

        while (!q.isEmpty()){
            int[] cur = q.pollFirst();
            char curColor = (char)cur[2];
            for (int i = 0; i < 4; i++){
                int nr = cur[0] + dr[i];
                int nc = cur[1] + dc[i];
                if (!isIn(nr, nc)) continue;
                if (v[nr][nc]) continue;
                if ((curColor == 'B' && map[nr][nc] != 'B') || (curColor != 'B' && map[nr][nc] == 'B')) continue;

                v[nr][nc] = true;
                q.offerLast(new int[] {nr, nc, map[nr][nc]});
            }
        }
    }
}