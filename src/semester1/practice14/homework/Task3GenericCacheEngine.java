package semester1.practice14.homework;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

abstract class MediaAsset {
    private final String assetId;
    private final String title;
    private final double sizeMb;

    public MediaAsset(String assetId, String title, double sizeMb) {
        if (!Double.isFinite(sizeMb) || sizeMb <= 0) {
            throw new IllegalArgumentException("Розмір файлу має бути додатним");
        }
        this.assetId = Objects.requireNonNull(assetId);
        this.title = Objects.requireNonNull(title);
        this.sizeMb = sizeMb;
    }

    public String getAssetId() { return assetId; }
    public String getTitle() { return title; }
    public double getSizeMb() { return sizeMb; }

    public abstract String getMediaType();
    public abstract String getPlaybackInfo();
}

class VideoClip extends MediaAsset {
    private final String resolution;
    private final int durationSec;

    public VideoClip(String assetId, String title, double sizeMb, String resolution, int durationSec) {
        super(assetId, title, sizeMb);
        if (durationSec <= 0) throw new IllegalArgumentException("Тривалість має бути додатною");
        this.resolution = Objects.requireNonNull(resolution);
        this.durationSec = durationSec;
    }

    @Override
    public String getMediaType() { return "VIDEO"; }

    @Override
    public String getPlaybackInfo() { return resolution + ", " + durationSec + " сек"; }
}

class AudioTrack extends MediaAsset {
    private final int bitrateKbps;
    private final String artist;

    public AudioTrack(String assetId, String title, double sizeMb, int bitrateKbps, String artist) {
        super(assetId, title, sizeMb);
        if (bitrateKbps <= 0) throw new IllegalArgumentException("Бітрейт має бути додатним");
        this.bitrateKbps = bitrateKbps;
        this.artist = Objects.requireNonNull(artist);
    }

    @Override
    public String getMediaType() { return "AUDIO"; }

    @Override
    public String getPlaybackInfo() { return artist + ", " + bitrateKbps + " kbps"; }
}

class LruCache<K, V> extends LinkedHashMap<K, V> {
    private final int maxCapacity;
    private int hits = 0;
    private int misses = 0;
    private int evictions = 0;

    public LruCache(int maxCapacity) {
        super(maxCapacity, 0.75f, true);
        if (maxCapacity <= 0) throw new IllegalArgumentException("Ємність кешу має бути додатною");
        this.maxCapacity = maxCapacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        if (size() > maxCapacity) {
            evictions++;
            System.out.println("  [EVICT #" + evictions + "] Витіснено найдавніший елемент: " + eldest.getKey());
            return true;
        }
        return false;
    }

    public V fetch(K key) {
        V value = super.get(key);
        if (value != null) {
            hits++;
        } else {
            misses++;
        }
        return value;
    }

    public int getHits() { return hits; }
    public int getMisses() { return misses; }
    public int getEvictions() { return evictions; }
    public int getMaxCapacity() { return maxCapacity; }

    public double getHitRate() {
        int total = hits + misses;
        return total == 0 ? 0.0 : (hits * 100.0) / total;
    }
}

public class Task3GenericCacheEngine {
    public static void main(String[] args) {
        LruCache<String, MediaAsset> mediaCache = new LruCache<>(3);
        mediaCache.put("VID-01", new VideoClip("VID-01", "Java Generics Lecture", 420.5, "1080p", 2700));
        mediaCache.put("AUD-01", new AudioTrack("AUD-01", "Lo-Fi Coding Beats", 18.4, 320, "SynthWave Studio"));
        mediaCache.put("VID-02", new VideoClip("VID-02", "Big-O Visualization", 315.0, "4K", 1450));

        System.out.println("LRU-КЕШ МЕДІАФАЙЛІВ (maxCapacity = " + mediaCache.getMaxCapacity() + ")");
        System.out.println("Початковий порядок ключів: " + mediaCache.keySet());

        MediaAsset hit1 = mediaCache.fetch("VID-01");
        System.out.println("[HIT]  fetch('VID-01') -> " + hit1.getTitle() + " | порядок: " + mediaCache.keySet());
        assert mediaCache.keySet().toString().equals("[AUD-01, VID-02, VID-01]");

        MediaAsset miss1 = mediaCache.fetch("UNKNOWN");
        System.out.println("[MISS] fetch('UNKNOWN') -> " + miss1);
        assert miss1 == null;

        System.out.println("Додавання AUD-02...");
        mediaCache.put("AUD-02", new AudioTrack("AUD-02", "Tech Podcast Ep.14", 45.6, 192, "DevTalk UA"));
        System.out.println("Порядок після вставки AUD-02: " + mediaCache.keySet());
        assert !mediaCache.containsKey("AUD-01") && mediaCache.getEvictions() == 1;

        MediaAsset hit2 = mediaCache.fetch("VID-02");
        System.out.println("[HIT]  fetch('VID-02') -> " + hit2.getTitle() + " | порядок: " + mediaCache.keySet());

        System.out.println("Додавання VID-03...");
        mediaCache.put("VID-03", new VideoClip("VID-03", "Map Internals Deep Dive", 510.0, "1080p", 3120));
        System.out.println("Порядок після вставки VID-03: " + mediaCache.keySet());
        assert !mediaCache.containsKey("VID-01") && mediaCache.getEvictions() == 2;
        assert mediaCache.keySet().toString().equals("[AUD-02, VID-02, VID-03]");

        System.out.println("\nФінальний стан кешу (LRU -> MRU):");
        double totalSizeMb = 0.0;
        int idx = 1;
        for (MediaAsset asset : mediaCache.values()) {
            totalSizeMb += asset.getSizeMb();
            System.out.printf(Locale.US, "  %d. [%s] %s | %-23s | %-28s | %.1f МБ%n",
                    idx++, asset.getMediaType(), asset.getAssetId(), asset.getTitle(),
                    asset.getPlaybackInfo(), asset.getSizeMb());
        }
        System.out.printf(Locale.US, "Загальний обсяг: %.1f МБ (%d / %d слотів)%n",
                totalSizeMb, mediaCache.size(), mediaCache.getMaxCapacity());
        System.out.printf(Locale.US, "Метрики: Hits = %d | Misses = %d | Hit Rate = %.2f%% | Evictions = %d%n",
                mediaCache.getHits(), mediaCache.getMisses(), mediaCache.getHitRate(), mediaCache.getEvictions());

        assert Math.abs(totalSizeMb - 870.6) < 0.000001;
        assert mediaCache.getHits() == 2 && mediaCache.getMisses() == 1 && mediaCache.getEvictions() == 2;
        assert Math.abs(mediaCache.getHitRate() - (200.0 / 3.0)) < 0.0001;
    }
}
