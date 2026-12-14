/**
 * Servlet infrastructure shared by business services: global exception handler, gateway-header
 * authentication filter, internal API key filter, JPA auditing, request-id/MDC filter and the
 * Feign interceptor. The reactive api-gateway must never depend on this module.
 */
package com.bhms.common.web;
