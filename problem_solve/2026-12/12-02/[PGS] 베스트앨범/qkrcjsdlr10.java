import java.util.*;

class Solution {
    public int[] solution(String[] genres, int[] plays) {
        List<Integer> answer = new ArrayList<>();

        Map<String, List<int[]>> mp = new HashMap<>();
        Map<String, Integer> total = new HashMap<>();

        int n = plays.length;

        // 1. 장르별 곡 정보 및 총 재생 횟수 저장
        for (int i = 0; i < n; i++) {
            if (!mp.containsKey(genres[i])) {
                mp.put(genres[i], new ArrayList<>());
            }

            mp.get(genres[i]).add(new int[]{plays[i], i});

            total.put(genres[i], total.getOrDefault(genres[i], 0) + plays[i]);
        }

        // 2. 장르별 총 재생 횟수 내림차순 정렬
        List<Map.Entry<String, Integer>> gr = new ArrayList<>(total.entrySet());

        gr.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        // 3. 장르별 곡 정렬
        for (Map.Entry<String, Integer> entry : gr) {
            String genre = entry.getKey();

            List<int[]> songs = mp.get(genre);

            songs.sort((a, b) -> {
                if (a[0] == b[0]) {
                    return Integer.compare(a[1], b[1]);
                }
                return Integer.compare(b[0], a[0]);
            });

            // 4. 장르별 최대 2곡 선택
            for (int i = 0; i < Math.min(2, songs.size()); i++) {
                answer.add(songs.get(i)[1]);
            }
        }

        // 5. List를 int[]로 변환
        return answer.stream().mapToInt(Integer::intValue).toArray();
    }
}
