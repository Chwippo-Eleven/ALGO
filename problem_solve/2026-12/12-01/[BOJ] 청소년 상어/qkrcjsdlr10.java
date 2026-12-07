import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

public class Main {

    static int[] dx = {0, -1, -1, -1, 0, 1, 1, 1};
    static int[] dy = {-1, -1, 0, 1, 1, 1, 0, -1};
    static Fish[][] board;
    static Fish[] fishList;
    static int res = 0;

    public static class Fish {
        int num, dir, y, x;

        Fish(int num, int dir, int y, int x) {
            this.num = num;
            this.dir = dir;
            this.y = y;
            this.x = x;
        }
    }

    static boolean isOut(int y, int x) {
        return y >= 4 || y < 0 || x >= 4 || x < 0;
    }

    // 다음 칸의 상태 확인
    static int searchFish(Fish cur) {
        int d = cur.dir;
        int ny = cur.y + dy[d];
        int nx = cur.x + dx[d];

        // 경계 밖
        if(isOut(ny, nx)) return -1;

        // 빈칸
        if(board[ny][nx].num == -1) {
            return -2;
        }

        // 상어
        if(board[ny][nx].num == -2) {
            return -3;
        }

        // 물고기
        return board[ny][nx].num;
    }

    // 물고기 위치 교환
    static void swapFish(Fish a, Fish b) {
        int ty = a.y;
        int tx = a.x;

        a.y = b.y;
        a.x = b.x;

        b.y = ty;
        b.x = tx;

        board[a.y][a.x] = a;
        board[b.y][b.x] = b;
    }

    // 이동 가능한 방향 탐색
    static int searchDir(Fish a) {
        for (int i = 0; i < 8; i++) {
            int next = searchFish(a);

            if(next != -1 && next != -3) {
                return next;
            }

            a.dir++;
            a.dir %= 8;
        }

        return -1;
    }

    // 빈칸으로 이동
    static void moveEmpty(Fish a) {
        board[a.y][a.x] = new Fish(-1, -1, -1, -1);

        a.y += dy[a.dir];
        a.x += dx[a.dir];

        board[a.y][a.x] = a;
    }

    // 전체 물고기 이동
    static void move() {
        for (int cur = 0; cur < 16; cur++) {
            Fish a = fishList[cur];

            if(a.num <= 0) continue;

            int next = searchDir(a);

            // 이동 불가능
            if(next == -1) {
                continue;
            }

            // 빈칸으로 이동
            if(next == -2) {
                moveEmpty(a);
            }else {
                // 물고기 위치 교환
                int ny = a.y + dy[a.dir];
                int nx = a.x + dx[a.dir];

                swapFish(a, board[ny][nx]);
            }
        }
    }

    // 먹힌 물고기 제거
    static void eatFish(Fish eat) {
        Fish temp = new Fish(-1, -1, -1, -1);

        board[eat.y][eat.x] = temp;
        fishList[eat.num - 1] = temp;
    }

    // 상어 위치 이동
    static void moveShark(int y, int x, int ny, int nx) {
        board[y][x] = new Fish(-1, -1, -1, -1);
        board[ny][nx] = new Fish(-2, -1, -1, -1);
    }

    // 보드 상태 깊은 복사
    static Fish[][] copyBoard() {
        Fish[][] temp = new Fish[4][4];

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                Fish a = board[i][j];

                temp[i][j] = new Fish(
                        a.num, a.dir, a.y, a.x);
            }
        }

        return temp;
    }

    // 보드와 물고기 배열 상태 복구
    static void restore(Fish[][] temp) {
        board = temp;
        fishList = new Fish[16];

        for (int i = 0; i < 16; i++) {
            fishList[i] = new Fish(-1, -1, -1, -1);
        }

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                Fish a = board[i][j];

                if(a.num > 0) {
                    fishList[a.num - 1] = a;
                }
            }
        }
    }

    // 상어 이동 백트래킹
    static void dfs(int y, int x, int dir, int sum) {
        res = Math.max(res, sum);

        // 전체 물고기 이동
        move();

        // 상어가 이동할 수 있는 경우 탐색
        for (int i = 1; i <= 3; i++) {
            int ny = y + dy[dir] * i;
            int nx = x + dx[dir] * i;

            if(isOut(ny, nx)) break;
            if(board[ny][nx].num <= 0) continue;

            // 현재 상태 저장
            Fish[][] temp = copyBoard();

            Fish eat = board[ny][nx];

            int nextDir = eat.dir;
            int nextSum = sum + eat.num;

            // 물고기 섭취 및 상어 이동
            eatFish(eat);
            moveShark(y, x, ny, nx);

            dfs(ny, nx, nextDir, nextSum);

            // 이전 상태 복구
            restore(temp);
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in));

        board = new Fish[4][4];
        fishList = new Fish[16];

        for (int i = 0; i < 4; i++) {
            StringTokenizer st =
                    new StringTokenizer(br.readLine());

            for (int j = 0; j < 4; j++) {
                int num = Integer.parseInt(st.nextToken());
                int dir = Integer.parseInt(st.nextToken()) - 1;

                board[i][j] = new Fish(num, dir, i, j);
                fishList[i * 4 + j] = board[i][j];
            }
        }

        Arrays.sort(fishList, (a, b) -> a.num - b.num);

        // 첫 번째 물고기 섭취
        Fish first = board[0][0];

        int dir = first.dir;
        int sum = first.num;

        eatFish(first);

        // 초기 상어 위치 설정
        board[0][0] = new Fish(-2, -1, -1, -1);

        dfs(0, 0, dir, sum);

        System.out.println(res);
    }
}