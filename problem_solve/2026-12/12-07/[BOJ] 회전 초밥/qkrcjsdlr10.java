package boj;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.StringTokenizer;

public class boj2531 {

    public static int n = 0;

    public static int returnIdx(int num){
        return num % n;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();
        StringTokenizer st = new StringTokenizer(br.readLine());

        n = Integer.parseInt(st.nextToken());
        int d = Integer.parseInt(st.nextToken());
        int k = Integer.parseInt(st.nextToken());
        int c = Integer.parseInt(st.nextToken());
        int mx = 0;

        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = Integer.parseInt(br.readLine());
        }

        int left = 0;
        int right = left + k - 1;


        while(left < n){
            HashSet<Integer> eat = new HashSet<>();
            int idx = left;
            while(idx <= right){
                int temp = returnIdx(idx);
                eat.add(arr[temp]);
                idx++;

            }

            eat.add(c);
            mx = Math.max(mx, eat.size());
            left++;
            right++;
        }

        System.out.println(mx);
    }

}
