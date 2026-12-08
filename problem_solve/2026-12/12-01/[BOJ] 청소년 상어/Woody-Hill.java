import java.io.*;
import java.util.StringTokenizer;

public class Main {
    private static final int N = 4;
    private static final int N_SQ = N * N;
    private static final int SHARK = 0;
    private static final int EMPTY = -1;

    private static final int[] dx = {-1, -1, 0, 1, 1, 1, 0, -1};
    private static final int[] dy = {0, -1, -1, -1, 0, 1, 1, 1};

    // 백트래킹에서 현재 상태를 관리하고 넘겨주기 위한 클래스
    private static class State {
        int[] ocean;
        int[] fishX;
        int[] fishY;
        int[] fishD;
        boolean[] isEaten;
        int eatScore;

        public State(int[] ocean, int[] fishX, int[] fishY, int[] fishD, boolean[] isEaten, int eatScore) {
            this.ocean = ocean;
            this.fishX = fishX;
            this.fishY = fishY;
            this.fishD = fishD;
            this.isEaten = isEaten;
            this.eatScore = eatScore;
        }

        public void setPos(int index, int pos) {
            fishX[index] = pos / N;
            fishY[index] = pos % N;
            ocean[pos] = index;
        }

        public void setPos(int index, int x, int y) {
            fishX[index] = x;
            fishY[index] = y;
            ocean[(N * x) + y] = index;
        }

        public int getPos(int index) {
            return (N * fishX[index]) + fishY[index];
        }

        public int getIndex(int x, int y) {
            return ocean[(N * x) + y];
        }

        public void sharkEatsFish(int prey) {
            // 상어와 먹이의 기존 위치를 ocean 배열의 인덱스로 계산
            int sharkPos = getPos(SHARK);
            int preyPos = getPos(prey);

            // 먹어의 위치를 찾아서 잡아먹고 관련 변화 기록
            isEaten[prey] = true;
            eatScore += prey;

            ocean[sharkPos] = EMPTY;
            setPos(SHARK, preyPos);
            fishD[SHARK] = fishD[prey];
        }

        public void swapFish(int idx1, int idx2) {
            int pos1 = getPos(idx1);
            int pos2 = getPos(idx2);

            setPos(idx1, pos2);
            setPos(idx2, pos1);
        }

        public void moveFishes() {
            for (int i = 1; i <= N_SQ; i++) {
                if (isEaten[i]) continue;

                int dir = fishD[i];
                int newX = fishX[i] + dx[dir];
                int newY = fishY[i] + dy[dir];

                while (isOut(newX, newY) || getIndex(newX, newY) == SHARK) {
                    dir = (dir + 1) % 8;
                    newX = fishX[i] + dx[dir];
                    newY = fishY[i] + dy[dir];
                }

                fishD[i] = dir;
                int swapTarget = getIndex(newX, newY);

                if (swapTarget != EMPTY) {
                    swapFish(i, swapTarget);
                } else {
                    ocean[getPos(i)] = EMPTY;
                    setPos(i, newX, newY);
                }
            }
        }

        public State copy() {
            return new State(
                    ocean.clone(),
                    fishX.clone(),
                    fishY.clone(),
                    fishD.clone(),
                    isEaten.clone(),
                    eatScore
            );
        }
    }

    private static int maxEatScore;

    public static void main(String[] args) throws Exception {

        // BOJ 19236. 청소년 상어

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));

        int[] ocean = new int[N_SQ];
        int[] fishX = new int[1 + N_SQ];
        int[] fishY = new int[1 + N_SQ];
        int[] fishD = new int[1 + N_SQ];
        boolean[] isEaten = new boolean[1 + N_SQ];

        for (int x = 0; x < N; x++) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            for (int y = 0; y < N; y++) {
                int idx = Integer.parseInt(st.nextToken());
                int dir = Integer.parseInt(st.nextToken());

                ocean[(N * x) + y] = idx;
                fishX[idx] = x;
                fishY[idx] = y;
                fishD[idx] = dir - 1;
            }
        }

        State initState = new State(ocean, fishX, fishY, fishD, isEaten, 0);
        eatAndMove(initState.getIndex(0, 0), initState);

        bw.write(maxEatScore + "\n");

        bw.flush();
        bw.close();
        br.close();
    }

    private static void eatAndMove(int prey, State state) {
        state.sharkEatsFish(prey);
        state.moveFishes();

        // Backtrack
        int preyCount = 0;   // size 변수로 실제 사용 크기 조절

        int sharkX = state.fishX[SHARK];
        int sharkY = state.fishY[SHARK];
        int sharkD = state.fishD[SHARK];

        for (int i = 1; i <= 3; i++) {
            sharkX += dx[sharkD];
            sharkY += dy[sharkD];

            if (isOut(sharkX, sharkY)) break;

            int nextPrey = state.getIndex(sharkX, sharkY);
            if (nextPrey == EMPTY) continue;

            preyCount++;
            eatAndMove(nextPrey, state.copy());
        }

        if (preyCount == 0) {
            maxEatScore = Math.max(maxEatScore, state.eatScore);
        }
    }

    private static boolean isOut(int x, int y) {
        return x < 0 || x >= N || y < 0 || y >= N;
    }
}
