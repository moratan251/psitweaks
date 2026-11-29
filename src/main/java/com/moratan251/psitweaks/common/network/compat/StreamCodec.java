package com.moratan251.psitweaks.common.network.compat;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * The subset of the 1.21 {@code StreamCodec} that Psitweaks' messages and synced values use, so the ported code reads
 * the same on Forge 1.20.1. A codec writes a value to a buffer and reads it back.
 */
public interface StreamCodec<B, V> {
    V decode(B buffer);

    void encode(B buffer, V value);

    @FunctionalInterface
    interface StreamEncoder<B, V> {
        void encode(B buffer, V value);
    }

    @FunctionalInterface
    interface StreamMemberEncoder<B, V> {
        void encode(V value, B buffer);
    }

    @FunctionalInterface
    interface StreamDecoder<B, V> {
        V decode(B buffer);
    }

    default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
        StreamCodec<B, V> self = this;
        return new StreamCodec<>() {
            @Override
            public O decode(B buffer) {
                return to.apply(self.decode(buffer));
            }

            @Override
            public void encode(B buffer, O value) {
                self.encode(buffer, from.apply(value));
            }
        };
    }

    static <B, V> StreamCodec<B, V> of(StreamEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return new StreamCodec<>() {
            @Override
            public V decode(B buffer) {
                return decoder.decode(buffer);
            }

            @Override
            public void encode(B buffer, V value) {
                encoder.encode(buffer, value);
            }
        };
    }

    static <B, V> StreamCodec<B, V> ofMember(StreamMemberEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return of((buffer, value) -> encoder.encode(value, buffer), decoder);
    }

    static <B, V> StreamCodec<B, V> unit(V value) {
        return of((buffer, ignored) -> {
        }, buffer -> value);
    }

    static <B, C, T1> StreamCodec<B, C> composite(StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
                                                  Function<T1, C> factory) {
        return of((buffer, value) -> codec1.encode(buffer, getter1.apply(value)),
                buffer -> factory.apply(codec1.decode(buffer)));
    }

    static <B, C, T1, T2> StreamCodec<B, C> composite(StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
                                                      StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
                                                      Fn2<T1, T2, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
        }, buffer -> factory.apply(codec1.decode(buffer), codec2.decode(buffer)));
    }

    static <B, C, T1, T2, T3> StreamCodec<B, C> composite(StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
                                                          StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
                                                          StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
                                                          Fn3<T1, T2, T3, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
        }, buffer -> factory.apply(codec1.decode(buffer), codec2.decode(buffer), codec3.decode(buffer)));
    }

    static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
                                                              StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
                                                              StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
                                                              StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
                                                              Fn4<T1, T2, T3, T4, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
            codec4.encode(buffer, getter4.apply(value));
        }, buffer -> factory.apply(codec1.decode(buffer), codec2.decode(buffer), codec3.decode(buffer),
                codec4.decode(buffer)));
    }

    static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
            StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
            StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
            StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
            Fn6<T1, T2, T3, T4, T5, T6, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
            codec4.encode(buffer, getter4.apply(value));
            codec5.encode(buffer, getter5.apply(value));
            codec6.encode(buffer, getter6.apply(value));
        }, buffer -> factory.apply(codec1.decode(buffer), codec2.decode(buffer), codec3.decode(buffer),
                codec4.decode(buffer), codec5.decode(buffer), codec6.decode(buffer)));
    }

    /** A codec from a plain writer and reader pair, as Forge's message builder takes them. */
    static <B, V> StreamCodec<B, V> fromPair(BiConsumer<V, B> writer, Function<B, V> reader) {
        return of((buffer, value) -> writer.accept(value, buffer), reader::apply);
    }

    @FunctionalInterface
    interface Fn2<A, B, R> {
        R apply(A a, B b);
    }

    @FunctionalInterface
    interface Fn3<A, B, C, R> {
        R apply(A a, B b, C c);
    }

    @FunctionalInterface
    interface Fn4<A, B, C, D, R> {
        R apply(A a, B b, C c, D d);
    }

    @FunctionalInterface
    interface Fn6<A, B, C, D, E, F, R> {
        R apply(A a, B b, C c, D d, E e, F f);
    }
}
