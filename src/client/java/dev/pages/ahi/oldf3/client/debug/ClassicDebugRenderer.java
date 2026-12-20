package dev.pages.ahi.oldf3.client.debug;

import com.mojang.blaze3d.platform.Window;
import dev.pages.ahi.oldf3.client.config.OldF3Config;
import dev.pages.ahi.oldf3.client.mixin.DebugScreenOverlayAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugCustomRenderer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Replaces vanilla's grouped F3 text pass with the pre-grouped two-column layout. */
public final class ClassicDebugRenderer {
    private static final int LINE_HEIGHT = 9;

    // Set while DebugScreenOverlay.extractRenderState is running.
    private static volatile boolean frameActive;

    private ClassicDebugRenderer() {
    }

    public static void beginFrame() {
        frameActive = true;
    }

    public static void endFrame() {
        frameActive = false;
    }

    public static boolean isFrameActive() {
        return frameActive;
    }

    public static void render(DebugScreenOverlayAccessor overlay, GuiGraphicsExtractor graphics) {
        Minecraft minecraft = overlay.oldf3$minecraft();
        if (minecraft == null || minecraft.debugEntries == null) {
            return;
        }

        Collection<ResourceKey<DebugScreenEntry>> enabled = minecraft.debugEntries.getCurrentlyEnabled();
        if (enabled.isEmpty()) {
            return;
        }

        ClassicDebugDisplayer displayer = new ClassicDebugDisplayer();
        Level level = overlay.oldf3$getLevel();
        LevelChunk clientChunk = overlay.oldf3$getClientChunk();
        LevelChunk serverChunk = overlay.oldf3$getServerChunk();

        // Vanilla's display call is suppressed by the mixin, so entries run once here.
        for (ResourceKey<DebugScreenEntry> key : enabled) {
            DebugScreenEntry entry = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.getValue(key);
            if (entry != null) {
                entry.display(displayer, level, clientChunk, serverChunk);
            }
        }

        List<ClassicElement> left = new ArrayList<>();
        List<ClassicElement> right = new ArrayList<>();
        appendSection(left, displayer.leftPriorityLines());
        appendSection(right, displayer.rightPriorityLines());

        List<List<ClassicElement>> groups = displayer.groups().stream()
                .filter(group -> !group.isEmpty())
                .toList();
        int splitAt = (groups.size() + 1) / 2;
        for (int i = 0; i < groups.size(); i++) {
            appendSection(i < splitAt ? left : right, groups.get(i));
        }

        if (minecraft.debugEntries.isOverlayVisible()) {
            appendSection(left, helpLines(overlay));
        }

        trimTrailingBlanks(left);
        trimTrailingBlanks(right);
        Font font = overlay.oldf3$font();
        int width = debugGuiWidth(graphics, minecraft);
        renderColumn(graphics, left, true, font, width);
        renderColumn(graphics, right, false, font, width);
    }

    /** Appends a non-empty section, collapsing blank lines into single separators. */
    private static void appendSection(List<ClassicElement> target, List<ClassicElement> section) {
        if (section.isEmpty()) {
            return;
        }
        if (!target.isEmpty() && !target.get(target.size() - 1).isBlank()) {
            target.add(ClassicElement.blank());
        }
        for (ClassicElement element : section) {
            if (element.isBlank()) {
                if (!target.isEmpty() && !target.get(target.size() - 1).isBlank()) {
                    target.add(ClassicElement.blank());
                }
            } else {
                target.add(element);
            }
        }
    }

    private static void trimTrailingBlanks(List<ClassicElement> elements) {
        while (!elements.isEmpty() && elements.get(elements.size() - 1).isBlank()) {
            elements.remove(elements.size() - 1);
        }
    }

    private static void renderColumn(
            GuiGraphicsExtractor graphics,
            List<ClassicElement> elements,
            boolean leftColumn,
            Font font,
            int columnWidth
    ) {
        int margin = Math.max(0, OldF3Config.margin);
        float textSize = Math.clamp(OldF3Config.textSize, 0.25f, 4.0f);
        int scaledColumnWidth = Math.max(1, (int) (columnWidth / textSize));
        int backgroundColor = OldF3Config.backgroundColorArgb();
        int textColor = OldF3Config.textColorArgb();
        boolean dropShadow = OldF3Config.dropShadow;

        List<PositionedElement> positioned = new ArrayList<>();
        int y = margin;

        // Measure first so all backgrounds draw before any text, preventing wider
        // boxes from covering neighboring glyphs.
        for (ClassicElement element : elements) {
            if (element.isBlank()) {
                y += LINE_HEIGHT;
                continue;
            }

            if (element instanceof ClassicElement.Text text) {
                if (text.value().isEmpty()) {
                    y += LINE_HEIGHT;
                    continue;
                }
                int width = font.width(text.value());
                int x = leftColumn ? margin : scaledColumnWidth - margin - width;
                positioned.add(new PositionedElement(element, x, y, width, LINE_HEIGHT));
                y += LINE_HEIGHT;
            } else if (element instanceof ClassicElement.Custom custom) {
                DebugCustomRenderer renderer = custom.renderer();
                int width = Math.max(0, renderer.width(scaledColumnWidth));
                int height = Math.max(1, renderer.height());
                int x = leftColumn ? margin : scaledColumnWidth - margin - width;
                positioned.add(new PositionedElement(element, x, y, width, height));
                y += height;
            }
        }

        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.scale(textSize, textSize);
        try {
            for (PositionedElement line : positioned) {
                graphics.fill(
                        line.x() - 1,
                        line.y() - 1,
                        line.x() + line.width() + 1,
                        line.y() + line.height() - 1,
                        backgroundColor
                );
            }

            for (PositionedElement line : positioned) {
                if (line.element() instanceof ClassicElement.Text text) {
                    graphics.text(font, text.value(), line.x(), line.y(), textColor, dropShadow);
                } else if (line.element() instanceof ClassicElement.Custom custom) {
                    custom.renderer().extract(
                            graphics,
                            line.x(),
                            line.y(),
                            leftColumn ? DebugColumn.Side.LEFT : DebugColumn.Side.RIGHT
                    );
                }
            }
        } finally {
            pose.popMatrix();
        }
    }

    /** Mirrors DebugScreenOverlay's width calculation to account for the debug GUI scale. */
    private static int debugGuiWidth(GuiGraphicsExtractor graphics, Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int guiScale = window.getGuiScale();
        int debugScale = minecraft.options.debugGuiScale().get();

        if (debugScale == -1) {
            debugScale = guiScale;
        } else if (debugScale == 0) {
            debugScale = window.calculateScale(0, minecraft.isEnforceUnicode()) / 2;
        } else {
            debugScale = window.calculateScale(debugScale, minecraft.isEnforceUnicode());
        }

        if (debugScale < guiScale && debugScale > 0) {
            return window.getWidth() / debugScale;
        }
        return graphics.guiWidth();
    }

    private static List<ClassicElement> helpLines(DebugScreenOverlayAccessor overlay) {
        Minecraft minecraft = overlay.oldf3$minecraft();
        Options options = minecraft.options;
        KeyMapping modifier = options.keyDebugModifier;

        String profiler = formatChart(
                modifier,
                options.keyDebugPofilingChart,
                "Profiler",
                overlay.oldf3$renderProfilerChart()
        );
        String fps = formatChart(
                modifier,
                options.keyDebugFpsCharts,
                minecraft.getSingleplayerServer() != null ? "fps + tps" : "fps",
                overlay.oldf3$renderFpsCharts()
        );
        String network = formatChart(
                modifier,
                options.keyDebugNetworkCharts,
                minecraft.isLocalServer() ? "Ping" : "Bandwidth + Ping",
                overlay.oldf3$renderNetworkCharts()
        );
        String lightmap = formatChart(
                modifier,
                options.keyDebugLightmapTexture,
                "Lightmap",
                overlay.oldf3$showLightmapTexture()
        );

        List<ClassicElement> lines = new ArrayList<>();
        lines.add(ClassicElement.text("Debug charts: " + profiler + "; " + fps + ";"));
        lines.add(ClassicElement.text(network + "; " + lightmap));

        if (minecraft.canUseRestrictedDebugFeatures() && !minecraft.showOnlyReducedInfo()) {
            lines.add(ClassicElement.text(formatKeybind(modifier, options.keyDebugEnvironmentAttributeOptions)
                    + " Environment attributes"));
        }
        lines.add(ClassicElement.text("To edit: press "
                + formatKeybind(modifier, options.keyDebugDebugOptions)));
        return lines;
    }

    private static String formatChart(KeyMapping modifier, KeyMapping key, String label, boolean visible) {
        return formatKeybind(modifier, key) + " " + label + " " + (visible ? "visible" : "hidden");
    }

    private static String formatKeybind(KeyMapping modifier, KeyMapping key) {
        String modifierPart = modifier.isUnbound()
                ? ""
                : modifier.getTranslatedKeyMessage().getString() + "+";
        return "[" + modifierPart + key.getTranslatedKeyMessage().getString() + "]";
    }

    private record PositionedElement(
            ClassicElement element,
            int x,
            int y,
            int width,
            int height
    ) {
    }
}
