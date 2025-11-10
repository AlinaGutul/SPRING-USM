package com.example.carbooking.util.mappers;

import java.util.function.Function;

public interface Mapper<T, R> extends Function<T, R> {
    R map(T input);

    @Override
    default R apply(T t){
        return this.map(t);
    }
}
