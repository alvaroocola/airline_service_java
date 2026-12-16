package com.airline.ticket.domain.entities;

import java.util.List;
import java.util.function.Function;

/** Genérico: sirve para paginar cualquier tipo sin depender de Spring Data en el dominio. */
public record PageResult<T>(List<T> items, long total) {

    public <R> PageResult<R> map(Function<? super T, R> mapper) {
        return new PageResult<>(items.stream().map(mapper).toList(), total);
    }
}
