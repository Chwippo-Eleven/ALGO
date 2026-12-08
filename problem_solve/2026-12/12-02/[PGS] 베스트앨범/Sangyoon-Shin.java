import java.util.*;

class Solution {
    public int[] solution(String[] genres, int[] plays) {

        HashMap<String, Integer> genreTotal = new HashMap<>();
        HashMap<String, ArrayList<int[]>> songInfo = new HashMap<>();

        int len = genres.length;

        for (int i = 0; i < len; i++){
            String g = genres[i];
            int p = plays[i];

            genreTotal.put(g, genreTotal.getOrDefault(g, 0) + p);
            songInfo.putIfAbsent(g, new ArrayList<>());
            songInfo.get(g).add(new int[] {i, p});
        }

        ArrayList<String> genreOrder = new ArrayList<>(genreTotal.keySet());
        genreOrder.sort((a, b) -> Integer.compare(genreTotal.get(b), genreTotal.get(a)));

        ArrayList<Integer> pick = new ArrayList<>();

        for (String g : genreOrder){
            ArrayList<int[]> list = songInfo.get(g);

            list.sort((a, b) -> {
                if (a[1] != b[1]) return Integer.compare(b[1], a[1]);
                return Integer.compare(a[0], b[0]);
            });

            pick.add(list.get(0)[0]);
            if (list.size() > 1){
                pick.add(list.get(1)[0]);
            }
        }

        int[] ans = new int[pick.size()];
        for (int i = 0; i < pick.size(); i++){
            ans[i] = pick.get(i);
        }

        return ans;
    }
}