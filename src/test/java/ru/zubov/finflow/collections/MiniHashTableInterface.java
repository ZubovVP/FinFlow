package ru.zubov.finflow.collections;

public interface MiniHashTableInterface<K, V> {
    V put(K key, V value);

    V get(K key);

    boolean containsKey(K key);

    V remove(K key);

    int size();

}
