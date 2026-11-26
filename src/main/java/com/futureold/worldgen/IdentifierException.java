// Ported from Minecraft 26.3: net.minecraft.IdentifierException (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen;

import org.apache.commons.lang3.StringEscapeUtils;

public class IdentifierException extends RuntimeException {
   public IdentifierException(final String message) {
      super(StringEscapeUtils.escapeJava(message));
   }

   public IdentifierException(final String message, final Throwable cause) {
      super(StringEscapeUtils.escapeJava(message), cause);
   }
}
