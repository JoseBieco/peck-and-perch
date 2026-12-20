package dev.peckandperch.client;

import dev.peckandperch.coop.CoopReport;
import dev.peckandperch.coop.CoopSnapshot;
import dev.peckandperch.nest.BroodingMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Turns a coop snapshot into book pages, translated on the client. Black book text, bold titles, as vanilla books. */
public final class CoopNotebookPages {

    private static final String KEY = "book.peckandperch.coop.";
    private static final int MAX_LIST = 6;
    private static final int TICKS_PER_DAY = 24000;
    private static final int TICKS_PER_HOUR = 1000;

    private CoopNotebookPages() {
    }

    public static List<Component> build(Component title, CoopSnapshot s) {
        List<Component> pages = new ArrayList<>();
        for (CoopReport.Page page : CoopReport.pages(s)) {
            pages.add(switch (page) {
                case SUMMARY -> summary(title, s);
                case FLOCK -> flock(s);
                case NESTS -> nests(s);
                case EQUIPMENT -> equipment(s);
            });
        }
        return pages;
    }

    private static Component summary(Component title, CoopSnapshot s) {
        MutableComponent page = title.copy().withStyle(ChatFormatting.BOLD).append("\n");
        for (CoopReport.Item item : CoopReport.checklist(s)) {
            page.append("\n").append(Component.literal(item.done() ? "✔ " : "✘ ")
                            .withStyle(item.done() ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_RED))
                    .append(Component.translatable(KEY + "check." + item.check().name().toLowerCase(Locale.ROOT)));
        }
        if (s.foxes() > 0) {
            page.append("\n\n").append(Component.translatable(KEY + "foxes", s.foxes()).withStyle(ChatFormatting.DARK_RED));
        }
        return page;
    }

    private static Component flock(CoopSnapshot s) {
        return heading("flock")
                .append(line("hens", s.hens()))
                .append(line("roosters", s.roosters()))
                .append(line("chicks", s.chicks()))
                .append(line("broody", s.broody()))
                .append(line("perch", s.perchUsed(), s.perchSeats()));
    }

    private static Component nests(CoopSnapshot s) {
        MutableComponent page = heading("nests")
                .append(line("nest_count", s.nests()))
                .append(line("fertile", s.fertile()))
                .append(line("infertile", s.infertile()))
                .append(line("rotten", s.rotten()));
        if (!s.broods().isEmpty()) {
            page.append("\n").append(line("broods"));
            s.broods().stream().limit(MAX_LIST).forEach(percent -> page.append(line("brood", percent,
                    remaining(BroodingMachine.HATCH_TICKS - percent * BroodingMachine.HATCH_TICKS / 100))));
            more(page, s.broods().size());
        }
        return page;
    }

    private static Component equipment(CoopSnapshot s) {
        MutableComponent page = heading("equipment");
        s.incubators().stream().limit(MAX_LIST).forEach(incubator -> page.append(incubator.heated() || incubator.eggs() == 0
                ? line("incubator", incubator.eggs(), incubator.percent())
                : line("incubator_cold", incubator.eggs(), incubator.percent())));
        more(page, s.incubators().size());
        s.feeders().stream().limit(MAX_LIST).forEach(seeds -> page.append(line("feeder", seeds)));
        more(page, s.feeders().size());
        return page;
    }

    /** "about 1 day" / "about 5 hours", from ticks left. */
    static Component remaining(int ticks) {
        return ticks >= TICKS_PER_DAY
                ? Component.translatable(KEY + "days", Math.round(ticks / (float) TICKS_PER_DAY))
                : Component.translatable(KEY + "hours", Math.max(1, Math.round(ticks / (float) TICKS_PER_HOUR)));
    }

    private static void more(MutableComponent page, int total) {
        if (total > MAX_LIST) {
            page.append(line("more", total - MAX_LIST));
        }
    }

    private static MutableComponent heading(String name) {
        return Component.translatable(KEY + name).withStyle(ChatFormatting.BOLD).append("\n");
    }

    private static Component line(String name, Object... args) {
        return Component.literal("\n").append(Component.translatable(KEY + name, args));
    }
}
