package com.quy.toranoshop.chatbot.service;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.quy.toranoshop.chatbot.model.ChatRole;

// Keep catalogue assertions independent of generated prose and network access.
final class CatalogueTestClient {
    static GeminiAdviceClient configured() {
        GeminiAdviceClient client = mock(GeminiAdviceClient.class);
        when(client.configured()).thenReturn(true);
        try {
            when(client.consult(any(ChatRole.class), anyString(), anyList(), anyList(), anyString()))
                    .thenAnswer(call -> call.getArgument(4));
        } catch (java.io.IOException | InterruptedException ex) {
            throw new AssertionError(ex);
        }
        return client;
    }
}
