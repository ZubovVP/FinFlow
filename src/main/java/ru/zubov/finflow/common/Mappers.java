package ru.zubov.finflow.common;

import java.util.ArrayList;
import java.util.List;

public final class Mappers {

    private Mappers() {
    }

    public static <S, T> List<T> mapAll(List<? extends S> sources, Mapper<? super S, ? extends T> mapper) {
        if (sources == null || mapper == null) {
            throw new IllegalArgumentException();
        }

        ArrayList<T> result = new ArrayList<>(sources.size());

        for (S s : sources) {
            if (s == null) {
                throw new IllegalArgumentException();
            }
            T mapped = mapper.map(s);
            if (mapped == null) {
                throw new IllegalArgumentException();
            }
            result.add(mapped);
        }
        return result;
    }
}
