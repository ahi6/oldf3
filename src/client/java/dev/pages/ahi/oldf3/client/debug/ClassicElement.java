package dev.pages.ahi.oldf3.client.debug;

import net.minecraft.client.gui.components.debug.DebugCustomRenderer;

import java.util.Objects;

/** A single item in a classic debug column, preserving original emission order. */
public sealed interface ClassicElement permits ClassicElement.Text, ClassicElement.Custom, ClassicElement.Blank {
    static ClassicElement text(String value) {
        return new Text(value == null ? "" : value);
    }

    static ClassicElement custom(DebugCustomRenderer renderer) {
        return new Custom(renderer);
    }

    static ClassicElement blank() {
        return new Blank();
    }

    boolean isBlank();

    record Text(String value) implements ClassicElement {
        @Override
        public boolean isBlank() {
            return value.isEmpty();
        }
    }

    record Custom(DebugCustomRenderer renderer) implements ClassicElement {
        public Custom {
            Objects.requireNonNull(renderer, "renderer");
        }

        @Override
        public boolean isBlank() {
            return false;
        }
    }

    record Blank() implements ClassicElement {
        @Override
        public boolean isBlank() {
            return true;
        }
    }
}
