package ru.zubov.finflow.common;

import java.util.function.Function;

public final class Result<T, E> {
    private final T value;
    private final E error;

    private Result(T value, E error) {
        this.value = value;
        this.error = error;
    }

    public static <T, E> Result<T, E> success(T value) {
        if (value == null) {
            throw new IllegalArgumentException();
        }
        return new Result<>(value, null);
    }

    public static <T, E> Result<T, E> failure(E error) {
        if (error == null) {
            throw new IllegalArgumentException();
        }
        return new Result<>(null, error);
    }

    public <R> Result<R, E> map(Function<? super T, ? extends R> mapper) {
        if (mapper == null) {
            throw new IllegalArgumentException();
        }

        return isSuccess() ? Result.success(mapper.apply(value)) : Result.failure(error);
    }

    public boolean isSuccess() {
        return error == null;
    }

    public T value() {
        if (!this.isSuccess()) {
            throw new IllegalStateException();
        }
        return value;
    }

    public E error() {
        if (this.isSuccess()) {
            throw new IllegalStateException();
        }
        return error;
    }
}
