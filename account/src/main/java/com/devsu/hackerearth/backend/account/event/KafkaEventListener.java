package com.devsu.hackerearth.backend.account.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.account.service.ClientEventService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class KafkaEventListener {
  public static final String TOPIC = "cliente-topic-res";
  public static final String GROUP_ID = "account-group-id";

  private final ClientEventService clientEventService;
  private final ObjectMapper objectMapper;

  public KafkaEventListener(ClientEventService clientEventService, ObjectMapper objectMapper) {
    this.clientEventService = clientEventService;
    this.objectMapper = objectMapper;
  }

  @KafkaListener(topics = TOPIC, groupId = GROUP_ID)
  public void onResponse(String payload)
  {
    try
    {
      ClienteResponse response = objectMapper.readValue(payload, ClienteResponse.class);
      clientEventService.complete(response);
    }
    catch (Exception e)
    {
      System.out.println("Error parseando ClienteResponse: " + e);
    }
  }
}
