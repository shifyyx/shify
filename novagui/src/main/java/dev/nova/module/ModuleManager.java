package dev.nova.module;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    public static final List<Module> ALL = new ArrayList<>();

    static {
        ALL.add(new Module("Hit Sounds", Category.COMBAT)
                .add(new Setting.Mode("Sound", 0, "Bell", "Pop", "Bonk"))
                .add(new Setting.Number("Volume", 60, 0, 100, 5)));
        ALL.add(new Module("Crit Particles", Category.COMBAT)
                .add(new Setting.Number("Amount", 8, 1, 20, 1)));

        ALL.add(new Module("Toggle Sprint", Category.MOVEMENT)
                .add(new Setting.Bool("Keep after hit", true)));
        ALL.add(new Module("Free Look", Category.MOVEMENT)
                .add(new Setting.Number("Sensitivity", 1.0, 0.5, 3.0, 0.1)));

        ALL.add(new Module("Fullbright", Category.RENDER)
                .add(new Setting.Mode("Mode", 0, "Gamma", "Night Vision")));
        ALL.add(new Module("Zoom", Category.RENDER)
                .add(new Setting.Number("Zoom", 4, 1, 10, 0.5))
                .add(new Setting.Bool("Smooth", true)));
        ALL.add(new Module("Hit Particles", Category.RENDER)
                .add(new Setting.Mode("Style", 0, "Star", "Heart", "Circle"))
                .add(new Setting.Number("Size", 1.0, 0.5, 3.0, 0.1)));
        ALL.add(new Module("Custom Sky", Category.RENDER)
                .add(new Setting.Mode("Time", 2, "Day", "Dusk", "Night"))
                .add(new Setting.Bool("Stars", true)));
        ALL.add(new Module("Block Overlay", Category.RENDER)
                .add(new Setting.Number("Opacity", 40, 0, 100, 5)));

        ALL.add(new Module("Auto Respawn", Category.PLAYER));
        ALL.add(new Module("Item Scroller", Category.PLAYER)
                .add(new Setting.Bool("Reverse", false)));

        ALL.add(new Module("Discord RPC", Category.MISC));
        ALL.add(new Module("Streamer Mode", Category.MISC)
                .add(new Setting.Bool("Hide name", true)));
    }

    public static List<Module> of(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : ALL) if (m.category == c) out.add(m);
        return out;
    }

    private ModuleManager() {}
}
