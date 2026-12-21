package dev.peckandperch.client;

import dev.peckandperch.coop.CoopNotebookPayload;
import dev.peckandperch.coop.CoopRefreshPayload;
import dev.peckandperch.coop.CoopReport;
import dev.peckandperch.coop.CoopSnapshot;
import dev.peckandperch.coop.FeederRules;
import dev.peckandperch.nest.BroodingMachine;
import dev.peckandperch.platform.Services;
import dev.peckandperch.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Extras §4.4: the coop notebook, a read-only window in the vanilla inventory style with one tab per
 * section. Draws only vanilla sprites by id and item icons, so resource packs restyle it. Asks the
 * server for fresh numbers every 40 ticks.
 */
public class CoopNotebookScreen extends Screen {

    private static final String KEY = "gui.peckandperch.coop.";
    private static final int REFRESH_TICKS = 40;
    private static final int W = 196;
    private static final int H = 186;
    private static final int TAB_W = 28;
    private static final int TAB_H = 32;
    private static final int PAD = 8;
    private static final int ROW = 18;
    private static final int TILE_H = 22;
    private static final int TICKS_PER_DAY = 24000;
    private static final int TICKS_PER_HOUR = 1000;

    private static final int TEXT = 0xFF404040;
    private static final int FADED = 0xFF6A6A6A;
    private static final int GREEN = 0xFF3C9A3C;
    private static final int RED = 0xFFC03030;
    private static final int GOLD = 0xFFE0A020;
    private static final int ORANGE = 0xFFE07020;

    private static final Identifier YES = Identifier.withDefaultNamespace("container/beacon/confirm");
    private static final Identifier NO = Identifier.withDefaultNamespace("container/beacon/cancel");
    private static final Identifier FLAME = Identifier.withDefaultNamespace("container/furnace/lit_progress");

    private final BlockPos board;
    private CoopSnapshot snapshot;
    private List<CoopReport.Page> pages;
    private CoopReport.Page page = CoopReport.Page.SUMMARY;
    private int ticks;
    private int pageTicks;
    private int left;
    private int top;

    /** One list line: icon, label, value on the right, an optional bar under the label and an optional badge. */
    private record Row(ItemStack icon, Component label, Component value, float bar, int color,
                       @Nullable Identifier badge, @Nullable ItemStack badgeItem, @Nullable Component tooltip) {
        static Row text(ItemStack icon, Component label) {
            return new Row(icon, label, Component.empty(), -1, 0, null, null, null);
        }
    }

    private record Tile(ItemStack icon, int count, String key) {
    }

    private CoopNotebookScreen(CoopNotebookPayload payload) {
        super(payload.title());
        this.board = payload.pos();
        update(payload.snapshot());
    }

    private void update(CoopSnapshot snapshot) {
        this.snapshot = snapshot;
        this.pages = CoopReport.pages(snapshot);
        if (!pages.contains(page)) {
            page = CoopReport.Page.SUMMARY;
        }
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = Math.max(TAB_H, (height - H + TAB_H) / 2);
    }

    @Override
    public void tick() {
        pageTicks++;
        if (++ticks % REFRESH_TICKS == 0) {
            Services.PLATFORM.sendToServer(new CoopRefreshPayload(board));
        }
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    // ---- tabs ----

    private int tabX(int index) {
        return left + index * (TAB_W + 4);
    }

    private int tabY() {
        return top - TAB_H + 4;
    }

    private void tab(GuiGraphicsExtractor g, int index, boolean selected) {
        String part = index == 0 ? "left" : "middle";
        g.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("advancements/tab_above_" + part + (selected ? "_selected" : "")),
                tabX(index), tabY(), TAB_W, TAB_H);
    }

    private static ItemStack tabIcon(CoopReport.Page p) {
        return stack(switch (p) {
            case SUMMARY -> ModItems.COOP_BOARD.get();
            case FLOCK -> Items.CHICKEN_SPAWN_EGG;
            case NESTS -> ModItems.NEST.get();
            case EQUIPMENT -> ModItems.INCUBATOR.get();
        });
    }

    private static Component tabName(CoopReport.Page p) {
        return Component.translatable(KEY + "tab." + p.name().toLowerCase(Locale.ROOT));
    }

    private int hoveredTab(double mx, double my) {
        for (int i = 0; i < pages.size(); i++) {
            if (mx >= tabX(i) && mx < tabX(i) + TAB_W && my >= tabY() && my < top) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int index = hoveredTab(event.x(), event.y());
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && index >= 0 && pages.get(index) != page) {
            page = pages.get(index);
            pageTicks = 0;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    // ---- drawing ----

    // 26.3 passes the mouse and partial ticks to the render calls instead of keeping them on the extractor
    private int mouseX, mouseY;
    private float partialTicks;

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(g, mouseX, mouseY, partialTicks);
        for (int i = 0; i < pages.size(); i++) {
            if (pages.get(i) != page) {
                tab(g, i, false);
            }
        }
        panel(g, left, top, W, H);
        tab(g, pages.indexOf(page), true);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTicks) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.partialTicks = partialTicks;
        super.extractRenderState(g, mouseX, mouseY, partialTicks);
        for (int i = 0; i < pages.size(); i++) {
            g.fakeItem(tabIcon(pages.get(i)), tabX(i) + 6, tabY() + 9);
        }
        g.text(font, title, left + PAD, top + 6, TEXT, false);
        Component header = tabName(page);
        g.text(font, header, left + W - PAD - font.width(header), top + 6, FADED, false);

        int y = top + 18;
        switch (page) {
            case SUMMARY -> summary(g, y);
            case FLOCK -> rows(g, flockRows(), tiles(g, y, List.of(
                    new Tile(stack(Items.CHICKEN_SPAWN_EGG), snapshot.hens(), "hens"),
                    new Tile(stack(Items.FEATHER), snapshot.roosters(), "roosters"),
                    new Tile(stack(Items.EGG), snapshot.chicks(), "chicks"),
                    new Tile(stack(ModItems.NEST.get()), snapshot.broody(), "broody"))));
            case NESTS -> rows(g, broodRows(), tiles(g, y, List.of(
                    new Tile(stack(ModItems.NEST.get()), snapshot.nests(), "nests"),
                    new Tile(stack(Items.EGG), snapshot.fertile(), "fertile"),
                    new Tile(stack(Items.BROWN_EGG), snapshot.infertile(), "infertile"),
                    new Tile(stack(ModItems.ROTTEN_EGG.get()), snapshot.rotten(), "rotten"))));
            case EQUIPMENT -> rows(g, equipmentRows(), y);
        }

        int tab = hoveredTab(mouseX, mouseY);
        if (tab >= 0) {
            g.setTooltipForNextFrame(font, tabName(pages.get(tab)), mouseX, mouseY);
        }
    }

    private void summary(GuiGraphicsExtractor g, int y) {
        List<CoopReport.Item> checks = CoopReport.checklist(snapshot);
        long done = checks.stream().filter(CoopReport.Item::done).count();
        List<Row> rows = new ArrayList<>();
        for (CoopReport.Item item : checks) {
            String name = item.check().name().toLowerCase(Locale.ROOT);
            rows.add(new Row(stack(switch (item.check()) {
                case NEST -> ModItems.NEST.get();
                case PERCH -> ModItems.PERCH.get();
                case FEEDER -> ModItems.FEEDER.get();
                case ROOSTER -> Items.FEATHER;
            }), Component.translatable(KEY + "check." + name), Component.empty(), -1, 0,
                    item.done() ? YES : NO, null, item.done() ? null : Component.translatable(KEY + "hint." + name)));
        }
        y = rows(g, rows, y) + 4;

        boolean complete = done == checks.size();
        Component status = complete
                ? Component.translatable(KEY + "complete").withStyle(ChatFormatting.BOLD)
                : Component.translatable(KEY + "progress", done, checks.size());
        g.text(font, status, left + (W - font.width(status)) / 2, y, complete ? GOLD : TEXT, complete);
        bar(g, left + PAD, y + 11, W - 2 * PAD, (float) done / checks.size(), complete ? GOLD : GREEN);

        if (snapshot.foxes() > 0) {
            foxAlert(g, top + H - PAD - TILE_H);
        }
    }

    // pulses so a fox near the coop catches the eye
    private void foxAlert(GuiGraphicsExtractor g, int y) {
        float pulse = 0.5F + 0.5F * (float) Math.sin((ticks + partialTicks) * 0.3F);
        int alpha = 0x90 + (int) (0x6F * pulse);
        g.fill(left + PAD, y, left + W - PAD, y + TILE_H, alpha << 24 | 0x8B1A1A);
        g.outline(left + PAD, y, W - 2 * PAD, TILE_H, 0xFF3A0000);
        g.fakeItem(stack(Items.FOX_SPAWN_EGG), left + PAD + 3, y + 3);
        g.text(font, Component.translatable(KEY + "foxes", snapshot.foxes()), left + PAD + 24, y + 7, 0xFFFFFFFF, true);
    }

    /** A 2×2 grid of big counters; returns the y below it. */
    private int tiles(GuiGraphicsExtractor g, int y, List<Tile> tiles) {
        int tileW = (W - 2 * PAD - 4) / 2;
        for (int i = 0; i < tiles.size(); i++) {
            Tile tile = tiles.get(i);
            int x = left + PAD + (i % 2) * (tileW + 4);
            int ty = y + (i / 2) * (TILE_H + 4);
            inset(g, x, ty, tileW, TILE_H);
            g.fakeItem(tile.icon(), x + 3, ty + 3);
            int color = tile.count() > 0 ? TEXT : FADED;
            Component count = Component.literal(String.valueOf(tile.count())).withStyle(ChatFormatting.BOLD);
            g.text(font, count, x + 23, ty + 7, color, false);
            g.text(font, Component.translatable(KEY + tile.key()), x + 27 + font.width(count), ty + 7, color, false);
        }
        return y + 2 * TILE_H + 8;
    }

    /** Draws rows until the panel ends, then "…and N more"; returns the y below them. */
    private int rows(GuiGraphicsExtractor g, List<Row> rows, int y) {
        int fit = (top + H - PAD - y) / ROW;
        int shown = rows.size() > fit ? Math.max(0, fit - 1) : rows.size();
        int x = left + PAD;
        int w = W - 2 * PAD;
        for (int i = 0; i < shown; i++) {
            Row row = rows.get(i);
            boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + ROW - 1;
            inset(g, x, y, w, ROW - 1);
            if (hovered) {
                g.fill(x + 1, y + 1, x + w - 1, y + ROW - 2, 0x40FFFFFF);
            }
            g.fakeItem(row.icon(), x + 1, y);
            int right = x + w - 3;
            if (row.badge() != null) {
                int size = row.badge() == FLAME ? 14 : 16;
                g.blitSprite(RenderPipelines.GUI_TEXTURED, row.badge(), right - size, y + (ROW - 1 - size) / 2, size, size);
                right -= size + 3;
            } else if (row.badgeItem() != null) {
                g.fakeItem(row.badgeItem(), right - 16, y);
                right -= 19;
            }
            g.text(font, row.value(), right - font.width(row.value()), y + (row.bar() < 0 ? 5 : 2), TEXT, false);
            int room = right - font.width(row.value()) - 4 - (x + 20);
            if (row.bar() < 0) {
                g.text(font, fit(row.label(), room), x + 20, y + 5, TEXT, false);
            } else {
                g.text(font, fit(row.label(), room), x + 20, y + 2, TEXT, false);
                bar(g, x + 20, y + 11, right - x - 20, row.bar(), row.color());
            }
            if (hovered && row.tooltip() != null) {
                g.setTooltipForNextFrame(font, row.tooltip(), mouseX, mouseY);
            }
            y += ROW;
        }
        if (shown < rows.size()) {
            g.text(font, Component.translatable(KEY + "more", rows.size() - shown), x + 4, y + 5, FADED, false);
            y += ROW;
        }
        return y;
    }

    private List<Row> flockRows() {
        CoopSnapshot s = snapshot;
        List<Row> rows = new ArrayList<>();
        boolean enough = s.perchSeats() > 0 && s.perchSeats() >= s.adults();
        rows.add(new Row(stack(ModItems.PERCH.get()), Component.translatable(KEY + "perch"),
                Component.literal(s.perchUsed() + "/" + s.perchSeats()),
                s.perchSeats() == 0 ? 0 : (float) s.perchUsed() / s.perchSeats(), enough ? GREEN : RED, null, null,
                Component.translatable(KEY + "perch.tooltip", s.perchSeats(), s.adults())));
        if (s.doors() > 0) { // portinhola §6: only when there are doors
            rows.add(new Row(stack(ModItems.COOP_DOOR.get()), Component.translatable(KEY + "doors"),
                    Component.translatable(KEY + "doors.open", s.doorsOpen(), s.doors()), -1, 0, null, null, null));
        }
        return rows;
    }

    private List<Row> broodRows() {
        List<Row> rows = new ArrayList<>();
        for (int percent : snapshot.broods()) {
            rows.add(new Row(stack(Items.EGG), Component.translatable(KEY + "brood"), remaining(percent), percent / 100F, GOLD,
                    null, null, Component.literal(percent + "%")));
        }
        return rows;
    }

    private List<Row> equipmentRows() {
        List<Row> rows = new ArrayList<>();
        for (CoopSnapshot.Incubator incubator : snapshot.incubators()) {
            ItemStack icon = stack(ModItems.INCUBATOR.get());
            if (incubator.eggs() == 0) {
                rows.add(Row.text(icon, Component.translatable(KEY + "incubator.empty")));
                continue;
            }
            rows.add(new Row(icon, Component.translatable(KEY + "incubator", incubator.eggs()), Component.literal(incubator.percent() + "%"),
                    incubator.percent() / 100F, ORANGE, incubator.heated() ? FLAME : null, incubator.heated() ? null : stack(Items.SNOWBALL),
                    Component.translatable(KEY + (incubator.heated() ? "incubator.warm" : "incubator.cold"))));
        }
        for (int seeds : snapshot.feeders()) {
            rows.add(new Row(stack(ModItems.FEEDER.get()), Component.translatable(KEY + "feeder"), Component.literal(seeds + "/" + FeederRules.CAPACITY),
                    (float) seeds / FeederRules.CAPACITY, seeds > 0 ? GREEN : RED, null, stack(Items.WHEAT_SEEDS),
                    Component.translatable(KEY + "feeder.tooltip", seeds)));
        }
        return rows;
    }

    /** "~1 day" / "~5 h", from the percent a brood has done. */
    static Component remaining(int percent) {
        int ticks = BroodingMachine.HATCH_TICKS - percent * BroodingMachine.HATCH_TICKS / 100;
        return ticks >= TICKS_PER_DAY
                ? Component.translatable(KEY + "days", Math.round(ticks / (float) TICKS_PER_DAY))
                : Component.translatable(KEY + "hours", Math.max(1, Math.round(ticks / (float) TICKS_PER_HOUR)));
    }

    // ---- vanilla-looking primitives ----

    /** The raised gray inventory panel. */
    private static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x + 1, y, x + w - 1, y + h, 0xFF000000);
        g.fill(x, y + 1, x + w, y + h - 1, 0xFF000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFC6C6C6);
        g.fill(x + 1, y + 1, x + w - 3, y + 3, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + 3, y + h - 3, 0xFFFFFFFF);
        g.fill(x + 3, y + h - 3, x + w - 1, y + h - 1, 0xFF555555);
        g.fill(x + w - 3, y + 3, x + w - 1, y + h - 1, 0xFF555555);
    }

    /** A sunken box, as a slot. */
    private static void inset(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFFFFFFFF);
        g.fill(x, y, x + w - 1, y + h - 1, 0xFF373737);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFAAAAAA);
    }

    /** A thin progress bar that fills up briefly each time a tab opens. */
    private void bar(GuiGraphicsExtractor g, int x, int y, int w, float fraction, int color) {
        float t = Math.min(1F, (pageTicks + partialTicks) / 8F);
        float grow = 1 - (1 - t) * (1 - t) * (1 - t);
        g.fill(x, y, x + w, y + 4, 0xFF373737);
        int fill = Math.round((w - 2) * Math.clamp(fraction, 0F, 1F) * grow);
        if (fill > 0) {
            g.fill(x + 1, y + 1, x + 1 + fill, y + 3, color);
        }
    }

    /** Cuts a label that does not fit with an ellipsis, so it never runs under the badge. */
    private Component fit(Component label, int width) {
        String text = label.getString();
        return font.width(text) <= width ? label : Component.literal(font.plainSubstrByWidth(text, width - font.width("…")) + "…");
    }

    private static ItemStack stack(ItemLike item) {
        return new ItemStack(item);
    }

    /** Runs on the client thread when a snapshot arrives. */
    public static void receive(CoopNotebookPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() instanceof CoopNotebookScreen open && open.board.equals(payload.pos())) {
            open.update(payload.snapshot());
        } else if (payload.open()) {
            minecraft.gui.setScreen(new CoopNotebookScreen(payload));
        }
    }
}
