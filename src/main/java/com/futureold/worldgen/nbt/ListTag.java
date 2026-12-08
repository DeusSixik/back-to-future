package com.futureold.worldgen.nbt;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

/** Shim of 26.3's {@code ListTag}: a list of tags (26.3 lets their types mix, as here). */
public final class ListTag extends AbstractList<Tag> implements Tag {

    private final List<Tag> list;

    public ListTag() {
        this(new ArrayList<>());
    }

    ListTag(final List<Tag> list) {
        this.list = list;
    }

    @Override
    public byte getId() {
        return TAG_LIST;
    }

    @Override
    public int size() {
        return this.list.size();
    }

    @Override
    public Tag get(final int index) {
        return this.list.get(index);
    }

    @Override
    public Tag set(final int index, final Tag tag) {
        return this.list.set(index, tag);
    }

    @Override
    public void add(final int index, final Tag tag) {
        this.list.add(index, tag);
    }

    @Override
    public Tag remove(final int index) {
        return this.list.remove(index);
    }

    @Override
    public void clear() {
        this.list.clear();
    }

    public Optional<CompoundTag> getCompound(final int index) {
        return this.getNullable(index) instanceof CompoundTag tag ? Optional.of(tag) : Optional.empty();
    }

    public CompoundTag getCompoundOrEmpty(final int index) {
        return this.getCompound(index).orElseGet(CompoundTag::new);
    }

    public Optional<ListTag> getList(final int index) {
        return this.getNullable(index) instanceof ListTag tag ? Optional.of(tag) : Optional.empty();
    }

    public ListTag getListOrEmpty(final int index) {
        return this.getList(index).orElseGet(ListTag::new);
    }

    public Optional<Integer> getInt(final int index) {
        return this.getOptional(index).flatMap(Tag::asInt);
    }

    public int getIntOr(final int index, final int defaultValue) {
        return this.getNullable(index) instanceof NumericTag tag ? tag.intValue() : defaultValue;
    }

    public Optional<Double> getDouble(final int index) {
        return this.getOptional(index).flatMap(Tag::asDouble);
    }

    public double getDoubleOr(final int index, final double defaultValue) {
        return this.getNullable(index) instanceof NumericTag tag ? tag.doubleValue() : defaultValue;
    }

    public Optional<Float> getFloat(final int index) {
        return this.getOptional(index).flatMap(Tag::asFloat);
    }

    public float getFloatOr(final int index, final float defaultValue) {
        return this.getNullable(index) instanceof NumericTag tag ? tag.floatValue() : defaultValue;
    }

    public Optional<String> getString(final int index) {
        return this.getOptional(index).flatMap(Tag::asString);
    }

    public String getStringOr(final int index, final String defaultValue) {
        return this.getNullable(index) instanceof StringTag(String value) ? value : defaultValue;
    }

    private Tag getNullable(final int index) {
        return index >= 0 && index < this.list.size() ? this.list.get(index) : null;
    }

    private Optional<Tag> getOptional(final int index) {
        return Optional.ofNullable(this.getNullable(index));
    }

    @Override
    public ListTag copy() {
        List<Tag> copy = new ArrayList<>(this.list.size());
        for (Tag tag : this.list) {
            copy.add(tag.copy());
        }
        return new ListTag(copy);
    }

    @Override
    public Optional<ListTag> asList() {
        return Optional.of(this);
    }

    @Override
    public Stream<Tag> stream() {
        return super.stream();
    }

    public Stream<CompoundTag> compoundStream() {
        return this.stream().mapMulti((tag, output) -> {
            if (tag instanceof CompoundTag compound) {
                output.accept(compound);
            }
        });
    }

    @Override
    public JsonElement toJson() {
        JsonArray out = new JsonArray();
        for (Tag tag : this.list) {
            out.add(tag.toJson());
        }
        return out;
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || o instanceof ListTag t && t.list.equals(this.list);
    }

    @Override
    public int hashCode() {
        return this.list.hashCode();
    }
}
