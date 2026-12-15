import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

// BOJ 15686. 치킨 배달

public class Main {
    private static final int INF = Integer.MAX_VALUE;
    private static final int HOUSE = 1;
    private static final int CHICKEN_SHOP = 2;

    private static class Coord {
        int r;
        int c;

        Coord(int r, int c) {
            this.r = r;
            this.c = c;
        }

        int distanceTo(Coord o) {
            return Math.abs(this.r - o.r) + Math.abs(this.c - o.c);
        }
    }

    private static int N, M;
    private static int houseCount;
    private static int shopCount;

    // 집과 치킨집 사이의 거리를 기록
    private static int[][] distance;

    // 선택된 치킨집들을 기록
    private static int[] picks;

    // 결과 기록
    private static int minChickenDist;

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));

        StringTokenizer st = new StringTokenizer(br.readLine());

        N = Integer.parseInt(st.nextToken());
        M = Integer.parseInt(st.nextToken());

        List<Coord> houses = new ArrayList<>();
        List<Coord> chickenShops = new ArrayList<>();

        for (int r = 0; r < N; r++) {
            st = new StringTokenizer(br.readLine());
            for (int c = 0; c < N; c++) {
                int value = Integer.parseInt(st.nextToken());

                if (value == HOUSE) {
                    houses.add(new Coord(r, c));

                } else if (value == CHICKEN_SHOP) {
                    chickenShops.add(new Coord(r, c));
                }
            }
        }

        houseCount = houses.size();         // 집 개수
        shopCount = chickenShops.size();    // 치킨집 개수

        distance = new int[houseCount][shopCount];

        for (int i = 0; i < houseCount; i++) {
            Coord house = houses.get(i);
            for (int j = 0; j < shopCount; j++) {
                Coord chickenShop = chickenShops.get(j);
                distance[i][j] = house.distanceTo(chickenShop);
            }
        }

        pickShops();

        bw.write(minChickenDist + "\n");

        bw.flush();
        bw.close();
        br.close();
    }

    private static void pickShops() {
        minChickenDist = INF;
        picks = new int[M];
        pickShops(0, 0);
    }

    private static void pickShops(int index, int start) {
        if (index == M) {
            int[] chickenDist = new int[houseCount];
            Arrays.fill(chickenDist, INF);

            for (int house = 0; house < houseCount; house++) {
                for (int shop : picks) {
                    chickenDist[house] = Math.min(chickenDist[house], distance[house][shop]);
                }
            }

            minChickenDist = Math.min(minChickenDist, sum(chickenDist));
            return;
        }

        for (int i = start; i <= shopCount - (M - index); i++) {
            picks[index] = i;
            pickShops(index + 1, i + 1);
        }
    }

    private static int sum(int[] arr) {
        int sum = 0;
        for (int x : arr) sum += x;
        return sum;
    }
}
