import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.StringTokenizer;

// BOJ 2531. 회전 초밥

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));

        StringTokenizer st = new StringTokenizer(br.readLine());

        int N = Integer.parseInt(st.nextToken());   // 접시의 수
        int d = Integer.parseInt(st.nextToken());   // 초밥의 가짓수
        int k = Integer.parseInt(st.nextToken());   // 연속 접시
        int c = Integer.parseInt(st.nextToken());   // 쿠폰 번호

        int[] sushi = new int[N];   // N개의 초밥 배치하기

        for (int i = 0; i < N; i++) {
            sushi[i] = Integer.parseInt(br.readLine());
        }

        int kind = 0;                       // 몇 종류를 먹었는지
        int[] sushiCount = new int[1 + d];  // 종류별로 먹은 개수

        // 초기 설정: 0 ~ (k - 1)
        for (int i = 0; i < k; i++) {
            if (sushiCount[sushi[i]]++ == 0) {
                kind++;
            }
        }

        // 먹을 수 있는 최대 가짓수
        int maxKind = kind;
        if (sushiCount[c] == 0) {
            maxKind += 1;
        }

        // 슬라이딩 윈도우: exc 위치를 제외하고 inc 위치를 추가
        for (int exc = 0; exc < N - 1; exc++) {
            int inc = (exc + k + N) % N;

            if (--sushiCount[sushi[exc]] == 0) {
                kind--;
            }
            if (sushiCount[sushi[inc]]++ == 0) {
                kind++;
            }

            int bonus = sushiCount[c] == 0 ? 1 : 0;
            maxKind = Math.max(maxKind, kind + bonus);
        }

        bw.write(maxKind + "\n");

        bw.flush();
        bw.close();
        br.close();
    }
}
