package ru.ariamis.homesickness.client;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.TextFieldElement;
import net.minecraft.core.lang.I18n;
import org.lwjgl.glfw.GLFW;
import ru.ariamis.homesickness.PortalProtocol;

final class NameScreen extends Screen {
    private final int token;
    private final String originalName;
    private TextFieldElement name;
    private ButtonElement save;

    NameScreen(int token, String originalName) {
        this.token = token;
        this.originalName = originalName;
    }

    static String text(String key) { return I18n.getInstance().translateKey("homesickness." + key); }

    @Override public void init() {
        int x = width / 2 - 100, y = height / 2;
        String current = name == null ? originalName : name.getText();
        name = new TextFieldElement(this, fontRenderer, x, y - 12, 200, 20, current, text("name.placeholder"));
        name.setMaxStringLength(PortalProtocol.MAX_NAME);
        name.setFocused(true);
        save = add(new ButtonElement(0, x, y + 18, 98, 20, text(originalName.isEmpty() ? "name.save" : "name.rename")));
        add(new ButtonElement(1, x + 102, y + 18, 98, 20, text("close")));
    }

    @Override public void tick() {
        name.updateCursorCounter();
        save.enabled = canSaveName();
    }

    @Override public void render(int x, int y, float partial) {
        renderBackground();
        drawStringCenteredShadow(fontRenderer, text(originalName.isEmpty() ? "name.title" : "name.rename_title"), width / 2, height / 2 - 34, 0xffffff);
        name.drawTextBox();
        super.render(x, y, partial);
    }

    @Override public void mouseClicked(int x, int y, int button) {
        name.mouseClicked(x, y, button);
        super.mouseClicked(x, y, button);
    }

    @Override public void keyPressed(char character, int key, int scancode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) submit();
        else if (key == GLFW.GLFW_KEY_ESCAPE) super.keyPressed(character, key, scancode, modifiers);
        else name.textboxKeyTyped(character, key);
    }

    @Override protected void buttonClicked(ButtonElement button) {
        if (button.id == 0) submit();
        else mc.displayScreen(null);
    }

    private boolean canSaveName() {
        String value = name.getText().strip();
        return !value.isEmpty() && !value.equals(originalName);
    }

    private void submit() {
        if (!canSaveName()) return;
        String value = name.getText().strip();
        mc.displayScreen(null);
        HomesicknessClient.send(PortalProtocol.packet(PortalProtocol.NAME, token, out -> out.writeUTF(value)));
    }

    @Override public boolean isPauseScreen() { return false; }
}
