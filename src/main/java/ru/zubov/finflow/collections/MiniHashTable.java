package ru.zubov.finflow.collections;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MiniHashTable<K, V> implements MiniHashTableInterface<K, V> {
    private static final int INITIAL_CAPACITY = 4;
    private static final double LOAD_FACTOR = 0.75;

    private List<List<Map.Entry<K, V>>> buckets;
    private int size = 0;

    public MiniHashTable() {
        buckets = createBuckets(INITIAL_CAPACITY);
    }

    private int bucketIndex(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key must not be null");
        }

        return Math.floorMod(key.hashCode(), buckets.size());
    }

    @Override
    public V put(K key, V value) {
        if (value == null) {
            throw new IllegalArgumentException("Value must not be null");
        }

        List<Map.Entry<K, V>> entries = buckets.get(bucketIndex(key));

        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<K, V> entry = entries.get(i);

            if (entry.getKey().equals(key)) {
                return entries.set(i, Map.entry(entry.getKey(), value))
                        .getValue();
            }
        }

        if (size + 1 > buckets.size() * LOAD_FACTOR) {
            resize();
            entries = buckets.get(bucketIndex(key));
        }

        entries.add(Map.entry(key, value));
        size++;
        return null;
    }

    @Override
    public V get(K key) {
        List<Map.Entry<K, V>> entries = buckets.get(bucketIndex(key));

        for (Map.Entry<K, V> entry : entries) {
            if (entry.getKey().equals(key)) {
                return entry.getValue();
            }
        }

        return null;
    }

    @Override
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    @Override
    public V remove(K key) {
        List<Map.Entry<K, V>> entries = buckets.get(bucketIndex(key));

        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<K, V> entry = entries.get(i);

            if (entry.getKey().equals(key)) {
                size--;
                return entries.remove(i).getValue();
            }
        }

        return null;
    }

    private void resize() {
        List<List<Map.Entry<K, V>>> oldBuckets = buckets;

        int newCapacity = buckets.size() * 2;
        buckets = createBuckets(newCapacity);

        for (List<Map.Entry<K, V>> bucket : oldBuckets) {
            for (Map.Entry<K, V> entry : bucket) {
                int index = bucketIndex(entry.getKey());
                buckets.get(index).add(entry);
            }
        }
    }

    @Override
    public int size() {
        return size;
    }


    private List<List<Map.Entry<K, V>>> createBuckets(int capacity) {
        List<List<Map.Entry<K, V>>> result = new ArrayList<>(capacity);

        for (int i = 0; i < capacity; i++) {
            result.add(new ArrayList<>());
        }

        return result;
    }
}
