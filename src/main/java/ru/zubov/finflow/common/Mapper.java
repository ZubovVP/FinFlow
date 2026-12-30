package ru.zubov.finflow.common;

@FunctionalInterface
public interface Mapper<S, T> {

    T map(S source);
}
