package com.devsu.hackerearth.backend.client.event;

import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PublicClientDto;
import com.devsu.hackerearth.backend.client.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

import javax.websocket.OnClose;

import org.springframework.kafka.annotation.KafkaListener;

import org.springframework.kafka.core.KafkaTemplate;

@Component
public class KafkaEventListener {
  public static final String REQUEST_TOPIC = "cliente-topic-reqs";
  public static final String RESPONSE_TOPIC = "cliente-topic-res";
  public static final String GROUP_ID = "clientes-group-id";

  private final ClientService clientService;
  private final KafkaTemplate<String, ClientResponse> kafkaTemplate;
  private final ObjectMapper objectMapper;

  public KafkaEventListener(
    ClientService clientService,
    KafkaTemplate<String, ClientResponse> kafkaTemplate, ObjectMapper objectMapper)
  {
    this.clientService = clientService;
    this.kafkaTemplate = kafkaTemplate;
    this.objectMapper = objectMapper;
  }

  @KafkaListener(
    topics = REQUEST_TOPIC,
    groupId = GROUP_ID
  )

  public void onRequest(ClientRequest request)
  {
    if(request == null || request.getRequestId() == null || request.getClientId() == null)
    {
      return;
    }
    System.out.println("Se ha recibido un evento: "+request.getClientId());
    try
    {

      ClientDto client = clientService.getById(request.getClientId());
      ClientResponse response;

      if (client == null)
      {
        response = new ClientResponse(request.getRequestId(), request.getClientId(), null, false);
        System.out.println("NO se ha obtenido el cliente correspondiente");
      }
      else
      {
          response = new ClientResponse(request.getRequestId(), client.getId(), client.getName(), true);
      }
      System.out.println("Se ha procesado correctamente el evento");
      kafkaTemplate.send(RESPONSE_TOPIC, request.getRequestId(), response);
    }
    catch(Exception e)
    {
      System.out.println("error "+ e);
    }
  }

}
