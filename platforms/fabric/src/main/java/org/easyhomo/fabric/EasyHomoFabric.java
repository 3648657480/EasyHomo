package org.easyhomo.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.easyhomo.core.ToneComposer;
import org.easyhomo.core.TonePreset;
import org.easyhomo.core.ToneSession;
import org.easyhomo.core.ToneSettings;

import java.lang.reflect.Field;
import java.util.List;

//? if >=1.21.9 {
import com.mojang.blaze3d.platform.InputConstants;
//?} else {
/*import org.lwjgl.glfw.GLFW;
*///?}

//? if >=1.19.3 {
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
//?}

//? if >=1.16.5 {
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
//?}

public final class EasyHomoFabric implements ClientModInitializer {
    //? if >=1.21.9 {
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

    private static ToneSession session;
    private static EasyHomoFabric instance;
    private KeyMapping toggleMasterBinding;
    private KeyMapping toggleAutoBinding;
    private KeyMapping cyclePresetBinding;
    private final boolean[] previousInsertKeys = new boolean[INSERT_KEYS.length];
    private boolean previousMasterKey;
    private boolean previousAutoKey;
    private boolean previousCycleKey;
    private Field chatInputField;

    public static ToneSession getSession() {
        return session;
    }

    public static String composeOutgoing(String message) {
        return session == null ? message : session.compose(message).getMessage();
    }

    @Override
    public void onInitializeClient() {
        instance = this;
        session = new ToneSession(FabricLoader.getInstance().getConfigDir().resolve("easyhomo.properties"));
        toggleMasterBinding = KeyBindingHelper.registerKeyBinding(newKeyMapping("key.easyhomo.toggle", KEY_F8));
        toggleAutoBinding = KeyBindingHelper.registerKeyBinding(newKeyMapping("key.easyhomo.auto", KEY_F9));
        cyclePresetBinding = KeyBindingHelper.registerKeyBinding(newKeyMapping("key.easyhomo.cycle", KEY_F10));
        //? if >=1.16.5 {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            //? if >=1.21.9 {
            ScreenKeyboardEvents.beforeKeyPress(screen).register((ignored, event) -> handleScreenKey(client));
            //?} else {
            /*ScreenKeyboardEvents.beforeKeyPress(screen).register(
                (ignored, keyCode, scanCode, modifiers) -> handleScreenKey(client)
            );
            *///?}
        });
        //?}
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        //? if >=1.19.3 {
        ClientSendMessageEvents.MODIFY_CHAT.register(EasyHomoFabric::composeOutgoing);
        //?}
    }

    private void onClientTick(Minecraft client) {
        Screen screen = currentScreen(client);
        boolean noScreen = screen == null && client.player != null;
        while (toggleMasterBinding.consumeClick()) {
            if (!noScreen) {
                continue;
            }
            ToneSettings settings = session.toggleEnabled();
            showStatus(client, "总开关：" + onOff(settings.isEnabled()));
        }
        while (toggleAutoBinding.consumeClick()) {
            if (!noScreen) {
                continue;
            }
            ToneSettings settings = session.toggleAutoAppend();
            showStatus(client, "自动补尾：" + onOff(settings.isAutoAppend()));
        }
        while (cyclePresetBinding.consumeClick()) {
            if (!noScreen) {
                continue;
            }
            ToneSettings settings = session.cycleActivePreset();
            TonePreset active = settings.findActivePreset().orElse(null);
            showStatus(client, "当前语气：" + (active == null ? "无" : active.getText()));
        }
        previousMasterKey = isKeyDown(KEY_F8);
        previousAutoKey = isKeyDown(KEY_F9);
        previousCycleKey = isKeyDown(KEY_F10);
        for (int i = 0; i < previousInsertKeys.length; i++) {
            previousInsertKeys[i] = isKeyDown(INSERT_KEYS[i]);
        }
    }

    private void handleScreenKey(Minecraft client) {
        // Screen-key events are also delivered while the screen is changing. Only
        // the active chat screen may mutate its input field.
        handleToggleKeys(client);
        if (currentScreen(client) instanceof ChatScreen) {
            handleInsertKeyFromState();
        }
    }

    public static void handleLegacyChatKey() {
        if (instance == null) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        instance.handleToggleKeys(client);
        if (currentScreen(client) instanceof ChatScreen) {
            instance.handleInsertKeyFromState();
        }
    }

    private static KeyMapping newKeyMapping(String id, int defaultKey) {
        //? if >=1.21.9 {
        return new KeyMapping(id, defaultKey, KeyMapping.Category.MISC);
        //?} else {
        /*return new KeyMapping(id, defaultKey, "category.easyhomo");
        *///?}
    }

    private void handleInsertKeyFromState() {
        int presetIndex = -1;
        for (int i = 0; i < INSERT_KEYS.length; i++) {
            if (isKeyDown(INSERT_KEYS[i])) {
                presetIndex = i;
                break;
            }
        }
        if (presetIndex < 0 || previousInsertKeys[presetIndex]) {
            return;
        }
        previousInsertKeys[presetIndex] = true;
        if (!(isKeyDown(KEY_LCONTROL) || isKeyDown(KEY_RCONTROL))
            || isKeyDown(KEY_LALT) || isKeyDown(KEY_RALT)) {
            return;
        }
        ToneSettings settings = session.getSettings();
        if (!settings.isEnabled() || presetIndex >= settings.getPresets().size()) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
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

    private void handleToggleKeys(Minecraft client) {
        boolean master = isKeyDown(KEY_F8);
        if (master && !previousMasterKey && Minecraft.getInstance().player != null) {
            ToneSettings settings = session.toggleEnabled();
            showStatus(client, "总开关：" + onOff(settings.isEnabled()));
        }
        previousMasterKey = master;

        boolean auto = isKeyDown(KEY_F9);
        if (auto && !previousAutoKey && Minecraft.getInstance().player != null) {
            ToneSettings settings = session.toggleAutoAppend();
            showStatus(client, "自动补尾：" + onOff(settings.isAutoAppend()));
        }
        previousAutoKey = auto;

        boolean cycle = isKeyDown(KEY_F10);
        if (cycle && !previousCycleKey && Minecraft.getInstance().player != null) {
            ToneSettings settings = session.cycleActivePreset();
            TonePreset active = settings.findActivePreset().orElse(null);
            showStatus(client, "当前语气：" + (active == null ? "无" : active.getText()));
        }
        previousCycleKey = cycle;
    }

    private void handleInsertKeys(Minecraft client) {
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

    private static Screen currentScreen(Minecraft client) {
        //? if >=26.2 {
        return client.gui.screen();
        //?} else {
        /*return client.screen;
        *///?}
    }

    private static boolean isKeyDown(int keyCode) {
        //? if >=26.3 {
        return InputConstants.isKeyDown(keyCode);
        //?} elif >=1.21.9 {
        /*return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), keyCode);
        *///?} else {
        /*return GLFW.glfwGetKey(Minecraft.getInstance().getWindow().getWindow(), keyCode) == GLFW.GLFW_PRESS;
        *///?}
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

    private static String onOff(boolean value) {
        return value ? "开" : "关";
    }

    private static void showStatus(Minecraft client, String message) {
        if (client.player == null) {
            return;
        }
        String text = "[EasyHomo] " + message;
        //? if >=26.1 {
        client.player.sendOverlayMessage(feedbackComponent(text));
        //?} else {
        /*client.player.displayClientMessage(feedbackComponent(text), true);
        *///?}
    }

    private static Component feedbackComponent(String text) {
        //? if >=1.19 {
        return Component.literal(text);
        //?} else {
        /*return new net.minecraft.network.chat.TextComponent(text);
        *///?}
    }
}
