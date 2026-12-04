package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

class LeaderboardRegistry {
    private final Map<String, Integer> playerScores = new HashMap<>();
    private final NavigableMap<Integer, String> rankedPlayers = new TreeMap<>(Collections.reverseOrder());

    public void registerOrUpdatePlayer(String nickname, int newScore) {
        if (nickname == null || nickname.trim().isEmpty()) return;
        if (playerScores.containsKey(nickname)) {
            int oldScore = playerScores.get(nickname);
            rankedPlayers.remove(oldScore);
        }
        playerScores.put(nickname, newScore);
        rankedPlayers.put(newScore, nickname);
    }

    public int getScore(String nickname) {
        return playerScores.getOrDefault(nickname, -1);
    }

    public int getPlayerCount() {
        return playerScores.size();
    }

    public Map.Entry<Integer, String> getTopEntry() {
        return rankedPlayers.firstEntry();
    }

    public Map.Entry<Integer, String> getLastEntry() {
        return rankedPlayers.lastEntry();
    }

    public boolean hasScoreInRanking(int score) {
        return rankedPlayers.containsKey(score);
    }

    public List<String> getTopPlayers(int limit) {
        List<String> top = new ArrayList<>();
        int count = 0;
        for (Map.Entry<Integer, String> entry : rankedPlayers.entrySet()) {
            if (count >= limit) break;
            top.add(entry.getValue() + "=" + entry.getKey());
            count++;
        }
        return top;
    }

    public void printTopPlayers(int limit) {
        int place = 1;
        for (Map.Entry<Integer, String> entry : rankedPlayers.entrySet()) {
            if (place > limit) break;
            System.out.printf("  #%d | %-11s - %d балів%n", place, entry.getValue(), entry.getKey());
            place++;
        }
    }

    public Map<Integer, String> getPlayersInScoreRange(int maxScore, int minScore) {
        if (maxScore < minScore) {
            throw new IllegalArgumentException("maxScore має бути не меншим за minScore");
        }
        return new LinkedHashMap<>(rankedPlayers.subMap(maxScore, true, minScore, true));
    }

    public Map<String, Integer> getScoresSnapshot() {
        return new HashMap<>(playerScores);
    }
}

public class Task2LeaderboardSortedRegistry {
    public static void main(String[] args) {
        LeaderboardRegistry registry = new LeaderboardRegistry();
        registry.registerOrUpdatePlayer("CyberWolf", 1450);
        registry.registerOrUpdatePlayer("NovaStar", 2100);
        registry.registerOrUpdatePlayer("ByteNinja", 1820);
        registry.registerOrUpdatePlayer("PixelQueen", 2480);
        registry.registerOrUpdatePlayer("ShadowFox", 1290);
        registry.registerOrUpdatePlayer("IronByte", 1960);

        System.out.println("РЕЙТИНГОВА ТАБЛИЦЯ ГРАВЦІВ");
        registry.registerOrUpdatePlayer("ByteNinja", 2220);
        System.out.println("Рахунок ByteNinja оновлено: 1820 -> 2220");
        assert !registry.hasScoreInRanking(1820) && registry.getPlayerCount() == 6;

        int novaScore = registry.getScore("NovaStar");
        int ghostScore = registry.getScore("GhostPlayer");
        System.out.println("Бали NovaStar (O(1)): " + novaScore);
        System.out.println("Бали GhostPlayer (O(1)): " + ghostScore);
        assert novaScore == 2100 && ghostScore == -1;

        System.out.println("\nПовний рейтинг за спаданням:");
        registry.printTopPlayers(registry.getPlayerCount());

        Map.Entry<Integer, String> leader = registry.getTopEntry();
        Map.Entry<Integer, String> last = registry.getLastEntry();
        System.out.println("Лідер (firstEntry): " + leader.getValue() + " (" + leader.getKey() + ")");
        System.out.println("Останнє місце (lastEntry): " + last.getValue() + " (" + last.getKey() + ")");
        System.out.println("ТОП-3: " + registry.getTopPlayers(3));
        assert leader.getValue().equals("PixelQueen") && leader.getKey() == 2480;
        assert last.getValue().equals("ShadowFox") && last.getKey() == 1290;

        Map<Integer, String> range = registry.getPlayersInScoreRange(2300, 1800);
        System.out.println("Діапазон [2300 .. 1800]: " + range + " (" + range.size() + " гравці)");
        assert range.size() == 3 && range.containsKey(2220) && range.containsKey(2100) && range.containsKey(1960);

        boolean nullBlocked = false;
        TreeMap<Integer, String> probeTree = new TreeMap<>(Collections.reverseOrder());
        try {
            probeTree.put(null, "Test");
        } catch (NullPointerException e) {
            nullBlocked = true;
            System.out.println("\nПерехоплено NullPointerException при вставці null-ключа у TreeMap.");
        }
        assert nullBlocked;

        Map<String, Integer> snapshot = registry.getScoresSnapshot();
        snapshot.put("HACKER", 99999);
        System.out.println("Перевірка захисної копії -> getScore(\"HACKER\") = " + registry.getScore("HACKER")
                + " | розмір реєстру: " + registry.getPlayerCount());
        assert registry.getScore("HACKER") == -1 && registry.getPlayerCount() == 6;
    }
}
