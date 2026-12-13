import java.io.*;
import java.util.*;

class Main {
    static class Point {
        int x, y;
        public Point(int x, int y){
            this.x = x;
            this.y = y;
        }
    }
    static int N, M, answer = Integer.MAX_VALUE;
    static int[][] arr;
    static List<Point> chickenHouse = new ArrayList<>(), house = new ArrayList<>();
    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        N = Integer.parseInt(st.nextToken());
        M = Integer.parseInt(st.nextToken());
        arr = new int[N][N];
        for(int i = 0; i<N; i++){
            st = new StringTokenizer(br.readLine());
            for(int j = 0; j<M; j++){
                arr[i][j] = Integer.parseInt(st.nextToken());
                if(arr[i][j] == 2){
                    chickenHouse.add(new Point(i, j));
                }
                else if(arr[i][j] == 1){
                    house.add(new Point(i,j));
                }
            }
        }

        br.close();
        
        //comb
        comb(0, 0, new boolean[chickenHouse.size()], new int[M]);
        System.out.println(answer);
        
    }
    //치킨집 리스트에 있는 치킨집을 M개 고른다
    public static void comb(int count, int start, boolean[] visited, int[] selectedIdx){
        if(count == M){
            answer = Math.min(answer, getChickenDists(selectedIdx));
            return;
        }
        for(int i = start; i<chickenHouse.size(); i++){
            if(visited[i]) continue;
            selectedIdx[count] = i;
            visited[i] = true;
            comb(count+1, i+1, visited, selectedIdx);
            visited[i] = false;
        }
    }

    

    //고른 치킨집과 집 간의 치킨 거리의 합을 구한다
    //치킨거리란 각 집에서 가장 가까운 치킨집과의 거리
    public static int getChickenDists(int[] selectedIdx){
        int result = 0;

        //집 하나를 주고 그 집에서 가장 가까운 치킨 거리를 구한다
        for(Point h : house){
            result += getShortestDist(h, selectedIdx);
        }
        return result;
    }

    //각각의 집에서 가장 가까운 치킨집을 찾아야함
    //그러려면 치킨집은 다 주고 시작 지점(집) 을 모두 넣어야함
    //반대는 어려운게 가장 가까운 지점을 모두 찾았더라도 치세권이 아닌 집이 있을 수 있기 때문
    public static int getShortestDist(Point h, int[] selectedIdx){
        int minDist = Integer.MAX_VALUE;
        for(int idx : selectedIdx){
            int cx = chickenHouse.get(idx).x;
            int cy = chickenHouse.get(idx).y;
            int hx = h.x;
            int hy = h.y;
            minDist = Math.min(minDist, (Math.abs(hx-cx) + Math.abs(hy-cy)));
        }
        return minDist;
    }

    
}
