package boj;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class boj15686 {

    static int n;
    static int m;
    static int res = Integer.MAX_VALUE;
    static int[][] board;

    public static int getDist(int y1, int x1, int y2, int x2){
        return Math.abs(y1 - y2) + Math.abs(x1 - x2);
    }

    public static class Place{
        int r, c;

        Place(int r, int c){
            this.r = r;
            this.c = c;
        }
    }

    public static void selectChicken(int start, List<Place> chicken, List<Integer> temp, List<Place> house){
        if(temp.size() >= m){
            calDist(house, chicken, temp);

            return;
        }


        for(int i = start; i < chicken.size(); i++){
            temp.add(i);
            selectChicken(i + 1, chicken, temp, house);
            temp.remove(temp.size() - 1);
        }
    }

    public static void calDist(List<Place> house, List<Place> chicken, List<Integer> temp){
        int sum = 0;
        for (int i = 0; i < house.size(); i++) {
            int y1 = house.get(i).r;
            int x1 = house.get(i).c;
            int dist = Integer.MAX_VALUE;
            for (int j = 0; j < temp.size(); j++) {
                int y2 = chicken.get(temp.get(j)).r;
                int x2 = chicken.get(temp.get(j)).c;
                dist = Math.min(dist, getDist(y1, x1, y2, x2));
            }
            sum += dist;
        }
        res = Math.min(res, sum);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer stt = new StringTokenizer(br.readLine());

        n = Integer.parseInt(stt.nextToken());
        m = Integer.parseInt(stt.nextToken());

        board = new int[n][n];
        ArrayList<Place> house = new ArrayList<>();
        ArrayList<Place> chicken = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            stt = new StringTokenizer(br.readLine());
            for (int j = 0; j < n; j++) {
                board[i][j] = Integer.parseInt(stt.nextToken());
                if(board[i][j] == 1){
                    house.add(new Place(i, j));
                }else if(board[i][j] == 2){
                    chicken.add(new Place(i, j));
                }
            }
        }
        selectChicken(0, chicken, new ArrayList<>(), house);

        System.out.println(res);
    }

}
