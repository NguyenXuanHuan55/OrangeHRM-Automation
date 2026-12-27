package api.clients;

import api.core.ApiSession;
import api.core.Resource;

/** Claim events, expense types, claims with their expenses and files. */
public class ClaimApi {
    private final ApiSession session;

    public ClaimApi(ApiSession session) {
        this.session = session;
    }

    public Resource events() {
        return new Resource(session, "claim/events");
    }

    public Resource expenseTypes() {
        return new Resource(session, "claim/expenses/types");
    }

    public Resource myClaims() {
        return new Resource(session, "claim/requests");
    }

    public Resource employeeClaims(Object empNumber) {
        return new Resource(session, "claim/employees/{empNumber}/requests", empNumber);
    }

    public Resource allClaims() {
        return new Resource(session, "claim/employees/requests");
    }

    public Resource action(Object requestId) {
        return new Resource(session, "claim/requests/{requestId}/action", requestId);
    }

    public Resource expenses(Object requestId) {
        return new Resource(session, "claim/requests/{requestId}/expenses", requestId);
    }

    public Resource attachments(Object requestId) {
        return new Resource(session, "claim/requests/{requestId}/attachments", requestId);
    }
}
