package net.bastty.hitboxes;

public record ColorRgb(float r, float g, float b) {
    public static ColorRgb fromHex(String hex) {
        if (hex == null) return new ColorRgb(1.0f, 1.0f, 1.0f);
        String clean = hex.trim();
        if (clean.startsWith("#")) clean = clean.substring(1);
        if (clean.length() != 6) return new ColorRgb(1.0f, 1.0f, 1.0f);

        try {
            int rgb = Integer.parseInt(clean, 16);
            float r = ((rgb >> 16) & 255) / 255.0f;
            float g = ((rgb >> 8) & 255) / 255.0f;
            float b = (rgb & 255) / 255.0f;
            return new ColorRgb(r, g, b);
        } catch (NumberFormatException ignored) {
            return new ColorRgb(1.0f, 1.0f, 1.0f);
        }
    }

    public int toArgb() {
        int rr = Math.max(0, Math.min(255, Math.round(r * 255.0f)));
        int gg = Math.max(0, Math.min(255, Math.round(g * 255.0f)));
        int bb = Math.max(0, Math.min(255, Math.round(b * 255.0f)));
        return 0xFF000000 | (rr << 16) | (gg << 8) | bb;
    }
}
