package com.odan.infrastructure.validation;

import static org.junit.jupiter.api.Assertions.*;

import io.javalin.validation.ValidationException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

final class ValidationResultTest
{
    @Test
    void stopsDependentChecksButCollectsIndependentErrors()
    {
        var result = new ValidationResult();
        var called = new AtomicBoolean();
        result.field("name", " ").notNull().notBlank()
                .check(value -> {
                    called.set(true);
                    return true;
                }, "Must not run");
        result.field("email", (String) null).notNull().notBlank();
        var exception = assertThrows(ValidationException.class, result::throwIfInvalid);
        assertFalse(called.get());
        assertEquals(2, exception.getErrors().size());
        assertEquals(1, exception.getErrors().get("name").size());
    }

    @Test
    void skipsAbsentOptionalValues()
    {
        var result = new ValidationResult();
        result.field("name", (String) null).notBlank()
                .check(value -> {
                    throw new AssertionError("Optional check ran");
                }, "Invalid");
        assertTrue(result.isValid());
    }

    @Test
    void reportsNonStringBlankCheckAsFieldError()
    {
        var result = new ValidationResult();
        result.field("name", 123).notBlank();
        assertThrows(ValidationException.class, result::throwIfInvalid);
    }

    @Test
    void indexesElementsAndSkipsCollectionChecksAfterElementFailure()
    {
        var result = new ValidationResult();
        result.collection("items", List.of("", "valid", " ")).notNull().notEmptyCollection()
                .each(String.class, element -> element.notNull().notBlank())
                .check(values -> {
                    throw new AssertionError("Collection check ran");
                }, "Invalid");
        var exception = assertThrows(ValidationException.class, result::throwIfInvalid);
        assertEquals(List.of("items[0]", "items[2]"), List.copyOf(exception.getErrors().keySet()));
    }

    @Test
    void reportsNestedPropertiesAndContinuesAcrossElements()
    {
        var result = new ValidationResult();
        result.collection("items", List.of(new Item(), new Item()))
                .each(Item.class, element -> {
                    element.field("name", item -> item.name).notNull();
                    element.field("quantity", item -> item.quantity).positive();
                });
        var exception = assertThrows(ValidationException.class, result::throwIfInvalid);
        assertEquals(List.of("items[0].name", "items[1].name"), List.copyOf(exception.getErrors().keySet()));
    }

    private static final class Item
    {
        String name;
        int quantity;
    }
}
