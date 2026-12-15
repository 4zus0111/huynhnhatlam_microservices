package com.bhms.rental.client;

import com.bhms.rental.client.dto.PropertyRoomView;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Feign client; the common-web interceptor adds {@code X-Internal-Api-Key} and the request id. */
@FeignClient(name = "property-service", url = "${bhms.clients.property-service.url}")
public interface PropertyClient {

  @GetMapping("/internal/rooms/{id}")
  PropertyRoomView getRoom(@PathVariable("id") UUID id);
}
