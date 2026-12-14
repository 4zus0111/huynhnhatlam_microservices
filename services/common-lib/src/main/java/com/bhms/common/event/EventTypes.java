package com.bhms.common.event;

/** Routing keys; equal to {@link EventEnvelope#eventType()}. */
public final class EventTypes {

  public static final String USER_ACCOUNT_CREATED = "user.account-created";
  public static final String USER_PASSWORD_RESET_REQUESTED = "user.password-reset-requested";
  public static final String CONTRACT_ACTIVATED = "contract.activated";
  public static final String CONTRACT_EXPIRING_SOON = "contract.expiring-soon";
  public static final String CONTRACT_TERMINATED = "contract.terminated";
  public static final String INCIDENT_CREATED = "incident.created";
  public static final String INCIDENT_STATUS_CHANGED = "incident.status-changed";
  public static final String INVOICE_ISSUED = "invoice.issued";
  public static final String INVOICE_DUE_SOON = "invoice.due-soon";
  public static final String INVOICE_OVERDUE = "invoice.overdue";
  public static final String INVOICE_GENERATION_SUMMARY = "invoice.generation-summary";
  public static final String PAYMENT_CONFIRMED = "payment.confirmed";

  private EventTypes() {}
}
