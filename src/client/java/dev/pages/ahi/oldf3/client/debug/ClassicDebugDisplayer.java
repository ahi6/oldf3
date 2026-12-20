package dev.pages.ahi.oldf3.client.debug;

import net.minecraft.client.gui.components.debug.DebugCustomRenderer;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Collects 26.4 debug entries in order, keeping facts interleaved with lines and custom renderers. */
public final class ClassicDebugDisplayer implements DebugScreenDisplayer {
    private final List<ClassicElement> leftPriority = new ArrayList<>();
    private final List<ClassicElement> rightPriority = new ArrayList<>();
    private final Map<DebugGroup, List<ClassicElement>> groups = new LinkedHashMap<>();

    public List<ClassicElement> leftPriorityLines() {
        return leftPriority;
    }

    public List<ClassicElement> rightPriorityLines() {
        return rightPriority;
    }

    public Collection<List<ClassicElement>> groups() {
        return groups.values();
    }

    /** Adds a line to the left priority column (used by the optional Sodium compat mixin). */
    public void oldf3$addPriorityLineLeft(String line) {
        leftPriority.add(ClassicElement.text(line));
    }

    @Override
    public void addPriorityLine(String line) {
        ClassicElement element = ClassicElement.text(line);
        // Match classic balancing.
        if (leftPriority.size() > rightPriority.size()) {
            rightPriority.add(element);
        } else {
            leftPriority.add(element);
        }
    }

    @Override
    public void addToGroup(DebugGroup group, Collection<String> lines) {
        List<ClassicElement> elements = group(group);
        for (String line : lines) {
            elements.add(ClassicElement.text(line));
        }
    }

    @Override
    public void addToGroup(DebugGroup group, String line) {
        group(group).add(ClassicElement.text(line));
    }

    @Override
    public void addFactToGroup(DebugGroup group, String name, Consumer<DebugFact> factBuilder) {
        DebugFact fact = new DebugFact();
        factBuilder.accept(fact);
        String value = fact.result().getString();

        name = name == null ? "" : name;
        value = value == null ? "" : value;

        group(group).add(ClassicElement.text(name + ": " + value));
    }

    @Override
    public void addToGroup(DebugGroup group, DebugCustomRenderer renderer) {
        if (renderer != null) {
            group(group).add(ClassicElement.custom(renderer));
        }
    }

    private List<ClassicElement> group(DebugGroup group) {
        return groups.computeIfAbsent(group, ignored -> new ArrayList<>());
    }
}
