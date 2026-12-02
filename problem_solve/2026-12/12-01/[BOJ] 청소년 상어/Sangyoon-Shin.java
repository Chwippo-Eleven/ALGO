import java.io.*;
import java.util.*;

public class Main{
    static class Fish{
        int num;
        int dir;
        Fish(int num, int dir){
            this.num = num;
            this.dir = dir;
        }
    }
    static int res;
    static int[] dr = {-1, -1, 0, 1, 1, 1, 0, -1};
    static int[] dc = {0, -1, -1, -1, 0, 1, 1, 1};
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st;

        // 물고기 정보 (번호, 방향)으로 저장.
        Fish[][] map = new Fish[4][4];

        for (int i = 0; i < 4; i++){
            st = new StringTokenizer(br.readLine());
            for (int j = 0; j < 4; j++){
                int num = Integer.parseInt(st.nextToken());
                int dir = Integer.parseInt(st.nextToken()) - 1;
                Fish fish = new Fish(num, dir);
                map[i][j] = fish;
            }
        }

        // 상어는 (0, 0)에서 시작
        int sum = map[0][0].num;
        int sharkDir = map[0][0].dir;

        map[0][0] = null;

        res = 0;
        dfs(0, 0, sharkDir, sum, map);
        System.out.println(res);
    }
    public static void dfs(int r, int c, int dir, int sum, Fish[][] map) {
        res = Math.max(res, sum);

        // 1. 물고기 이동
        for (int cnt = 1; cnt <= 16; cnt++) {
            loop:
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 4; j++) {
                    if (map[i][j] != null && map[i][j].num == cnt) {
                        moveFish(i, j, r, c, map);
                        break loop;
                    }
                }
            }
        }

        // 2. 상어 이동
        // 현재 보는 방향으로 모두 탐색해보기.
        for (int i = 1; i <= 3; i++) {
            int nr = r + dr[dir] * i;
            int nc = c + dc[dir] * i;

            // 범위 밖이면 더 갈 필요없고
            if (!isIn(nr, nc)) break;

            // 빈칸은 지나갈 수 있음
            if (map[nr][nc] == null) continue;

            Fish[][] next = copy(map);

            // 물고기 먹고, 그 다음 상태에서 계속 진행
            Fish eat = next[nr][nc];
            next[nr][nc] = null;
            dfs(nr, nc, eat.dir, sum + eat.num, next);
        }
    }
    public static void moveFish(int r, int c, int sharkR, int sharkC, Fish[][] tmp) {

        Fish fish = tmp[r][c];
        int dir = fish.dir;

        for (int i = 0; i < 8; i++) {
            int next = (dir + i) % 8;

            int nr = r + dr[next];
            int nc = c + dc[next];

            if (!isIn(nr, nc) || (nr == sharkR && nc == sharkC)) continue;

            // 방향 갱신해주고 위치 변경
            fish.dir = next;
            tmp[r][c] = tmp[nr][nc];
            tmp[nr][nc] = fish;

            break;
        }
    }
    public static boolean isIn(int r, int c){
        return r >= 0 && r < 4 && c >= 0 && c < 4;
    }
    public static Fish[][] copy(Fish[][] origin){
        Fish[][] tmp = new Fish[4][4];

        for (int i = 0; i < 4; i++){
            for (int j = 0; j < 4; j++){
                if (origin[i][j] != null){
                    Fish fish = origin[i][j];
                    tmp[i][j] = new Fish(fish.num, fish.dir);
                }
            }
        }
        return tmp;
    }
}