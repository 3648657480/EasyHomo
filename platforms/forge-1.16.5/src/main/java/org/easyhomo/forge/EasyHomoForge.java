package org.easyhomo.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.InputMappings;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import org.apache.commons.lang3.tuple.Pair;
import org.easyhomo.core.ToneComposer;
import org.easyhomo.core.TonePreset;
import org.easyhomo.core.ToneSession;
import org.easyhomo.core.ToneSettings;

import java.lang.reflect.Field;
import java.util.List;

@Mod(EasyHomoForge.MOD_ID)
public final class EasyHomoForge {
    public static final String MOD_ID = "easyhomo";

    // GLFW key codes used by Minecraft 1.16.5, avoiding a compile dependency on the GLFW jar.
    private static final int KEY_F8 = 296;
    private static final int KEY_F9 = 297;
    private static final int KEY_F10 = 298;
    private static final int KEY_LEFT_CONTROL = 341;
    private static final int KEY_RIGHT_CONTROL = 345;
    private static final int KEY_LEFT_ALT = 342;
    private static final int KEY_RIGHT_ALT = 346;
    private static final int KEY_0 = 48;
    private static final int KEY_1 = 49;
    private static final int KEY_2 = 50;
    private static final int KEY_3 = 51;
    private static final int KEY_4 = 52;
    private static final int KEY_5 = 53;
    private static final int KEY_6 = 54;
    private static final int KEY_7 = 55;
    private static final int KEY_8 = 56;
    private static final int KEY_9 = 57;
    private static final int[] INSERT_KEYS = {
        KEY_1, KEY_2, KEY_3, KEY_4, KEY_5,
        KEY_6, KEY_7, KEY_8, KEY_9, KEY_0
    };

    private final ToneSession session;
    private final boolean[] previousInsertKeys = new boolean[INSERT_KEYS.length];
    private boolean previousMasterKey;
    private boolean previousAutoKey;
    private boolean previousCycleKey;
    private Field chatInputField;

    public EasyHomoForge() {
        ModLoadingContext.get().registerExtensionPoint(
            ExtensionPoint.DISPLAYTEST,
            () -> Pair.of(
                () -> FMLNetworkConstants.IGNORESERVERONLY,
                (remoteVersion, isServer) -> true
            )
        );
        session = new ToneSession(FMLPaths.CONFIGDIR.get().resolve("easyhomo.properties"));
        MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(this::onKeyInput);
        MinecraftForge.EVENT_BUS.addListener(this::onChat);
    }

    private void onChat(ClientChatEvent event) {
        event.setMessage(session.compose(event.getMessage()).getMessage());
    }

    private void onKeyInput(InputEvent.KeyInputEvent event) {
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
        TextFieldWidget input = getChatInput((ChatScreen) client.screen);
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
        boolean control = isKeyDown(KEY_LEFT_CONTROL) || isKeyDown(KEY_RIGHT_CONTROL);
        boolean alt = isKeyDown(KEY_LEFT_ALT) || isKeyDown(KEY_RIGHT_ALT);
        ToneSettings settings = session.getSettings();
        if (!(client.screen instanceof ChatScreen) || !control || alt || !settings.isEnabled()) {
            for (int i = 0; i < previousInsertKeys.length; i++) {
                previousInsertKeys[i] = isKeyDown(INSERT_KEYS[i]);
            }
            return;
        }

        ChatScreen chatScreen = (ChatScreen) client.screen;
        TextFieldWidget input = getChatInput(chatScreen);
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

    private TextFieldWidget getChatInput(ChatScreen chatScreen) {
        try {
            if (chatInputField == null) {
                for (Field field : ChatScreen.class.getDeclaredFields()) {
                    if (TextFieldWidget.class.isAssignableFrom(field.getType())) {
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
            return (TextFieldWidget) chatInputField.get(chatScreen);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            chatInputField = null;
            return null;
        }
    }

    private static boolean isKeyDown(int keyCode) {
        return InputMappings.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), keyCode);
    }

    private static String onOff(boolean value) {
        return value ? "开" : "关";
    }

    private static void showStatus(String message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        client.player.displayClientMessage(new StringTextComponent("[EasyHomo] " + message), true);
    }
}
