package com.devsu.hackerearth.backend.account.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClienteResponse {
  private String requestId;
  private Long clientId;
  private String name;
  private boolean found;
}
