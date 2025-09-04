package com.example.command;

import com.example.backend.command.model.wine.request.WineCommandRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CommandSerializationTest {

    @Test
    public void serializeWineCommandRequest() throws JsonProcessingException {
        WineCommandRequest wineCommandRequest = new WineCommandRequest("test", "abcd");
        ObjectMapper objectMapper = new ObjectMapper();
        String resultJson = objectMapper.writeValueAsString(wineCommandRequest);

        ObjectMapper resultObjectMapper = new ObjectMapper();
        WineCommandRequest deserialized = resultObjectMapper.readValue(resultJson, WineCommandRequest.class);
        assertEquals(deserialized, wineCommandRequest);
        assertEquals(deserialized.toString(), wineCommandRequest.toString());
    }
}
