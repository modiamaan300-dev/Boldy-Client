package boldy;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_DisplayMode;
import org.lwjgl.system.MemoryStack;

public class BoldyScreen extends Screen {
    private static final int MIN = 30, MAX = 170;
    private String message = "";

    public BoldyScreen() { super(Component.literal("Boldy Client")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 40;
        addRenderableWidget(new AbstractSliderButton(x, y, 200, 20, Component.literal("FOV: " + BoldyClient.fov),
                (BoldyClient.fov - MIN) / (double) (MAX - MIN)) {
            @Override protected void updateMessage() { setMessage(Component.literal("FOV: " + BoldyClient.fov)); }
            @Override protected void applyValue() { BoldyClient.fov = MIN + (int) Math.round(value * (MAX - MIN)); }
        });
        addRenderableWidget(Button.builder(Component.literal("Texture Packs"), b ->
            minecraft.gui.setScreen(new PackSelectionScreen(minecraft.getResourcePackRepository(), repository -> {
                minecraft.options.updateResourcePacks(repository);
                minecraft.gui.setScreen(this);
            }, minecraft.getResourcePackDirectory(), Component.literal("Texture Packs"))))
            .bounds(x, y + 25, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("4K Fullscreen"), b -> go4K())
            .bounds(x, y + 50, 200, 20).build());
    }

    private void go4K() {
        long window = minecraft.getWindow().handle();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            SDL_DisplayMode mode = SDL_DisplayMode.malloc(stack);
            if (SDLVideo.SDL_GetClosestFullscreenDisplayMode(SDLVideo.SDL_GetDisplayForWindow(window),
                    3840, 2160, 0f, false, mode) && mode.w() == 3840 && mode.h() == 2160) {
                SDLVideo.SDL_SetWindowFullscreenMode(window, mode);
                SDLVideo.SDL_SetWindowFullscreen(window, true);
                message = "4K on";
            } else {
                message = "Your monitor does not support 4K";
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        BoldyHud.box(graphics, width / 2 - 115, height / 2 - 75, 230, 130, BoldyHud.GREEN);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, height / 2 - 65, BoldyHud.GREEN);
        graphics.centeredText(font, Component.literal(message), width / 2, height / 2 + 40, BoldyHud.GREEN);
    }

    @Override public boolean isPauseScreen() { return false; }
}
