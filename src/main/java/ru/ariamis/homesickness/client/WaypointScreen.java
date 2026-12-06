package ru.ariamis.homesickness.client;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.core.world.Dimension;
import ru.ariamis.homesickness.PortalProtocol;

import java.util.List;

final class WaypointScreen extends Screen {
    record Row(int dimension, String name) {}

    private final int token;
    private final int page;
    private final int pages;
    private final List<Row> rows;

    WaypointScreen(int token, int page, int pages, List<Row> rows) {
        this.token = token;
        this.page = page;
        this.pages = pages;
        this.rows = rows;
    }

    @Override public void init() {
        int x = width / 2 - 120;
        int top = height / 2 - 80;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            Dimension dimension = Dimension.getDimensionList().get(row.dimension);
            String label = row.name + (dimension == null ? "" : " (" + dimension.getTranslatedName() + ")");
            while (fontRenderer.stringWidth(label) > 230) {
                label = label.substring(0, label.length() - 1);
            }
            add(new ButtonElement(i, x, top + 18 * i, 240, 18, label)).enabled = !row.name.isEmpty();
        }
        int bottom = top + 148;
        add(new ButtonElement(-1, x, bottom, 45, 20, "<")).enabled = page > 0;
        add(new ButtonElement(-2, x + 195, bottom, 45, 20, ">")).enabled = page + 1 < pages;
        add(new ButtonElement(-3, x + 50, bottom, 140, 20, NameScreen.text("close")));
    }

    @Override public void render(int x, int y, float partial) {
        renderBackground();
        String title = NameScreen.text("travel.title") + "  " + (page + 1) + "/" + pages;
        drawStringCenteredShadow(fontRenderer, title, width / 2, height / 2 - 96, 0xffffff);
        if (rows.isEmpty()) drawStringCenteredShadow(fontRenderer, NameScreen.text("travel.empty"),
            width / 2, height / 2 - 15, 0xffffff);
        super.render(x, y, partial);
    }

    @Override protected void buttonClicked(ButtonElement button) {
        if (button.id >= 0) {
            mc.displayScreen(null);
            HomesicknessClient.send(PortalProtocol.packet(PortalProtocol.TRAVEL, token,
                out -> out.writeInt(page * PortalProtocol.PAGE_SIZE + button.id)));
        } else if (button.id == -3) {
            mc.displayScreen(null);
        } else {
            HomesicknessClient.send(PortalProtocol.packet(PortalProtocol.PAGE, token,
                out -> out.writeInt(page + (button.id == -1 ? -1 : 1))));
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
