import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    static String res = "";

    public static void dfs(char[][] board, int sx, int ex, int sy, int ey){
//        int n = end;
        int half = (ex - sx) / 2;

        boolean check = true;

        if(sx == ex){
            return;
        }

        char c = board[sy][sx];

        for (int i = sy; i < ey; i++) {
            if(!check) break;
            for (int j = sx; j < ex; j++) {
                if(c != board[i][j]){
                    check = false;
                    break;
                }
            }
        }

        if(check){
            res += c;
            return;
        }else{
            res += "(";
            dfs(board, sx, sx + half, sy, sy + half);
            dfs(board, sx + half, ex, sy, sy + half);
            dfs(board, sx, sx + half, sy + half, ey);
            dfs(board, sx + half, ex, sy + half, ey);
            res += ")";
        }

    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();
        int n = Integer.parseInt(br.readLine());
        char[][] board = new char[n][n];

        for (int i = 0; i < n; i++) {
            String temp = br.readLine();
            for (int j = 0; j < n; j++) {
                board[i][j] = temp.charAt(j);
            }
        }

        dfs(board, 0, n, 0, n);

        sb.append(res);

        System.out.println(res);

    }

}
