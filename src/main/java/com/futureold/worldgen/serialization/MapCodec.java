package com.futureold.worldgen.serialization;

import java.util.function.Function;
import java.util.function.Supplier;

import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Shim of DataFixerUpper's {@code MapCodec}: reads a value from the fields of a JSON object. */
public abstract class MapCodec<A> {

    /** The only primitive: the value from the object's fields. */
    public abstract DataResult<A> decodeMap(JsonObject input);

    public static <A> MapCodec<A> unit(A value) {
        return unit(() -> value);
    }

    public static <A> MapCodec<A> unit(Supplier<A> value) {
        return new MapCodec<A>() {

            @Override
            public DataResult<A> decodeMap(JsonObject input) {
                return DataResult.success(value.get());
            }
        };
    }

    /** DFU's: a codec (not a map codec) of the one value. */
    public static <A> Codec<A> unitCodec(A value) {
        return unit(value).codec();
    }

    /** A codec of a whole object as a map codec (DFU's: the codec is trusted to read a map). */
    public static <A> MapCodec<A> assumeMapUnsafe(Codec<A> codec) {
        return new MapCodec<A>() {

            @Override
            public DataResult<A> decodeMap(JsonObject input) {
                return codec.decodeJson(input);
            }
        };
    }

    public static <A> MapCodec<A> recursive(String name, Function<Codec<A>, MapCodec<A>> wrapped) {
        Codec<A>[] self = new Codec[1];
        Codec<A> ref = in -> self[0].decodeJson(in);
        MapCodec<A> map = wrapped.apply(ref);
        self[0] = map.codec();
        return map;
    }

    public Codec<A> codec() {
        MapCodec<A> self = this;
        return in -> in != null && in.isJsonObject() ? self.decodeMap(in.getAsJsonObject())
            : DataResult.error(() -> "Not a map: " + in);
    }

    public <O> RecordCodecBuilder<O, A> forGetter(Function<O, A> getter) {
        return RecordCodecBuilder.of(getter, this);
    }

    public <S> MapCodec<S> xmap(Function<? super A, ? extends S> to, Function<? super S, ? extends A> from) {
        MapCodec<A> self = this;
        return new MapCodec<S>() {

            @Override
            public DataResult<S> decodeMap(JsonObject input) {
                return self.decodeMap(input).map(to);
            }
        };
    }

    public <S> MapCodec<S> flatXmap(Function<? super A, ? extends DataResult<? extends S>> to,
        Function<? super S, ? extends DataResult<? extends A>> from) {
        MapCodec<A> self = this;
        return new MapCodec<S>() {

            @Override
            public DataResult<S> decodeMap(JsonObject input) {
                return self.decodeMap(input).flatMap(a -> (DataResult<S>) to.apply(a));
            }
        };
    }

    public MapCodec<A> validate(Function<A, DataResult<A>> checker) {
        MapCodec<A> self = this;
        return new MapCodec<A>() {

            @Override
            public DataResult<A> decodeMap(JsonObject input) {
                return self.decodeMap(input).flatMap(checker);
            }
        };
    }

    public MapCodec<A> orElse(A value) {
        MapCodec<A> self = this;
        return new MapCodec<A>() {

            @Override
            public DataResult<A> decodeMap(JsonObject input) {
                DataResult<A> r = self.decodeMap(input);
                return r.isSuccess() ? r : DataResult.success(value);
            }
        };
    }

    /** DFU's: the value when the field is missing or wrong (the error goes to onError). */
    public MapCodec<A> orElseGet(java.util.function.Consumer<String> onError, java.util.function.Supplier<? extends A> value) {
        MapCodec<A> self = this;
        return new MapCodec<A>() {

            @Override
            public DataResult<A> decodeMap(JsonObject input) {
                DataResult<A> r = self.decodeMap(input);
                return r.isSuccess() ? r : DataResult.success(value.get());
            }
        };
    }

    public MapCodec<A> stable() {
        return this;
    }

    public MapCodec<A> deprecated(int since) {
        return this;
    }

    public MapCodec<A> withLifecycle(Lifecycle lifecycle) {
        return this;
    }

    public <B> MapCodec<B> dependent(MapCodec<B> ignored) {
        throw new UnsupportedOperationException("MapCodec.dependent");
    }

    /** The field's raw JSON, for codecs that look at it before decoding. */
    public static JsonElement field(JsonObject input, String name) {
        return input.get(name);
    }
}
