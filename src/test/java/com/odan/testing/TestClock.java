package com.odan.testing;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Objects;

public final class TestClock extends Clock
{
    private static volatile Instant current = Instant.EPOCH;
    private final ZoneId zone;

    public TestClock()
    {
        this(ZoneOffset.UTC);
    }

    private TestClock(ZoneId zone)
    {
        this.zone = Objects.requireNonNull(zone);
    }

    public static void set(String isoUtc)
    {
        set(Instant.parse(isoUtc));
    }

    public static void set(Instant instant)
    {
        current = Objects.requireNonNull(instant);
    }

    public static void reset()
    {
        current = Instant.EPOCH;
    }

    @Override
    public ZoneId getZone()
    {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone)
    {
        return new TestClock(zone);
    }

    @Override
    public Instant instant()
    {
        return current;
    }
}
