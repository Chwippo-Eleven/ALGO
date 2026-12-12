package boj;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.StringTokenizer;

public class boj14502 {

    static int n;
    static int m;
    static int res;

    static int[] dx = {0, 1, 0, -1};
    static int[] dy = {-1, 0, 1, 0};
    public static int[][] board;

    public static class Pair{
        int first, second;

        Pair(int first, int second){
            this.first = first;
            this.second = second;
        }

    }

    public static boolean isOut(int y, int x){
        return y >= n || y < 0 || x >= m || x < 0;
    }

    public static boolean findZero(int y, int x){
        return board[y][x] == 0;
    }

    public static int checkZero(int[][] board){
        int cnt = 0;

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if(board[i][j] == 0){
                    cnt++;
                }
            }
        }

        return cnt;
    }

    public static void dfs(int depth){
        if(depth == 3){
            int cnt = bfs();

            res = Math.max(res, cnt);
            return;
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if(findZero(i, j)){
                    board[i][j] = 1;
                    dfs(depth + 1);
                    board[i][j] = 0;
                }
            }
        }
    }

    public static int bfs(){
        ArrayDeque<Pair> q = new ArrayDeque<>();
        int[][] copy = new int[n][m];

        for (int i = 0; i < n; i++) {
            copy[i] = board[i].clone();
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if(copy[i][j] == 2){
                    q.addLast(new Pair(i, j));
                }
            }
        }

        while(!q.isEmpty()){
            Pair cur = q.pollFirst();
            int y = cur.first;
            int x = cur.second;

            for (int d = 0; d < 4; d++) {
                int nx = x + dx[d];
                int ny = y + dy[d];

                if(isOut(ny, nx)) continue;
                if(copy[ny][nx] == 1 || copy[ny][nx] == 2) continue;

                copy[ny][nx] = 2;
                q.addLast(new Pair(ny, nx));
            }
        }

        return checkZero(copy);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();
        StringTokenizer stt = new StringTokenizer(br.readLine());

        n = Integer.parseInt(stt.nextToken());
        m = Integer.parseInt(stt.nextToken());

        board = new int[n][m];

        for (int i = 0; i < n; i++) {
            stt = new StringTokenizer(br.readLine());
            for (int j = 0; j < m; j++) {
                board[i][j] = Integer.parseInt(stt.nextToken());
            }
        }

        dfs(0);

        sb.append(res);
        System.out.println(sb);
    }

}
