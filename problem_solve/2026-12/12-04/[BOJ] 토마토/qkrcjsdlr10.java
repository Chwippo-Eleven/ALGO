package boj;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.StringTokenizer;

public class boj7576 {

    static int n = 0;
    static int m = 0;

    static int[] dy = {-1, 0, 1, 0};
    static int[] dx = {0, 1, 0, -1};

    public static class Pair{
        int first, second;

        Pair(int first, int second){
            this.first = first;
            this.second = second;
        }
    }

    static boolean isOut(int y, int x){
        return y >= n || y < 0 || x >= m || x < 0;
    }

    public static void main(String[] args) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        int mx = 0;

        m = Integer.parseInt(st.nextToken());
        n = Integer.parseInt(st.nextToken());

        int[][] board = new int[n][m];
        ArrayDeque<boj.boj7576.Pair> q = new ArrayDeque<>();

        for (int i = 0; i < n; i++) {
            st = new StringTokenizer(br.readLine());
            for (int j = 0; j < m; j++) {
                board[i][j] = Integer.parseInt(st.nextToken());
                if(board[i][j] == 1){
                    q.addLast(new boj.boj7576.Pair(i, j));
                }
            }
        }

        while(!q.isEmpty()){
            boj.boj7576.Pair cur = q.pollFirst();
            int y = cur.first;
            int x = cur.second;

            for (int d = 0; d < 4; d++) {
                int ny = y + dy[d];
                int nx = x + dx[d];

                if(isOut(ny, nx)) continue;
                if(board[ny][nx] != 0) continue;

                board[ny][nx] = board[y][x] + 1;
                mx = Math.max(mx, board[ny][nx]);
                q.addLast(new boj.boj7576.Pair(ny, nx));

            }
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if(board[i][j] == 0){
                    mx = -1;
                    break;
                }
            }
        }

        if(mx > 0){
            mx--;
        }

        sb.append(mx);
        System.out.println(sb);

    }


}
