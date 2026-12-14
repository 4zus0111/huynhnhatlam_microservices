package com.bhms.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "bhms.jwt.secret=test-secret-test-secret-test-secret-123")
class ApiGatewayApplicationTests {

  @Test
  void contextLoads() {}
}
