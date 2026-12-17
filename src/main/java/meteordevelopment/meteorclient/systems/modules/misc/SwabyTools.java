package meteordevelopment.meteorclient.systems.modules.misc;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.gui.widgets.containers.WHorizontalList;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.orbit.EventHandler;

import java.util.ArrayList;

public class SwabyTools extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> announce = sgGeneral.add(new BoolSetting.Builder()
        .name("announce")
        .description("Print a chat message when this module is toggled.")
        .defaultValue(true)
        .build());

    private final Setting<Integer> interval = sgGeneral.add(new IntSetting.Builder()
        .name("interval")
        .description("Ticks between each run of the tick action.")
        .defaultValue(20).min(1).sliderMax(200)
        .build());

    private int timer;

    public SwabyTools() {
        super(Categories.Misc, "swaby-tools", "Custom tools with GUI buttons.");
    }

    // Buttons shown inside this module's GUI window.
    @Override
    public WWidget getWidget(GuiTheme theme) {
        WVerticalList list = theme.verticalList();

        WHorizontalList row1 = list.add(theme.horizontalList()).expandX().widget();

        WButton panic = row1.add(theme.button("Panic (disable all)")).expandX().widget();
        panic.action = this::panic;

        WButton coords = row1.add(theme.button("Copy coords")).expandX().widget();
        coords.action = this::copyCoords;

        WHorizontalList row2 = list.add(theme.horizontalList()).expandX().widget();

        WButton count = row2.add(theme.button("Active modules")).expandX().widget();
        count.action = () -> info("%d module(s) active.", Modules.get().getActive().size());

        WButton reset = row2.add(theme.button("Reset timer")).expandX().widget();
        reset.action = () -> {
            timer = 0;
            info("Timer reset.");
        };

        return list;
    }

    /** Turns off every active module except this one. */
    private void panic() {
        int n = 0;
        for (Module m : new ArrayList<>(Modules.get().getActive())) {
            if (m == this) continue;
            m.toggle();
            n++;
        }
        info("Disabled %d module(s).", n);
    }

    private void copyCoords() {
        if (mc.player == null) {
            error("Not in a world.");
            return;
        }
        String s = String.format("%d %d %d",
            (int) Math.floor(mc.player.getX()),
            (int) Math.floor(mc.player.getY()),
            (int) Math.floor(mc.player.getZ()));
        mc.keyboard.setClipboard(s);
        info("Copied: %s", s);
    }

    @Override
    public void onActivate() {
        timer = 0;
        if (announce.get()) info("Enabled.");
    }

    @Override
    public void onDeactivate() {
        if (announce.get()) info("Disabled.");
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (++timer < interval.get()) return;
        timer = 0;
        // Put your repeating logic here.
    }
}
