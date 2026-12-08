import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Solution {
    private static class Song implements Comparable<Song> {
        int id;
        int play;
        
        Song(int id, int play) {
            this.id = id;
            this.play = play;
        }
        
        @Override
        public int compareTo(Song o) {
            int cmp = Integer.compare(o.play, this.play);
            return cmp != 0 ? cmp : Integer.compare(this.id, o.id);
        }
    }
    
    private static class Genre implements Comparable<Genre> {
        String name;
        int totalPlay;
        List<Song> songs;
        
        Genre(String name) {
            this.name = name;
            this.totalPlay = 0;
            this.songs = new ArrayList<>();
        }
        
        void addSong(Song song) {
            songs.add(song);
            totalPlay += song.play;
        }
        
        @Override
        public int compareTo(Genre o) {
            return Integer.compare(o.totalPlay, this.totalPlay);
        }
    }
    
    public int[] solution(String[] genres, int[] plays) {
        
        // 조회 & 수정에 사용되는 Map
        Map<String, Genre> genreMap = new HashMap<>();
        
        // 정렬 & 순회에 사용되는 List
        List<Genre> genreList = new ArrayList<>();
        
        for (int id = 0; id < genres.length; id++) {
            String name = genres[id];
            int play = plays[id];
            
            // 장르 객체 조회
            Genre genre = genreMap.get(name);
            
            // 없으면 새로 생성
            if (genre == null) {
                // Map과 List에 동일한 객체 추가
                genre = new Genre(name);
                
                genreMap.put(name, genre);
                genreList.add(genre);
            }
            
            // 해당 장르에 새로운 노래 추가
            genre.addSong(new Song(id, play));
        }
        
        List<Integer> bestSongs = new ArrayList<>();
        
        // 재생 횟수의 내림차순으로 장르 정렬
        genreList.sort(Comparator.naturalOrder());
        
        for (Genre genre : genreList) {
            // 장르에 속한 노래들을 정해진 기준에 따라 정렬
            genre.songs.sort(Comparator.naturalOrder());
            
            int genreCount = 0;
            
            for (Song song : genre.songs) {
                bestSongs.add(song.id);
                if (++genreCount >= 2) break;
            }
        }
        
        int n = bestSongs.size();
        int[] bestAlbum = new int[n];
        
        for (int i = 0; i < n; i++) {
            bestAlbum[i] = bestSongs.get(i);
        }
        
        return bestAlbum;
    }
}
