package com.futureold.worldgen.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Shim of JSpecify's {@code @Nullable}. */
@Retention(RetentionPolicy.CLASS)
@Target({ ElementType.TYPE_USE })
public @interface Nullable {}
