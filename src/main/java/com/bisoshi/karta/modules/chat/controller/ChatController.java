package com.bisoshi.karta.modules.chat.controller;

import com.bisoshi.karta.modules.chat.dto.ChatMessageRequest;
import com.bisoshi.karta.modules.chat.service.ChatService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.sse.Sse;
import jakarta.ws.rs.sse.SseEventSink;

import java.util.UUID;
import jakarta.ws.rs.*;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.Authenticated;
import org.jboss.resteasy.reactive.RestPath;

@Path("/api/v1/projects/{projectId}/chat")
@RequiredArgsConstructor
@Tag(name = "Project Chat", description = "AI assistant chat with project documents")
@Authenticated
public class ChatController {

    private final SecurityIdentity authentication;

    private final ChatService chatService;

    @POST
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @Operation(summary = "Chat with project documents", description = "Send a message to the AI assistant and receive a streaming response based on selected documents")
    public void chat(
            @RestPath UUID projectId,
            ChatMessageRequest request,
            @Context SseEventSink eventSink,
            @Context Sse sse) {
        chatService.chat(projectId, request, authentication, eventSink, sse);
    }
}
