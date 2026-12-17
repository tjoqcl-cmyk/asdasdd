package com.nethitreg.mod;
import net.minecraft.client.gui.*;
import org.lwjgl.input.Keyboard;
import java.io.IOException;

public class GuiUnifiedMenu extends GuiScreen {
    private final GuiScreen parent;
    private boolean addingRelay = false;
    private GuiTextField fName, fHost, fPort, fUser, fPass;

    public GuiUnifiedMenu(GuiScreen parent) { this.parent = parent; }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = width / 2;
        if (!addingRelay) {
            int leftX = cx - 165;
            buttonList.add(new GuiButton(10, leftX, 46, 155, 20, "Hit Delay Fix: " + status(NetHitRegMod.hitDelayFixEnabled)));
            buttonList.add(new GuiButton(11, leftX, 70, 155, 20, "Crit Particles: " + status(NetHitRegMod.showHitParticles)));
            buttonList.add(new GuiButton(12, leftX, 94, 155, 20, "Debug HUD: " + status(NetHitRegMod.debugHudEnabled)));
            buttonList.add(new GuiButton(13, leftX, 118, 155, 20, "QoS Priority: " + status(RouteManager.qosEnabled)));

            int rightX = cx + 5;
            for (int i = 0; i < RouteManager.NODES.size(); i++) {
                RelayNode n = RouteManager.NODES.get(i);
                int w = n.isDirect() ? 160 : 138;
                buttonList.add(new GuiButton(100 + i, rightX, 46 + i * 22, w, 20, nodeLabel(n)));
                if (!n.isDirect()) buttonList.add(new GuiButton(300 + i, rightX + 140, 46 + i * 22, 20, 20, "§cX"));
            }
            int relayCtrlY = 48 + RouteManager.NODES.size() * 22;
            buttonList.add(new GuiButton(20, rightX, relayCtrlY, 78, 20, "Ping All"));
            buttonList.add(new GuiButton(21, rightX + 82, relayCtrlY, 78, 20, "§a+ Relay"));
            buttonList.add(new GuiButton(0, cx - 50, Math.max(150, relayCtrlY + 28), 100, 20, "Done"));
            RouteManager.pingAll();
        } else {
            Keyboard.enableRepeatEvents(true);
            fName = new GuiTextField(0, fontRendererObj, cx - 90, 45, 180, 18); fName.setText("SG Relay");
            fHost = new GuiTextField(1, fontRendererObj, cx - 90, 75, 125, 18); fHost.setFocused(true);
            fPort = new GuiTextField(2, fontRendererObj, cx + 40, 75, 50, 18); fPort.setText("1080");
            fUser = new GuiTextField(3, fontRendererObj, cx - 90, 105, 88, 18);
            fPass = new GuiTextField(4, fontRendererObj, cx + 2, 105, 88, 18);
            buttonList.add(new GuiButton(30, cx - 90, 135, 88, 20, "§aSave"));
            buttonList.add(new GuiButton(31, cx + 2, 135, 88, 20, "Back"));
        }
    }

    private String status(boolean on) { return on ? "§aON" : "§cOFF"; }
    private String nodeLabel(RelayNode n) {
        String pre = (RouteManager.active == n) ? "§a[ON] §f" : "";
        if (n.isDirect()) return pre + "Direct";
        String p = n.ping == -1 ? "§7..." : (n.ping == -2 ? "§cOff" : "§b" + n.ping + "ms");
        return pre + n.name + " " + p;
    }

    @Override
    public void updateScreen() {
        if (!addingRelay) {
            for (GuiButton b : buttonList) {
                if (b.id >= 100 && b.id < 100 + RouteManager.NODES.size()) b.displayString = nodeLabel(RouteManager.NODES.get(b.id - 100));
            }
        }
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        if (b.id == 10) { NetHitRegMod.hitDelayFixEnabled = !NetHitRegMod.hitDelayFixEnabled; b.displayString = "Hit Delay Fix: " + status(NetHitRegMod.hitDelayFixEnabled); }
        else if (b.id == 11) { NetHitRegMod.showHitParticles = !NetHitRegMod.showHitParticles; b.displayString = "Crit Particles: " + status(NetHitRegMod.showHitParticles); }
        else if (b.id == 12) { NetHitRegMod.debugHudEnabled = !NetHitRegMod.debugHudEnabled; b.displayString = "Debug HUD: " + status(NetHitRegMod.debugHudEnabled); }
        else if (b.id == 13) { RouteManager.qosEnabled = !RouteManager.qosEnabled; b.displayString = "QoS Priority: " + status(RouteManager.qosEnabled); }
        else if (b.id >= 100 && b.id < 100 + RouteManager.NODES.size()) { RouteManager.active = RouteManager.NODES.get(b.id - 100); }
        else if (b.id >= 300) {
            int idx = b.id - 300;
            if (RouteManager.active == RouteManager.NODES.get(idx)) RouteManager.active = RouteManager.NODES.get(0);
            RouteManager.NODES.remove(idx); RouteManager.save(); initGui();
        } else if (b.id == 20) { RouteManager.pingAll(); }
        else if (b.id == 21) { addingRelay = true; initGui(); }
        else if (b.id == 30) {
            String h = fHost.getText().trim();
            if (!h.isEmpty()) {
                int p = 1080; try { p = Integer.parseInt(fPort.getText().trim()); } catch (Exception ignored) {}
                RelayNode n = new RelayNode(fName.getText().trim().isEmpty() ? h : fName.getText().trim(), h, p, fUser.getText().trim(), fPass.getText().trim());
                RouteManager.NODES.add(n); RouteManager.active = n; RouteManager.save();
            }
            addingRelay = false; initGui();
        } else if (b.id == 31) { addingRelay = false; initGui(); }
        else if (b.id == 0) { mc.displayGuiScreen(parent); }
    }

    @Override
    protected void keyTyped(char c, int k) throws IOException {
        if (addingRelay) {
            fName.textboxKeyTyped(c, k); fHost.textboxKeyTyped(c, k); fPort.textboxKeyTyped(c, k); fUser.textboxKeyTyped(c, k); fPass.textboxKeyTyped(c, k);
            if (k == Keyboard.KEY_ESCAPE) { addingRelay = false; initGui(); }
        } else if (k == Keyboard.KEY_ESCAPE || k == NetHitRegMod.OPEN_MENU_KEY.getKeyCode()) {
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    protected void mouseClicked(int x, int y, int b) throws IOException {
        super.mouseClicked(x, y, b);
        if (addingRelay) { fName.mouseClicked(x, y, b); fHost.mouseClicked(x, y, b); fPort.mouseClicked(x, y, b); fUser.mouseClicked(x, y, b); fPass.mouseClicked(x, y, b); }
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        int cx = width / 2;
        drawCenteredString(fontRendererObj, addingRelay ? "§lAdd SOCKS5 Proxy Relay" : "§lNetHitReg 1.8.9 Menu", cx, 16, 0xFFFFFF);
        if (!addingRelay) {
            drawCenteredString(fontRendererObj, "§eCombat & HUD", cx - 87, 34, 0xFFFF55);
            drawCenteredString(fontRendererObj, "§bNetwork & Relays", cx + 85, 34, 0x55FFFF);
        } else {
            drawString(fontRendererObj, "Name:", cx - 90, 35, 0xAAAAAA);
            drawString(fontRendererObj, "IP / Port:", cx - 90, 65, 0xAAAAAA);
            drawString(fontRendererObj, "User / Pass (Optional):", cx - 90, 95, 0xAAAAAA);
            fName.drawTextBox(); fHost.drawTextBox(); fPort.drawTextBox(); fUser.drawTextBox(); fPass.drawTextBox();
        }
        super.drawScreen(mx, my, pt);
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
