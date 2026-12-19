package com.devsu.hackerearth.backend.client.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientResponse {
  private String requestId;
  private Long clientId;
  private String name;
  private boolean found;
}
