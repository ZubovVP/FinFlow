package ru.zubov.finflow.collections;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

public class HashCollisionTest {

    @Test
    void shouldPreserveDistinctKeysWithIdenticalHashCodes() {
        MiniHashTable<PoorHashKey, Integer> hashTable = new MiniHashTable<>();
        for (int i = 0; i < 1000; i++) {
            hashTable.put(new PoorHashKey(i), i);
        }

        assertEquals(1000, hashTable.size());

        for (int i = 0; i < 1000; i++) {
            assertEquals(i, hashTable.get(new PoorHashKey(i)));
        }

    }

    @Test
    void shouldReplaceEqualKeyDespiteHashCollisions() {
        MiniHashTable<PoorHashKey, Integer> hashTable = new MiniHashTable<>();

        hashTable.put(new PoorHashKey(1), 10);
        hashTable.put(new PoorHashKey(2), 20);

        assertEquals(10, hashTable.put(new PoorHashKey(1), 30));

        assertEquals(2, hashTable.size());
        assertEquals(30, hashTable.get(new PoorHashKey(1)));
        assertEquals(20, hashTable.get(new PoorHashKey(2)));
    }

    @Test
    void shouldPreserveDistinctKeysInStandardHashMap() {
        Map<PoorHashKey, Integer> map = new HashMap<>();

        for (int i = 0; i < 1_000; i++) {
            map.put(new PoorHashKey(i), i);
        }

        assertEquals(1_000, map.size());

        for (int i = 0; i < 1_000; i++) {
            assertEquals(i, map.get(new PoorHashKey(i)));
        }

        assertEquals(500, map.put(new PoorHashKey(500), -1));
        assertEquals(1_000, map.size());
        assertEquals(-1, map.get(new PoorHashKey(500)));
    }

}
