package com.devsu.hackerearth.backend.account.service;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.account.event.ClientRequest;
import com.devsu.hackerearth.backend.account.event.ClienteResponse;


@Service
public class ClientEventService {

  public static final String REQUEST_TOPIC = "cliente-topic-reqs";
  public static final Duration RESPONSE_TIMEOUT = Duration.ofSeconds(10);

  private final KafkaTemplate<String, ClientRequest> kafkaTemplate;
  private final Map<String, CompletableFuture<ClienteResponse>> pending = new ConcurrentHashMap<>();

  public ClientEventService(
    KafkaTemplate<String, ClientRequest> kafkaTemplate
  )
  {
    this.kafkaTemplate = kafkaTemplate;
  }

  public Optional<String> findClientName(Long clientId)
  {
    if(clientId == null)
    {
        return Optional.empty();
    }

    String requestId = UUID.randomUUID().toString();
    CompletableFuture<ClienteResponse> future = new CompletableFuture<>();
    pending.put(requestId, future);

    try
    {
      System.out.println("Se ha enviado el evento");

      kafkaTemplate.send(REQUEST_TOPIC, requestId, new ClientRequest(requestId, clientId));
      ClienteResponse response = future.get(RESPONSE_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
       System.out.println("Evento recibido "+ response);
      if(!response.isFound())
      {
          return Optional.empty();
      }

      return Optional.ofNullable(response.getName());
    }
    catch (TimeoutException e)
    {
      System.out.println("Se agoto el tiempo de espera");
      return Optional.empty();
    }
    catch (Exception e)
    {
      System.out.println("Ha ocurrido un problema al establecer la conexion: "+e);
      return Optional.empty();
    }
    finally
    {
      pending.remove(requestId);
    }

  }

  public void complete (ClienteResponse response)
  {
    CompletableFuture<ClienteResponse> future = pending.get(response.getRequestId());
    if (future!= null)
    {
      future.complete(response);
    }
  }
}
