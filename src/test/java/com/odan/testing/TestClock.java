package com.odan.testing;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

public final class TestClock
{

    public static final Instant DEFAULT = Instant.parse("2023-12-31T00:00:00Z");

    private static final Mutable CLOCK = new Mutable(DEFAULT, ZoneOffset.UTC);

    private TestClock()
    {
    }

    public static Clock clock()
    {
        return CLOCK;
    }

    public static void set(String isoUtc)
    {
        CLOCK.set(Instant.parse(isoUtc));
    }

    public static void set(Instant instant)
    {
        CLOCK.set(instant);
    }

    public static void reset()
    {
        CLOCK.set(DEFAULT);
    }

    private static final class Mutable extends Clock
    {

        private final ZoneId zone;

        private volatile Instant instant;

        private Mutable(Instant instant, ZoneId zone)
        {
            this.instant = instant;
            this.zone = zone;
        }

        private void set(Instant instant)
        {
            this.instant = instant;
        }

        @Override
        public ZoneId getZone()
        {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone)
        {
            return zone.equals(this.zone) ? this : Clock.fixed(instant, zone);
        }

        @Override
        public Instant instant()
        {
            return instant;
        }
    }
}
