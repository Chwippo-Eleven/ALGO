import java.io.*;
import java.util.*;

public class Main {
    static int n;
    static int[][] map;
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        n = Integer.parseInt(br.readLine());
        map = new int[n][n];

        for (int i = 0; i < n; i++){
            String s = br.readLine();
            for (int j = 0; j < n; j++){
                map[i][j] = s.charAt(j) - '0';
            }
        }

        dfs(n, 0, 0);
    }
    public static void dfs(int size, int r, int c){

        if (size == 1){
            System.out.print(map[r][c]);
            return;
        }

        boolean zero = false;
        boolean one = false;
        loop:
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                // 현재 보려는 영역에서 숫자 구성이 어떻게 되어있는지 따지기

                if (map[r + i][c + j] == 0){
                    zero = true;
                } else {
                    one = true;
                }
                if (zero && one){
                    break loop;
                }
            }
        }
        if (zero && !one){
            System.out.print(0);
        } else if (one && !zero){
            System.out.print(1);
        } else {
            size /= 2;
            System.out.print("(");
            dfs(size, r, c); // 2사분면
            dfs(size, r, c + size); // 1사분면
            dfs(size, r + size, c); // 3사분면
            dfs(size, r + size, c + size); // 4사분면
            System.out.print(")");
        }
        return;
    }
}
