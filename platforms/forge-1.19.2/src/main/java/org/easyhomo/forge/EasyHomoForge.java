package org.easyhomo.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.easyhomo.core.ToneComposer;
import org.easyhomo.core.TonePreset;
import org.easyhomo.core.ToneSession;
import org.easyhomo.core.ToneSettings;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.util.List;

@Mod(EasyHomoForge.MOD_ID)
public final class EasyHomoForge {
    public static final String MOD_ID = "easyhomo";

    private static final int[] INSERT_KEYS = {
        GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_2, GLFW.GLFW_KEY_3, GLFW.GLFW_KEY_4, GLFW.GLFW_KEY_5,
        GLFW.GLFW_KEY_6, GLFW.GLFW_KEY_7, GLFW.GLFW_KEY_8, GLFW.GLFW_KEY_9, GLFW.GLFW_KEY_0
    };

    private static ToneSession activeSession;
    private final ToneSession session;
    private final boolean[] previousInsertKeys = new boolean[INSERT_KEYS.length];
    private boolean previousMasterKey;
    private boolean previousAutoKey;
    private boolean previousCycleKey;
    private Field chatInputField;

    public EasyHomoForge() {
        session = new ToneSession(FMLPaths.CONFIGDIR.get().resolve("easyhomo.properties"));
        activeSession = session;
        MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(this::onKeyInput);
    }

    public static String composeOutgoing(String message) {
        ToneSession current = activeSession;
        return current == null ? message : current.compose(message).getMessage();
    }

    private void onKeyInput(InputEvent.Key event) {
        if (event.getAction() != 1) {
            return;
        }
        int keyCode = event.getKey();
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        if (keyCode == 296) {
            ToneSettings settings = session.toggleEnabled();
            showStatus("总开关：" + onOff(settings.isEnabled()));
            return;
        }
        if (keyCode == 297) {
            ToneSettings settings = session.toggleAutoAppend();
            showStatus("自动补尾：" + onOff(settings.isAutoAppend()));
            return;
        }
        if (keyCode == 298) {
            ToneSettings settings = session.cycleActivePreset();
            TonePreset active = settings.findActivePreset().orElse(null);
            showStatus("当前语气：" + (active == null ? "无" : active.getText()));
            return;
        }
        int presetIndex = -1;
        for (int i = 0; i < INSERT_KEYS.length; i++) {
            if (INSERT_KEYS[i] == keyCode) {
                presetIndex = i;
                break;
            }
        }
        if (presetIndex < 0) {
            return;
        }
        if (!(isKeyDown(341) || isKeyDown(345)) || isKeyDown(342) || isKeyDown(346)) {
            return;
        }
        ToneSettings settings = session.getSettings();
        if (!settings.isEnabled() || presetIndex >= settings.getPresets().size()) {
            return;
        }
        if (!(client.screen instanceof ChatScreen)) {
            return;
        }
        EditBox input = getChatInput((ChatScreen) client.screen);
        if (input == null) {
            return;
        }
        TonePreset preset = settings.getPresets().get(presetIndex);
        ToneComposer.InsertResult result = ToneComposer.insertAtCursor(
            input.getValue(), input.getCursorPosition(), preset.getText(),
            ToneComposer.DEFAULT_MAX_MESSAGE_LENGTH
        );
        if (result.isChanged()) {
            input.setValue(result.getText());
            input.setCursorPosition(result.getCursor());
            input.setHighlightPos(result.getCursor());
        }
    }
    private void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        // Hotkeys are handled by onKeyInput so short taps are not lost between ticks.
    }

    private void handleToggleKeys() {
        boolean master = isKeyDown(GLFW.GLFW_KEY_F8);
        if (master && !previousMasterKey && Minecraft.getInstance().player != null) {
            ToneSettings settings = session.toggleEnabled();
            showStatus("总开关：" + onOff(settings.isEnabled()));
        }
        previousMasterKey = master;

        boolean auto = isKeyDown(GLFW.GLFW_KEY_F9);
        if (auto && !previousAutoKey && Minecraft.getInstance().player != null) {
            ToneSettings settings = session.toggleAutoAppend();
            showStatus("自动补尾：" + onOff(settings.isAutoAppend()));
        }
        previousAutoKey = auto;

        boolean cycle = isKeyDown(GLFW.GLFW_KEY_F10);
        if (cycle && !previousCycleKey && Minecraft.getInstance().player != null) {
            ToneSettings settings = session.cycleActivePreset();
            TonePreset active = settings.findActivePreset().orElse(null);
            showStatus("当前语气：" + (active == null ? "无" : active.getText()));
        }
        previousCycleKey = cycle;
    }

    private void handleInsertKeys() {
        Minecraft client = Minecraft.getInstance();
        boolean control = isKeyDown(GLFW.GLFW_KEY_LEFT_CONTROL) || isKeyDown(GLFW.GLFW_KEY_RIGHT_CONTROL);
        boolean alt = isKeyDown(GLFW.GLFW_KEY_LEFT_ALT) || isKeyDown(GLFW.GLFW_KEY_RIGHT_ALT);
        ToneSettings settings = session.getSettings();
        if (!(client.screen instanceof ChatScreen) || !control || alt || !settings.isEnabled()) {
            for (int i = 0; i < previousInsertKeys.length; i++) {
                previousInsertKeys[i] = isKeyDown(INSERT_KEYS[i]);
            }
            return;
        }

        ChatScreen chatScreen = (ChatScreen) client.screen;
        EditBox input = getChatInput(chatScreen);
        if (input == null) {
            for (int i = 0; i < previousInsertKeys.length; i++) {
                previousInsertKeys[i] = isKeyDown(INSERT_KEYS[i]);
            }
            return;
        }
        List<TonePreset> presets = settings.getPresets();
        for (int i = 0; i < INSERT_KEYS.length; i++) {
            boolean pressed = isKeyDown(INSERT_KEYS[i]);
            if (pressed && !previousInsertKeys[i] && i < presets.size()) {
                ToneComposer.InsertResult result = ToneComposer.insertAtCursor(
                    input.getValue(), input.getCursorPosition(), presets.get(i).getText(),
                    ToneComposer.DEFAULT_MAX_MESSAGE_LENGTH
                );
                if (result.isChanged()) {
                    input.setValue(result.getText());
                    input.setCursorPosition(result.getCursor());
                    input.setHighlightPos(result.getCursor());
                }
            }
            previousInsertKeys[i] = pressed;
        }
    }

    private EditBox getChatInput(ChatScreen chatScreen) {
        try {
            if (chatInputField == null) {
                for (Field field : ChatScreen.class.getDeclaredFields()) {
                    if (EditBox.class.isAssignableFrom(field.getType())) {
                        if (chatInputField != null) {
                            return null;
                        }
                        chatInputField = field;
                    }
                }
                if (chatInputField == null) {
                    return null;
                }
                chatInputField.setAccessible(true);
            }
            return (EditBox) chatInputField.get(chatScreen);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            chatInputField = null;
            return null;
        }
    }

    private static boolean isKeyDown(int keyCode) {
        return GLFW.glfwGetKey(Minecraft.getInstance().getWindow().getWindow(), keyCode) == GLFW.GLFW_PRESS;
    }

    private static String onOff(boolean value) {
        return value ? "开" : "关";
    }

    private static void showStatus(String message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        client.player.displayClientMessage(Component.literal("[EasyHomo] " + message), true);
    }
}
