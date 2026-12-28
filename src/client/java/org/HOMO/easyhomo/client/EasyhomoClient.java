package org.HOMO.easyhomo.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.HOMO.easyhomo.client.config.ModConfig;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;

public class EasyhomoClient implements ClientModInitializer {

    private static final String CATEGORY = "key.categories.easyhomo";
    private static final int[] KEY_CODES = {
        GLFW.GLFW_KEY_0, GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_2,
        GLFW.GLFW_KEY_3, GLFW.GLFW_KEY_4, GLFW.GLFW_KEY_5,
        GLFW.GLFW_KEY_6, GLFW.GLFW_KEY_7, GLFW.GLFW_KEY_8,
        GLFW.GLFW_KEY_9
    };

    private final KeyMapping[] keyBindings = new KeyMapping[10];
    private final boolean[] prevKeyStates = new boolean[10];
    private Field chatInputField;
    private int tickCounter;

    @Override
    public void onInitializeClient() {
        for (int i = 0; i < 10; i++) {
            keyBindings[i] = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.easyhomo.bracket_" + i,
                InputConstants.Type.KEYSYM,
                KEY_CODES[i],
                CATEGORY
            ));
        }

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(Minecraft client) {
        tickCounter++;
        if (tickCounter % 40 == 0) {
            ModConfig.tryReload();
        }

        long window = client.getWindow().getWindow();
        boolean ctrlDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;

        if (ctrlDown && client.screen instanceof ChatScreen chatScreen) {
            ModConfig config = ModConfig.getInstance();
            for (int i = 0; i < 10; i++) {
                boolean pressed = GLFW.glfwGetKey(window, KEY_CODES[i]) == GLFW.GLFW_PRESS;
                if (pressed && !prevKeyStates[i]) {
                    String bracket = config.brackets[i];
                    if (bracket != null && !bracket.isEmpty()) {
                        EditBox chatField = getChatInputField(chatScreen);
                        if (chatField != null) {
                            String current = chatField.getValue();
                            int cursorPos = chatField.getCursorPosition();
                            String before = current.substring(0, cursorPos);
                            String after = current.substring(cursorPos);
                            chatField.setValue(before + bracket + after);
                            chatField.setCursorPosition(cursorPos + bracket.length());
                        }
                    }
                }
                prevKeyStates[i] = pressed;
            }
        } else {
            for (int i = 0; i < 10; i++) {
                prevKeyStates[i] = false;
            }
        }
    }

    private EditBox getChatInputField(ChatScreen chatScreen) {
        if (chatInputField == null) {
            try {
                chatInputField = ChatScreen.class.getDeclaredField("input");
                chatInputField.setAccessible(true);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        try {
            return (EditBox) chatInputField.get(chatScreen);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
