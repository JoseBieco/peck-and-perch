package dev.peckandperch.client;

import dev.peckandperch.coop.CoopNotebookPayload;
import dev.peckandperch.coop.CoopRefreshPayload;
import dev.peckandperch.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.core.BlockPos;

/** Extras §4.4: the vanilla written-book screen, read only, asking the server for fresh numbers every 40 ticks. */
public class CoopNotebookScreen extends BookViewScreen {

    private static final int REFRESH_TICKS = 40;
    private final BlockPos board;
    private int ticks;

    private CoopNotebookScreen(CoopNotebookPayload payload) {
        super(new BookAccess(CoopNotebookPages.build(payload.title(), payload.snapshot())));
        this.board = payload.pos();
    }

    @Override
    public void tick() {
        super.tick();
        if (++ticks % REFRESH_TICKS == 0) {
            Services.PLATFORM.sendToServer(new CoopRefreshPayload(board));
        }
    }

    /** Runs on the client thread when a snapshot arrives. */
    public static void receive(CoopNotebookPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() instanceof CoopNotebookScreen open && open.board.equals(payload.pos())) {
            open.setBookAccess(new BookAccess(CoopNotebookPages.build(payload.title(), payload.snapshot())));
        } else if (payload.open()) {
            minecraft.gui.setScreen(new CoopNotebookScreen(payload));
        }
    }
}
