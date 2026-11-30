package com.odan.infrastructure.validation;

import static com.odan.infrastructure.validation.ValidationMessages.INVALID;
import static com.odan.infrastructure.validation.ValidationMessages.MUST_BE_ISO_DATE_TIME;
import static com.odan.infrastructure.validation.ValidationMessages.MUST_BE_ISO_OFFSET_DATE_TIME;
import static com.odan.infrastructure.validation.ValidationMessages.MUST_BE_POSITIVE_NUMBER;
import static com.odan.infrastructure.validation.ValidationMessages.MUST_BE_STRING;
import static com.odan.infrastructure.validation.ValidationMessages.MUST_NOT_BE_NEGATIVE;
import static com.odan.infrastructure.validation.ValidationMessages.REQUIRED;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public final class FieldValidation<T>
{
    private static final Runnable NO_OP = () -> {
    };

    private final ValidationResult result;
    private final String field;
    private final T value;
    private final Runnable onFailure;

    private boolean stopped;
    private boolean hasElementErrors;

    FieldValidation(ValidationResult result, String field, T value)
    {
        this(result, field, value, false, NO_OP);
    }

    private FieldValidation(
            ValidationResult result,
            String field,
            T value,
            boolean stopped,
            Runnable onFailure)
    {
        this.result = result;
        this.field = field;
        this.value = value;
        this.stopped = stopped;
        this.onFailure = onFailure;
    }

    public <R> FieldValidation<R> field(
            String property,
            Function<? super T, ? extends R> extractor)
    {
        String childField = field + "." + property;

        if (stopped || value == null) {
            return new FieldValidation<>(
                    result,
                    childField,
                    null,
                    true,
                    NO_OP);
        }

        return new FieldValidation<>(
                result,
                childField,
                extractor.apply(value),
                false,
                this::stop);
    }

    public <E> FieldValidation<T> each(
            Class<E> elementType,
            Consumer<FieldValidation<E>> validation)
    {
        if (stopped || !(value instanceof Collection<?> collection)) {
            return this;
        }

        int index = 0;

        for (Object element : collection) {
            validation.accept(
                    new FieldValidation<>(
                            result,
                            "%s[%d]".formatted(field, index++),
                            elementType.cast(element),
                            false,
                            () -> hasElementErrors = true));
        }

        return this;
    }

    public FieldValidation<T> matches(String regex)
    {
        return matches(regex, INVALID);
    }

    public FieldValidation<T> matches(String regex, String message)
    {
        if (stopped || value == null) {
            return this;
        }

        if (!(value instanceof String string)) {
            return failIf(true, MUST_BE_STRING);
        }

        return failIf(!string.matches(regex), message);
    }

    public FieldValidation<T> check(Predicate<? super T> predicate, String message)
    {
        return failIf(
                !stopped && !hasElementErrors && value != null && predicate.test(value),
                message);
    }

    private FieldValidation<T> failIf(boolean condition, String message)
    {
        if (!stopped && condition) {
            fail(message);
        }

        return this;
    }

    private void fail(String message)
    {
        result.add(field, message);
        stop();
    }

    private void stop()
    {
        stopped = true;
        onFailure.run();
    }

    public FieldValidation<T> notNull()
    {
        return notNull(REQUIRED);
    }

    public FieldValidation<T> notNull(String message)
    {
        return failIf(value == null, message);
    }

    public FieldValidation<T> notEmptyCollection()
    {
        return notEmpty();
    }

    public FieldValidation<T> notEmptyCollection(String message)
    {
        return notEmpty(message);
    }

    public FieldValidation<T> notEmpty()
    {
        return notEmpty(REQUIRED);
    }

    public FieldValidation<T> notEmpty(String message)
    {
        return failIf(
                value instanceof Collection<?> collection && collection.isEmpty(),
                message);
    }

    public FieldValidation<T> notBlank()
    {
        return notBlank(REQUIRED);
    }

    public FieldValidation<T> notBlank(String message)
    {
        if (stopped || value == null) {
            return this;
        }

        if (!(value instanceof String string)) {
            return failIf(true, MUST_BE_STRING);
        }

        return failIf(string.isBlank(), message);
    }

    public FieldValidation<T> positive()
    {
        return positive(MUST_BE_POSITIVE_NUMBER);
    }

    public FieldValidation<T> positive(String message)
    {
        return failIf(
                value instanceof Number number && number.doubleValue() <= 0,
                message);
    }

    public FieldValidation<T> nonNegative()
    {
        return nonNegative(MUST_NOT_BE_NEGATIVE);
    }

    public FieldValidation<T> nonNegative(String message)
    {
        return failIf(
                value instanceof Number number && number.doubleValue() < 0,
                message);
    }

    public FieldValidation<T> isoLocalDateTime()
    {
        return isoLocalDateTime(MUST_BE_ISO_DATE_TIME);
    }

    public FieldValidation<T> isoLocalDateTime(String message)
    {
        if (stopped || value == null) {
            return this;
        }

        if (!(value instanceof String string)) {
            return failIf(true, MUST_BE_STRING);
        }

        try {
            LocalDateTime.parse(string, DateTimeFormatter.ISO_LOCAL_DATE_TIME);

            return this;
        } catch (DateTimeParseException exception) {
            return failIf(true, message);
        }
    }

    public FieldValidation<T> isoOffsetDateTime()
    {
        return isoOffsetDateTime(MUST_BE_ISO_OFFSET_DATE_TIME);
    }

    public FieldValidation<T> isoOffsetDateTime(String message)
    {
        if (stopped || value == null) {
            return this;
        }

        if (!(value instanceof String string)) {
            return failIf(true, MUST_BE_STRING);
        }

        try {
            OffsetDateTime.parse(string, DateTimeFormatter.ISO_OFFSET_DATE_TIME);

            return this;
        } catch (DateTimeParseException exception) {
            return failIf(true, message);
        }
    }
}
