package ru.zubov.finflow.collections;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.TreeMap;

public class CollectionsBenchmark {
    private static volatile long checksum;

    public static void main(String[] args) {
        benchmarkIndexedAccess(100);
        benchmarkIndexedAccess(1_000);
        benchmarkIndexedAccess(10_000);

        benchmarkFifo(100);
        benchmarkFifo(1_000);
        benchmarkFifo(10_000);

        benchmarkMapLookup(100);
        benchmarkMapLookup(1_000);
        benchmarkMapLookup(10_000);

        benchmarkHashTableLookup(100);
        benchmarkHashTableLookup(1_000);
        benchmarkHashTableLookup(10_000);

        benchmarkCollisions(100);
        benchmarkCollisions(1_000);
    }

    private static void benchmarkHashTableLookup(int size) {
        System.out.println("Hash table size: " + size);

        MiniHashTable<Integer, Integer> miniHashTable = new MiniHashTable<>();
        Map<Integer, Integer> hashMap = new HashMap<>();

        for (int i = 0; i < size; i++) {
            miniHashTable.put(i, i);
            hashMap.put(i, i);
        }

        Integer[] hitKeys = new Integer[10_000];
        Random random = new Random(42);
        for (int i = 0; i < hitKeys.length; i++) {
            hitKeys[i] = random.nextInt(size);
        }

        for (int i = 0; i < 5; i++) {
            measureHashTableLookup(miniHashTable, hitKeys);
            measureMapLookup(hashMap, hitKeys);
        }

        long[] miniHashTableTimes = new long[10];
        long[] hashMapTimes = new long[10];

        for (int i = 0; i < miniHashTableTimes.length; i++) {
            miniHashTableTimes[i] = measureHashTableLookup(miniHashTable, hitKeys);
            long hashMapChecksum = checksum;

            hashMapTimes[i] = measureMapLookup(hashMap, hitKeys);

            if (hashMapChecksum != checksum) {
                throw new IllegalStateException("Map checksums differ");
            }
        }

        System.out.printf(
                "MiniHashTable: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(miniHashTableTimes) / hitKeys.length,
                (double) min(miniHashTableTimes) / hitKeys.length,
                (double) max(miniHashTableTimes) / hitKeys.length
        );

        System.out.printf(
                "HashMap: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(hashMapTimes) / hitKeys.length,
                (double) min(hashMapTimes) / hitKeys.length,
                (double) max(hashMapTimes) / hitKeys.length
        );

        System.out.println("Checksum: " + checksum);

    }

    private static void benchmarkMapLookup(int size) {
        System.out.println("Map size: " + size);

        Map<Integer, Integer> hashMap = new HashMap<>();
        Map<Integer, Integer> treeMap = new TreeMap<>();

        for (int i = 0; i < size; i++) {
            hashMap.put(i, i);
            treeMap.put(i, i);
        }

        Integer[] hitKeys = new Integer[10_000];
        Integer[] missKeys = new Integer[10_000];

        Random random = new Random(42);

        for (int i = 0; i < hitKeys.length; i++) {
            hitKeys[i] = random.nextInt(size);
        }

        for (int i = 0; i < missKeys.length; i++) {
            missKeys[i] = random.nextInt(size, size * 2);
        }

        benchmarkLookup(hashMap, treeMap, hitKeys, "Hit");
        benchmarkLookup(hashMap, treeMap, missKeys, "Miss");
    }

    private static void benchmarkFifo(int size) {
        System.out.println("FIFO queue size: " + size);

        Queue<Integer> linkedList = new LinkedList<>();
        Queue<Integer> arrayDeque = new ArrayDeque<>(size);

        for (int i = 0; i < size; i++) {
            linkedList.offer(i);
            arrayDeque.offer(i);
        }

        int operations = 10_000;
        for (int i = 0; i < 5; i++) {
            measureFifo(linkedList, operations);
            measureFifo(arrayDeque, operations);
        }

        long[] arrayDequeTimes = new long[10];
        long[] linkedListTimes = new long[10];

        for (int i = 0; i < arrayDequeTimes.length; i++) {
            arrayDequeTimes[i] = measureFifo(arrayDeque, operations);
            long arrayDequeChecksum = checksum;

            linkedListTimes[i] = measureFifo(linkedList, operations);

            if (arrayDequeChecksum != checksum) {
                throw new IllegalStateException("FIFO checksums differ");
            }
        }

        System.out.printf(
                "ArrayDeque: median=%.3f, min=%.3f, max=%.3f ns/pair%n",
                median(arrayDequeTimes) / operations,
                (double) min(arrayDequeTimes) / operations,
                (double) max(arrayDequeTimes) / operations
        );

        System.out.printf(
                "LinkedList: median=%.3f, min=%.3f, max=%.3f ns/pair%n",
                median(linkedListTimes) / operations,
                (double) min(linkedListTimes) / operations,
                (double) max(linkedListTimes) / operations
        );

    }


    private static void benchmarkIndexedAccess(int size) {
        System.out.println("Collection size: " + size);
        List<Integer> arrayList = new ArrayList<>(size);
        List<Integer> linkedList = new LinkedList<>();
        for (int i = 0; i < size; i++) {
            arrayList.add(i);
            linkedList.add(i);
        }

        int[] indices = new int[10000];
        Random random = new Random(42);
        for (int i = 0; i < indices.length; i++) {
            indices[i] = random.nextInt(size);
        }

        for (int i = 0; i < 5; i++) {
            measureIndexedAccess(arrayList, indices);
            measureIndexedAccess(linkedList, indices);
        }

        long[] arrayListTimes = new long[10];
        long[] linkedListTimes = new long[10];

        for (int i = 0; i < arrayListTimes.length; i++) {
            arrayListTimes[i] = measureIndexedAccess(arrayList, indices);
            linkedListTimes[i] = measureIndexedAccess(linkedList, indices);
        }

        System.out.printf(
                "ArrayList: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(arrayListTimes) / indices.length,
                (double) min(arrayListTimes) / indices.length,
                (double) max(arrayListTimes) / indices.length
        );

        System.out.printf(
                "LinkedList: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(linkedListTimes) / indices.length,
                (double) min(linkedListTimes) / indices.length,
                (double) max(linkedListTimes) / indices.length
        );

        System.out.println("Checksum: " + checksum);
    }

    private static <K> long measureMapLookup(Map<K, Integer> map, K[] keys) {
        long sum = 0;
        long start = System.nanoTime();

        for (K key : keys) {
            Integer value = map.get(key);
            if (value != null) {
                sum += value;
            }
        }

        long elapsed = System.nanoTime() - start;
        checksum = sum;

        return elapsed;
    }

    private static <K> long measureHashTableLookup(MiniHashTable<K, Integer> table, K[] keys) {
        long sum = 0;
        long start = System.nanoTime();

        for (K key : keys) {
            Integer value = table.get(key);
            if (value != null) {
                sum += value;
            }
        }

        long elapsed = System.nanoTime() - start;
        checksum = sum;

        return elapsed;
    }

    private static <K> void benchmarkLookup(Map<K, Integer> hashMap, Map<K, Integer> treeMap, K[] keys, String scenario) {

        System.out.println("Scenario: " + scenario);

        for (int i = 0; i < 5; i++) {
            measureMapLookup(hashMap, keys);
            measureMapLookup(treeMap, keys);
        }

        long[] hashMapTimes = new long[10];
        long[] treeMapTimes = new long[10];

        for (int i = 0; i < hashMapTimes.length; i++) {
            hashMapTimes[i] = measureMapLookup(hashMap, keys);
            long hashMapChecksum = checksum;

            treeMapTimes[i] = measureMapLookup(treeMap, keys);

            if (hashMapChecksum != checksum) {
                throw new IllegalStateException("Map checksums differ");
            }
        }

        System.out.printf(
                "HashMap: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(hashMapTimes) / keys.length,
                (double) min(hashMapTimes) / keys.length,
                (double) max(hashMapTimes) / keys.length
        );

        System.out.printf(
                "TreeMap: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(treeMapTimes) / keys.length,
                (double) min(treeMapTimes) / keys.length,
                (double) max(treeMapTimes) / keys.length
        );

        System.out.println("Checksum: " + checksum);
    }

    private static long measureFifo(Queue<Integer> queue, int operations) {
        long sum = 0;
        long start = System.nanoTime();
        for (int i = 0; i < operations; i++) {
            Integer poll = queue.poll();
            sum += poll;
            queue.offer(poll);
        }
        long finish = System.nanoTime();
        checksum = sum;
        return finish - start;
    }

    private static double median(long[] times) {
        long[] sorted = times.clone();
        Arrays.sort(sorted);

        int middle = sorted.length / 2;

        if (sorted.length % 2 == 0) {
            return (sorted[middle - 1] + (double) sorted[middle]) / 2;
        }

        return sorted[middle];
    }

    private static long measureIndexedAccess(List<Integer> list, int[] indices) {
        long sum = 0;
        long start = System.nanoTime();

        for (int index : indices) {
            sum += list.get(index);
        }

        long elapsed = System.nanoTime() - start;
        checksum = sum;

        return elapsed;
    }

    private static long min(long[] times) {
        return Arrays.stream(times).min().orElseThrow();
    }

    private static long max(long[] times) {
        return Arrays.stream(times).max().orElseThrow();
    }

    private static void benchmarkCollisions(int size) {
        System.out.println("Collision benchmark size: " + size);

        MiniHashTable<GoodHashKey, Integer> goodHashTable = new MiniHashTable<>();
        MiniHashTable<PoorHashKey, Integer> poorHashTable = new MiniHashTable<>();

        Map<GoodHashKey, Integer> goodHashMap = new HashMap<>();
        Map<PoorHashKey, Integer> poorHashMap = new HashMap<>();

        for (int i = 0; i < size; i++) {
            goodHashTable.put(new GoodHashKey(i), i);
            poorHashTable.put(new PoorHashKey(i), i);
            goodHashMap.put(new GoodHashKey(i), i);
            poorHashMap.put(new PoorHashKey(i), i);
        }

        GoodHashKey[] goodHashKeys = new GoodHashKey[10_000];
        PoorHashKey[] poorHashKeys = new PoorHashKey[10_000];

        Random random = new Random(42);
        for (int i = 0; i < goodHashKeys.length; i++) {
            int id = random.nextInt(size);
            goodHashKeys[i] = new GoodHashKey(id);
            poorHashKeys[i] = new PoorHashKey(id);
        }

        for (int i = 0; i < 5; i++) {
            measureHashTableLookup(goodHashTable, goodHashKeys);
            measureHashTableLookup(poorHashTable, poorHashKeys);
            measureMapLookup(goodHashMap, goodHashKeys);
            measureMapLookup(poorHashMap, poorHashKeys);
        }

        long[] goodHashTableTimes = new long[10];
        long[] poorHashTableTimes = new long[10];
        long[] goodHashMapTimes = new long[10];
        long[] poorHashMapTimes = new long[10];

        for (int i = 0; i < goodHashTableTimes.length; i++) {
            goodHashMapTimes[i] = measureMapLookup(goodHashMap, goodHashKeys);
            long goodHashMapChecksum = checksum;

            poorHashMapTimes[i] = measureMapLookup(poorHashMap, poorHashKeys);
            long poorHashMapChecksum = checksum;

            goodHashTableTimes[i] = measureHashTableLookup(goodHashTable, goodHashKeys);
            long goodHashTableChecksum = checksum;

            poorHashTableTimes[i] = measureHashTableLookup(poorHashTable, poorHashKeys);
            long poorHashTableChecksum = checksum;

            if (goodHashMapChecksum != poorHashMapChecksum
                    || goodHashMapChecksum != goodHashTableChecksum
                    || goodHashMapChecksum != poorHashTableChecksum) {
                throw new IllegalStateException("Collision checksums differ");
            }
        }

        System.out.printf(
                "goodHashMap: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(goodHashMapTimes) / goodHashKeys.length,
                (double) min(goodHashMapTimes) / goodHashKeys.length,
                (double) max(goodHashMapTimes) / goodHashKeys.length
        );
        System.out.printf(
                "poorHashMap: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(poorHashMapTimes) / poorHashKeys.length,
                (double) min(poorHashMapTimes) / poorHashKeys.length,
                (double) max(poorHashMapTimes) / poorHashKeys.length
        );

        System.out.printf(
                "goodHashTable: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(goodHashTableTimes) / goodHashKeys.length,
                (double) min(goodHashTableTimes) / goodHashKeys.length,
                (double) max(goodHashTableTimes) / goodHashKeys.length
        );
        System.out.printf(
                "poorHashTable: median=%.3f, min=%.3f, max=%.3f ns/op%n",
                median(poorHashTableTimes) / poorHashKeys.length,
                (double) min(poorHashTableTimes) / poorHashKeys.length,
                (double) max(poorHashTableTimes) / poorHashKeys.length
        );
    }
}