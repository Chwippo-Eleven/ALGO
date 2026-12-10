import java.io.*;
import java.util.*;

public class Main {
	static class Point {
		int x;
		int y;
		public Point(int x, int y){
			this.x = x;
			this.y = y;
		}
	}
	static BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
	static StringTokenizer st;
	static int N, M;
	static int[][] arr;
	static int maxSafeArea = 0;
	static int safeArea = 0;
	static List<Point> virus = new ArrayList<>();
	static int[] dx = {-1,1,0,0}, dy={0,0,-1,1};
	public static void main(String[] args) throws IOException {
		st = new StringTokenizer(br.readLine());

		N = Integer.parseInt(st.nextToken());
		M = Integer.parseInt(st.nextToken());
		arr = new int[N][M];

		for(int i = 0; i<N; i++){
			st = new StringTokenizer(br.readLine());
			for(int j = 0; j<M; j++){
				arr[i][j] = Integer.parseInt(st.nextToken());
				if(arr[i][j] == 0) safeArea++;
				else if(arr[i][j] == 2) virus.add(new Point(i, j));
			}
		}

		dfs(0, 0, arr);
		System.out.print(maxSafeArea);

	}
	public static void dfs(int depth, int start, int[][] arr){
		if(depth == 3){
			maxSafeArea = Math.max(maxSafeArea, bfs(arr));
			return;
		}

		for(int i = start; i<N*M; i++){
			int x = i/M;
			int y = i%M;
			if(arr[x][y] == 0){
				arr[x][y] = 1;
				dfs(depth+1, i+1, arr);
				arr[x][y] = 0;
			}
		}
	}

	public static int bfs(int[][] arr){
		Queue<Point> q = new ArrayDeque<>();
		boolean[][] visited = new boolean[N][M];
		int cnt = 0;
		for(Point p : virus){
			q.offer(new Point(p.x, p.y));
		}

		while(!q.isEmpty()){
			Point cur = q.poll();
			for(int i = 0; i<4; i++){
				int nx = cur.x + dx[i];
				int ny = cur.y + dy[i];

				if(nx<0 || ny<0 || nx>=N || ny>=M || visited[nx][ny]) continue;
				if(arr[nx][ny] == 0){
					q.offer(new Point(nx, ny));
					visited[nx][ny] = true;
					cnt++;
				}

			}
		}

		return safeArea - cnt - 3;
	}

}
