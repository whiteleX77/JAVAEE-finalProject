package com.uav.sim;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TurbulenceTest {

    @Test
    @DisplayName("100 m 高度轻度湍流的标准差和尺度与低空模型公式一致")
    void lowAltitudeAnchor() {
        assertEquals(1.0648814, Turbulence.sigma("LIGHT", 100), 1e-6);
        assertEquals(262.7941372, Turbulence.scale(100), 1e-6);
    }

    @Test
    @DisplayName("中度、重度湍流的标准差分别是轻度的 2 倍和 3 倍")
    void levelsScaleWithW20() {
        double light = Turbulence.sigma("LIGHT", 60);
        assertEquals(2 * light, Turbulence.sigma("MODERATE", 60), 1e-9);
        assertEquals(3 * light, Turbulence.sigma("SEVERE", 60), 1e-9);
    }

    @Test
    @DisplayName("高度超出 10 到 1000 英尺时按边界计算")
    void altitudeClamped() {
        assertEquals(Turbulence.scale(10 * 0.3048), Turbulence.scale(1), 1e-9);
        assertEquals(Turbulence.scale(1000 * 0.3048), Turbulence.scale(800), 1e-9);
    }
}
