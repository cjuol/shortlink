package com.cjuol.shortlink.qr;

/**
 * Matriz lógica de un QR: una celda por módulo, sin escalado, más la máscara de
 * zonas funcionales (finder, separadores, alineación, timing, formato/versión).
 */
public final class EncodedQr {

    private final boolean[][] modules;   // [y][x], true = módulo oscuro
    private final boolean[][] functional; // [y][x], true = zona funcional
    private final int version;
    private final int dimension;

    public EncodedQr(boolean[][] modules, boolean[][] functional, int version) {
        this.modules = modules;
        this.functional = functional;
        this.version = version;
        this.dimension = modules.length;
    }

    public boolean isDark(int x, int y) {
        return modules[y][x];
    }

    public boolean isFunctional(int x, int y) {
        return functional[y][x];
    }

    public int version() {
        return version;
    }

    public int dimension() {
        return dimension;
    }
}
