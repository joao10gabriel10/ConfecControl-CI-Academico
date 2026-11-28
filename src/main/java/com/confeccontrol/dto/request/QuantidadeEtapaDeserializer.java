package com.confeccontrol.dto.request;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

/** Impede truncamento de números decimais antes da validação das quantidades. */
public class QuantidadeEtapaDeserializer extends StdDeserializer<Integer> {
    public QuantidadeEtapaDeserializer() { super(Integer.class); }

    @Override
    public Integer deserialize(JsonParser parser, DeserializationContext context) {
        if (parser.currentToken() == JsonToken.VALUE_NUMBER_INT) return parser.getIntValue();
        return (Integer) context.handleUnexpectedToken(Integer.class, parser);
    }
}
