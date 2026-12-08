import java.io.*;
import java.util.*;

public class Main{
    static int[] q;
    static int n, d, k, c, res;
    static Map<Integer, Integer> map;
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        n = Integer.parseInt(st.nextToken());
        d = Integer.parseInt(st.nextToken());
        k = Integer.parseInt(st.nextToken());
        c = Integer.parseInt(st.nextToken());

        q = new int[n + k]; // 맨 뒤에서 이어지는 k개까지 확인해주기

        for (int i = 0; i < n; i++){
            q[i] = Integer.parseInt(br.readLine());
        }

        for (int i = n; i < n + k - 1; i++){
            q[i] = q[i - n];
        }

        res = 0;
        map = new HashMap<>();
        map.put(c, 1);

        for (int i = 0; i < k; i++){
            map.put(q[i], map.getOrDefault(q[i], 0) + 1);
        }

        res = Math.max(res, map.size());

        int front = 0; int back = k;

        while (front < n - 1){

            int del = q[front];
            map.put(del, map.get(del) - 1);

            if (map.get(del) == 0){
                map.remove(del);
            }

            map.put(q[back], map.getOrDefault(q[back], 0) + 1);
            res = Math.max(res, map.size());

            front++;
            back++;
        }
        System.out.println(res);
    }
}