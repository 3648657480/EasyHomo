package org.easyhomo.forgelegacy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.easyhomo.core.ToneComposer;
import org.easyhomo.core.TonePreset;
import org.easyhomo.core.ToneSession;
import org.easyhomo.core.ToneSettings;
import org.lwjgl.input.Keyboard;

import java.lang.reflect.Field;
import java.util.List;

@Mod(
    modid = "easyhomo",
    name = "EasyHomo",
    version = "0.1.0",
    clientSideOnly = true,
    acceptableRemoteVersions = "*"
)
public final class EasyHomoForgeLegacy {
    private static final int[] INSERT_KEYS = {
        Keyboard.KEY_1, Keyboard.KEY_2, Keyboard.KEY_3, Keyboard.KEY_4, Keyboard.KEY_5,
        Keyboard.KEY_6, Keyboard.KEY_7, Keyboard.KEY_8, Keyboard.KEY_9, Keyboard.KEY_0
    };

    private ToneSession session;
    private final boolean[] previousInsertKeys = new boolean[INSERT_KEYS.length];
    private boolean previousMasterKey;
    private boolean previousAutoKey;
    private boolean previousCycleKey;
    private Field chatInputField;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        session = new ToneSession(event.getModConfigurationDirectory().toPath().resolve("easyhomo.properties"));
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onChat(ClientChatEvent event) {
        event.setMessage(session.compose(event.getMessage()).getMessage());
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        // Hotkeys are handled by onKeyInput so short taps are not lost between ticks.
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (!Keyboard.getEventKeyState() || Keyboard.isRepeatEvent()) {
            return;
        }
        int keyCode = Keyboard.getEventKey();
        Minecraft client = Minecraft.getMinecraft();
        if (client.player == null) {
            return;
        }
        if (keyCode == Keyboard.KEY_F8) {
            ToneSettings settings = session.toggleEnabled();
            showStatus("总开关：" + onOff(settings.isEnabled()));
            return;
        }
        if (keyCode == Keyboard.KEY_F9) {
            ToneSettings settings = session.toggleAutoAppend();
            showStatus("自动补尾：" + onOff(settings.isAutoAppend()));
            return;
        }
        if (keyCode == Keyboard.KEY_F10) {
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
        if (!(Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL))
            || Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU)) {
            return;
        }
        ToneSettings settings = session.getSettings();
        if (!settings.isEnabled() || presetIndex >= settings.getPresets().size()) {
            return;
        }
        if (!(client.currentScreen instanceof GuiChat)) {
            return;
        }
        GuiTextField input = getChatInput((GuiChat) client.currentScreen);
        if (input == null) {
            return;
        }
        TonePreset preset = settings.getPresets().get(presetIndex);
        ToneComposer.InsertResult result = ToneComposer.insertAtCursor(
            input.getText(), input.getCursorPosition(), preset.getText(),
            ToneComposer.DEFAULT_MAX_MESSAGE_LENGTH
        );
        if (result.isChanged()) {
            input.setText(result.getText());
            input.setCursorPosition(result.getCursor());
        }
    }

    private void handleToggleKeys() {
        boolean master = Keyboard.isKeyDown(Keyboard.KEY_F8);
        if (master && !previousMasterKey && Minecraft.getMinecraft().player != null) {
            ToneSettings settings = session.toggleEnabled();
            showStatus("总开关：" + onOff(settings.isEnabled()));
        }
        previousMasterKey = master;

        boolean auto = Keyboard.isKeyDown(Keyboard.KEY_F9);
        if (auto && !previousAutoKey && Minecraft.getMinecraft().player != null) {
            ToneSettings settings = session.toggleAutoAppend();
            showStatus("自动补尾：" + onOff(settings.isAutoAppend()));
        }
        previousAutoKey = auto;

        boolean cycle = Keyboard.isKeyDown(Keyboard.KEY_F10);
        if (cycle && !previousCycleKey && Minecraft.getMinecraft().player != null) {
            ToneSettings settings = session.cycleActivePreset();
            TonePreset active = settings.findActivePreset().orElse(null);
            showStatus("当前语气：" + (active == null ? "无" : active.getText()));
        }
        previousCycleKey = cycle;
    }

    private void handleInsertKeys() {
        Minecraft client = Minecraft.getMinecraft();
        boolean control = Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
        boolean alt = Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU);
        ToneSettings settings = session.getSettings();
        if (!(client.currentScreen instanceof GuiChat) || !control || alt || !settings.isEnabled()) {
            for (int i = 0; i < previousInsertKeys.length; i++) {
                previousInsertKeys[i] = Keyboard.isKeyDown(INSERT_KEYS[i]);
            }
            return;
        }

        GuiChat chatScreen = (GuiChat) client.currentScreen;
        GuiTextField input = getChatInput(chatScreen);
        if (input == null) {
            for (int i = 0; i < previousInsertKeys.length; i++) {
                previousInsertKeys[i] = Keyboard.isKeyDown(INSERT_KEYS[i]);
            }
            return;
        }
        List<TonePreset> presets = settings.getPresets();
        for (int i = 0; i < INSERT_KEYS.length; i++) {
            boolean pressed = Keyboard.isKeyDown(INSERT_KEYS[i]);
            if (pressed && !previousInsertKeys[i] && i < presets.size()) {
                ToneComposer.InsertResult result = ToneComposer.insertAtCursor(
                    input.getText(), input.getCursorPosition(), presets.get(i).getText(),
                    ToneComposer.DEFAULT_MAX_MESSAGE_LENGTH
                );
                if (result.isChanged()) {
                    input.setText(result.getText());
                    input.setCursorPosition(result.getCursor());
                }
            }
            previousInsertKeys[i] = pressed;
        }
    }

    private GuiTextField getChatInput(GuiChat chatScreen) {
        try {
            if (chatInputField == null) {
                for (Field field : GuiChat.class.getDeclaredFields()) {
                    if (field.getType() == GuiTextField.class) {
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
            return (GuiTextField) chatInputField.get(chatScreen);
        } catch (IllegalAccessException | RuntimeException failure) {
            chatInputField = null;
            return null;
        }
    }

    private static String onOff(boolean value) {
        return value ? "开" : "关";
    }

    private static void showStatus(String message) {
        Minecraft client = Minecraft.getMinecraft();
        if (client.player == null) {
            return;
        }
        client.player.sendStatusMessage(new TextComponentString("[EasyHomo] " + message), true);
    }
}
