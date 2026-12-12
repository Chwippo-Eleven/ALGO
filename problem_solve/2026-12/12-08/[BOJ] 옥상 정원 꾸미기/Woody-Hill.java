import java.io.*;
import java.util.*;

// BOJ 6198. 옥상 정원 꾸미기

public class Main {
    private static class Building {
        int height; // 건물의 높이
        int views;  // 보이는 옥상정원의 수

        Building(int height, int views) {
            this.height = height;
            this.views = views;
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));

        int N = Integer.parseInt(br.readLine());
        int[] heights = new int[N];

        for (int i = 0; i < N; i++) {
            heights[i] = Integer.parseInt(br.readLine());
        }

        Deque<Building> stack = new ArrayDeque<>();
        long benchmarking = 0L;

        for (int i = N - 1; i >= 0; i--) {
            int height = heights[i];
            int views = 0;

            while (!stack.isEmpty() && height > stack.peek().height) {
                // 특정 건물을 볼 수 있다면, 그 건물의 시야에서 보이는 것도 보인다!
                views += (stack.pop().views + 1);
            }

            benchmarking += views;
            stack.push(new Building(height, views));
        }

        bw.write(benchmarking + "\n");

        bw.flush();
        bw.close();
        br.close();
    }
}
