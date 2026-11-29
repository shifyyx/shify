package dev.nova.module;

public abstract class Setting {
    public final String name;
    protected Setting(String name) { this.name = name; }

    public static class Bool extends Setting {
        public boolean value;
        public float anim; // 0..1, used by the GUI
        public Bool(String name, boolean value) { super(name); this.value = value; this.anim = value ? 1f : 0f; }
    }

    public static class Number extends Setting {
        public double value, min, max, step;
        public int tx, tw; // slider track bounds, filled in by the GUI every frame
        public float shown; // animated 0..1
        public Number(String name, double value, double min, double max, double step) {
            super(name); this.value = value; this.min = min; this.max = max; this.step = step;
            this.shown = (float) ((value - min) / (max - min));
        }
        public void setFromFraction(double t) {
            t = Math.max(0, Math.min(1, t));
            double raw = min + (max - min) * t;
            value = Math.max(min, Math.min(max, Math.round(raw / step) * step));
        }
    }

    public static class Mode extends Setting {
        public final String[] modes;
        public int index;
        public Mode(String name, int index, String... modes) { super(name); this.modes = modes; this.index = index; }
        public String get() { return modes[index]; }
        public void next() { index = (index + 1) % modes.length; }
        public void prev() { index = (index - 1 + modes.length) % modes.length; }
    }
}
