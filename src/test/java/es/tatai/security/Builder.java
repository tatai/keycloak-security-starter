package es.tatai.security;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

public abstract class Builder<T> {

	public abstract T build(int seed);

	public T build() {
		return this.build(1);
	}

	public List<T> buildList(int items) {
		return Arrays.stream(IntStream.range(0, items).toArray())
			.mapToObj(this::build)
			.toList();
	}

}
