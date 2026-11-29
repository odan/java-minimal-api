package com.odan.config;

import com.google.inject.AbstractModule;
import com.odan.testing.TestClock;
import java.time.Clock;

public final class TestModule extends AbstractModule
{

    @Override
    protected void configure()
    {
        bind(Clock.class).toInstance(TestClock.clock());
    }
}
