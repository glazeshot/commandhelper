package com.kip.commandhelper;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

/**
 * Picker screen: categories on the left, templates on the right.
 * Only uses stock widgets, so it needs no custom drawing code.
 */
public class CommandHelperScreen extends Screen {
    private static final int ROWS = 7;

    private final Screen parent;
    private final Consumer<String> apply;
    private final List<Templates.Category> cats = Templates.get();
    private int cat = 0;
    private int page = 0;

    public CommandHelperScreen(Screen parent, Consumer<String> apply) {
        super(Component.literal("Command Helper"));
        this.parent = parent;
        this.apply = apply;
    }

    public static void open(Screen parent, Consumer<String> apply) {
        Minecraft.getInstance().setScreen(new CommandHelperScreen(parent, apply));
    }

    /**
     * Puts a template into a text box. Text between << and >> is the part you are
     * meant to edit: it gets selected, so just start typing to replace it.
     * addSlash = true for chat (needs a leading /), false for command blocks.
     */
    public static void fill(EditBox box, String template, boolean addSlash) {
        int s = template.indexOf("<<");
        int e = template.indexOf(">>");
        String clean = template.replace("<<", "").replace(">>", "");
        if (addSlash) clean = "/" + clean;
        box.setValue(clean);
        if (s >= 0 && e > s) {
            int off = addSlash ? 1 : 0;
            box.setCursorPosition(e - 2 + off);
            box.setHighlightPos(s + off);
        }
    }

    @Override
    protected void init() {
        int x0 = this.width / 2 - 190;
        int y0 = 30;

        this.addRenderableWidget(new StringWidget(this.width / 2 - 100, 10, 200, 12,
                Component.literal("Command Helper").withStyle(ChatFormatting.BOLD), this.font).alignCenter());

        for (int i = 0; i < cats.size(); i++) {
            final int idx = i;
            String name = (i == cat ? "> " : "") + cats.get(i).name();
            this.addRenderableWidget(Button.builder(Component.literal(name), b -> {
                this.cat = idx;
                this.page = 0;
                this.rebuildWidgets();
            }).bounds(x0, y0 + i * 22, 110, 20).build());
        }

        if (cats.isEmpty()) return;
        List<Templates.Entry> entries = cats.get(cat).entries();
        int start = page * ROWS;
        for (int r = 0; r < ROWS; r++) {
            int idx = start + r;
            if (idx >= entries.size()) break;
            Templates.Entry en = entries.get(idx);
            String tip = en.command().replace("<<", "").replace(">>", "")
                    + (en.note().isEmpty() ? "" : "\n\n" + en.note());
            this.addRenderableWidget(Button.builder(Component.literal(en.label()), b -> pick(en))
                    .bounds(x0 + 120, y0 + r * 22, 260, 20)
                    .tooltip(Tooltip.create(Component.literal(tip)))
                    .build());
        }

        int pages = (entries.size() + ROWS - 1) / ROWS;
        if (pages > 1) {
            int py = y0 + ROWS * 22 + 2;
            Button prev = Button.builder(Component.literal("<"), b -> { page--; rebuildWidgets(); })
                    .bounds(x0 + 120, py, 60, 20).build();
            prev.active = page > 0;
            Button next = Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); })
                    .bounds(x0 + 320, py, 60, 20).build();
            next.active = page < pages - 1;
            this.addRenderableWidget(prev);
            this.addRenderableWidget(next);
            this.addRenderableWidget(new StringWidget(x0 + 190, py + 5, 120, 12,
                    Component.literal("Page " + (page + 1) + " / " + pages), this.font).alignCenter());
        }

        this.addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(this.width / 2 - 50, this.height - 26, 100, 20).build());
    }

    private void pick(Templates.Entry entry) {
        // Re-opening the parent re-creates its text box, so fill it AFTER the switch.
        this.minecraft.setScreen(parent);
        apply.accept(entry.command());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
