package embinmc.mod.poosmp.client.screen;

import embinmc.mod.poosmp.item.BoomboxItem;
import embinmc.mod.poosmp.networking.c2s.ConfigureBoomboxPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Right-click a placed boombox: paste a catbox mp3 link, Play / Stop. */
public class BoomboxScreen extends Screen {
    private static final int WIDTH = 260;
    private final BlockPos pos;
    private final String startUrl;
    private final boolean startPlaying;
    private EditBox link;
    private Component hint = Component.empty();

    public BoomboxScreen(BlockPos pos, String url, boolean playing) {
        super(Component.literal("Boombox"));
        this.pos = pos;
        this.startUrl = url;
        this.startPlaying = playing;
    }

    @Override
    protected void init() {
        int x = (this.width - WIDTH) / 2, y = this.height / 2 - 30;
        this.link = new EditBox(this.font, x, y, WIDTH, 20, Component.literal("catbox link"));
        this.link.setMaxLength(64);
        this.link.setHint(Component.literal("https://files.catbox.moe/abc123.mp3"));
        this.link.setValue(this.startUrl);
        this.addRenderableWidget(this.link);
        this.setInitialFocus(this.link);
        int bw = (WIDTH - 8) / 3;
        this.addRenderableWidget(Button.builder(Component.literal("▶ Play"), b -> this.send(true)).bounds(x, y + 28, bw, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("■ Stop"), b -> this.send(false)).bounds(x + bw + 4, y + 28, bw, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.send(this.startPlaying)).bounds(x + 2 * (bw + 4), y + 28, bw, 20).build());
    }

    private void send(boolean play) {
        String url = this.link.getValue().trim();
        if (!url.isEmpty() && !BoomboxItem.isAllowedUrl(url)) {
            this.hint = Component.literal("Only files.catbox.moe .mp3 links work");
            return;
        }
        ClientPlayNetworking.send(new ConfigureBoomboxPacket(this.pos, url, play));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 48, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, this.hint, this.width / 2, this.height / 2 + 26, 0xFFFF5555);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
