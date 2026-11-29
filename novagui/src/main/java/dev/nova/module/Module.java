package dev.nova.module;

import java.util.ArrayList;
import java.util.List;

/** Placeholder module: holds state + settings for the GUI. Hook your own logic to `enabled`. */
public class Module {
    public final String name;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;

    // GUI state
    public boolean expanded;
    public float toggleAnim, expandAnim, hoverAnim;
    public int rx, ry, rw, rh;

    public Module(String name, Category category) { this.name = name; this.category = category; }

    public Module add(Setting s) { settings.add(s); return this; }
    public void toggle() { enabled = !enabled; }
}
