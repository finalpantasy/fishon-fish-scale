package io.github.finalpantasy.fishonscale.update;

import java.util.concurrent.atomic.AtomicBoolean;

public final class OneShotGate {
    private final AtomicBoolean started = new AtomicBoolean();

    public boolean tryStart() {
        return started.compareAndSet(false, true);
    }
}
