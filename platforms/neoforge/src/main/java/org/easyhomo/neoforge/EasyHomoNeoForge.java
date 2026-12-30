package org.easyhomo.neoforge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientChatEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.easyhomo.core.ToneComposer;
import org.easyhomo.core.TonePreset;
import org.easyhomo.core.ToneSession;
import org.easyhomo.core.ToneSettings;

import java.lang.reflect.Field;
import java.util.List;

//? if >=1.21.11 {
import com.mojang.blaze3d.platform.InputConstants;
//?}
//? if >=1.20.6 {
import net.neoforged.neoforge.client.event.ClientTickEvent;
//?} else {
/*import net.neoforged.neoforge.event.TickEvent;
*///?}
//? if <1.21.11 {
/*import org.lwjgl.glfw.GLFW;
*///?}

@Mod("easyhomo")
public final class EasyHomoNeoForge {
    //? if >=1.21.11 {
    private static final int KEY_F8 = InputConstants.KEY_F8;
    private static final int KEY_F9 = InputConstants.KEY_F9;
    private static final int KEY_F10 = InputConstants.KEY_F10;
    private static final int KEY_LCONTROL = InputConstants.KEY_LCONTROL;
    private static final int KEY_RCONTROL = InputConstants.KEY_RCONTROL;
    private static final int KEY_LALT = InputConstants.KEY_LALT;
    private static final int KEY_RALT = InputConstants.KEY_RALT;
    private static final int[] INSERT_KEYS = {
        InputConstants.KEY_1, InputConstants.KEY_2, InputConstants.KEY_3, InputConstants.KEY_4,
        InputConstants.KEY_5, InputConstants.KEY_6, InputConstants.KEY_7, InputConstants.KEY_8,
        InputConstants.KEY_9, InputConstants.KEY_0
    };
    //?} else {
    /*private static final int KEY_F8 = GLFW.GLFW_KEY_F8;
    private static final int KEY_F9 = GLFW.GLFW_KEY_F9;
    private static final int KEY_F10 = GLFW.GLFW_KEY_F10;
    private static final int KEY_LCONTROL = GLFW.GLFW_KEY_LEFT_CONTROL;
    private static final int KEY_RCONTROL = GLFW.GLFW_KEY_RIGHT_CONTROL;
    private static final int KEY_LALT = GLFW.GLFW_KEY_LEFT_ALT;
    private static final int KEY_RALT = GLFW.GLFW_KEY_RIGHT_ALT;
    private static final int[] INSERT_KEYS = {
        GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_2, GLFW.GLFW_KEY_3, GLFW.GLFW_KEY_4, GLFW.GLFW_KEY_5,
        GLFW.GLFW_KEY_6, GLFW.GLFW_KEY_7, GLFW.GLFW_KEY_8, GLFW.GLFW_KEY_9, GLFW.GLFW_KEY_0
    };
    *///?}

    private final ToneSession session;
    private final boolean[] previousInsertKeys = new boolean[INSERT_KEYS.length];
    private boolean previousMasterKey;
    private boolean previousAutoKey;
    private boolean previousCycleKey;
    private Field chatInputField;

    public EasyHomoNeoForge(IEventBus modEventBus) {
        session = new ToneSession(FMLPaths.CONFIGDIR.get().resolve("easyhomo.properties"));
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onChat);
        NeoForge.EVENT_BUS.addListener(this::onKeyInput);
    }

    private void onChat(ClientChatEvent event) {
        event.setMessage(session.compose(event.getMessage()).getMessage());
    }

    //? if >=1.20.6 {
    private void onClientTick(ClientTickEvent.Post event) {
        tick();
    }
    //?} else {
    /*private void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            tick();
        }
    }
    *///?}

    private void tick() {
        // Hotkeys are handled by onKeyInput so short taps are not lost between ticks.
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
        Screen screen = currentScreen(client);
        if (!(screen instanceof ChatScreen)) {
            return;
        }
        EditBox input = getChatInput((ChatScreen) screen);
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

    private void handleToggleKeys() {
        boolean master = isKeyDown(KEY_F8);
        if (master && !previousMasterKey && Minecraft.getInstance().player != null) {
            ToneSettings settings = session.toggleEnabled();
            showStatus("总开关：" + onOff(settings.isEnabled()));
        }
        previousMasterKey = master;

        boolean auto = isKeyDown(KEY_F9);
        if (auto && !previousAutoKey && Minecraft.getInstance().player != null) {
            ToneSettings settings = session.toggleAutoAppend();
            showStatus("自动补尾：" + onOff(settings.isAutoAppend()));
        }
        previousAutoKey = auto;

        boolean cycle = isKeyDown(KEY_F10);
        if (cycle && !previousCycleKey && Minecraft.getInstance().player != null) {
            ToneSettings settings = session.cycleActivePreset();
            TonePreset active = settings.findActivePreset().orElse(null);
            showStatus("当前语气：" + (active == null ? "无" : active.getText()));
        }
        previousCycleKey = cycle;
    }

    private void handleInsertKeys() {
        Minecraft client = Minecraft.getInstance();
        boolean control = isKeyDown(KEY_LCONTROL) || isKeyDown(KEY_RCONTROL);
        boolean alt = isKeyDown(KEY_LALT) || isKeyDown(KEY_RALT);
        ToneSettings settings = session.getSettings();
        Screen screen = currentScreen(client);
        if (!(screen instanceof ChatScreen) || !control || alt || !settings.isEnabled()) {
            for (int i = 0; i < previousInsertKeys.length; i++) {
                previousInsertKeys[i] = isKeyDown(INSERT_KEYS[i]);
            }
            return;
        }

        ChatScreen chatScreen = (ChatScreen) screen;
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

    private static Screen currentScreen(Minecraft client) {
        //? if >=26.3 {
        return client.gui.screen();
        //?} else {
        /*return client.screen;
        *///?}
    }

    private static boolean isKeyDown(int keyCode) {
        //? if >=26.3 {
        return InputConstants.isKeyDown(keyCode);
        //?} elif >=1.21.11 {
        /*return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), keyCode);
        *///?} else {
        /*return GLFW.glfwGetKey(Minecraft.getInstance().getWindow().getWindow(), keyCode) == GLFW.GLFW_PRESS;
        *///?}
    }

    private static String onOff(boolean value) {
        return value ? "开" : "关";
    }

    private void showStatus(String message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        String text = "[EasyHomo] " + message;
        //? if >=26.1 {
        client.player.sendOverlayMessage(Component.literal(text));
        //?} else {
        /*client.player.displayClientMessage(Component.literal(text), true);
        *///?}
    }
}
