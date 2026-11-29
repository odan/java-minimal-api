package com.odan.application.users.createuser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.time.LocalDate;

public final class FlexibleDateDeserializer extends JsonDeserializer<LocalDate>
{

    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext context) throws IOException
    {
        var text = parser.getValueAsString();
        if (text == null || text.isBlank()) {
            return null;
        }
        if (text.length() >= 10 && text.charAt(4) == '-' && text.charAt(7) == '-') {
            return LocalDate.parse(text.substring(0, 10));
        }
        return LocalDate.parse(text);
    }

    @Override
    public LocalDate getNullValue(DeserializationContext context)
    {
        return null;
    }
}
