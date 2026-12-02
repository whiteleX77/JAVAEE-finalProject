package com.uav.sim;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CrowdTest {
    private static double after(int rounds, String type, int hour) {
        Random rnd = new Random(1);
        double sum = 0;
        for (int i = 0; i < 2000; i++) {
            int n = 8;
            for (int k = 0; k < rounds; k++) {
                n = Crowd.next(n, type, LocalTime.of(hour, 0), rnd);
            }
            sum += n;
        }
        return sum / 2000;
    }

    @Test
    @DisplayName("饭点的食堂、下课时的教学楼人更多")
    void busyHours() {
        assertTrue(Crowd.mean("食堂", LocalTime.of(12, 0)) > Crowd.mean("食堂", LocalTime.of(15, 0)));
        assertTrue(Crowd.mean("教学楼", LocalTime.of(9, 42)) > Crowd.mean("教学楼", LocalTime.of(10, 30)));
    }

    @Test
    @DisplayName("喊话后人逐渐散开，饭点的食堂不断有人来，散得慢")
    void thinsOut() {
        assertTrue(after(1, "图书馆", 23) > after(3, "图书馆", 23));
        assertTrue(after(6, "图书馆", 23) < 1);
        assertTrue(after(6, "食堂", 12) > 3);
    }
}
