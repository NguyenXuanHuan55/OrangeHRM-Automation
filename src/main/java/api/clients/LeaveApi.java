package api.clients;

import api.core.ApiSession;
import api.core.Resource;

/** Leave types, entitlements, requests, balances and the leave settings. */
public class LeaveApi {
    private final ApiSession session;

    public LeaveApi(ApiSession session) {
        this.session = session;
    }

    public Resource leaveTypes() {
        return new Resource(session, "leave/leave-types");
    }

    public Resource eligibleLeaveTypes() {
        return new Resource(session, "leave/leave-types/eligible");
    }

    public Resource leavePeriod() {
        return new Resource(session, "leave/leave-period");
    }

    public Resource leavePeriods() {
        return new Resource(session, "leave/leave-periods");
    }

    public Resource workWeek() {
        return new Resource(session, "leave/workweek");
    }

    public Resource holidays() {
        return new Resource(session, "leave/holidays");
    }

    public Resource entitlements() {
        return new Resource(session, "leave/leave-entitlements");
    }

    public Resource entitlementCheck(Object id) {
        return new Resource(session, "leave/leave-entitlements/{id}/validation/entitlements", id);
    }

    public Resource employeesEntitlements() {
        return new Resource(session, "leave/employees/leave-entitlements");
    }

    public Resource employeeEntitlements(Object empNumber) {
        return new Resource(session, "leave/employees/{empNumber}/leave-entitlements", empNumber);
    }

    public Resource myRequests() {
        return new Resource(session, "leave/leave-requests");
    }

    public Resource employeeRequests() {
        return new Resource(session, "leave/employees/leave-requests");
    }

    public Resource employeeRequestsBulk() {
        return new Resource(session, "leave/employees/leave-requests/bulk");
    }

    public Resource leavesOfRequest(Object leaveRequestId) {
        return new Resource(session, "leave/leave-requests/{leaveRequestId}/leaves", leaveRequestId);
    }

    public Resource requestComments(Object leaveRequestId) {
        return new Resource(session, "leave/leave-requests/{leaveRequestId}/leave-comments", leaveRequestId);
    }

    public Resource leaves() {
        return new Resource(session, "leave/leaves");
    }

    public Resource leavesBulk() {
        return new Resource(session, "leave/leaves/bulk");
    }

    public Resource leaveComments(Object leaveId) {
        return new Resource(session, "leave/leaves/{leaveId}/leave-comments", leaveId);
    }

    public Resource employeeLeaves() {
        return new Resource(session, "leave/employees/leaves");
    }

    public Resource balance(Object leaveTypeId) {
        return new Resource(session, "leave/leave-balance/leave-type/{leaveTypeId}", leaveTypeId);
    }

    public Resource employeeBalances() {
        return new Resource(session, "leave/employees/leave-balances");
    }

    public Resource overlaps() {
        return new Resource(session, "leave/overlap-leaves");
    }

    public Resource reports() {
        return new Resource(session, "leave/reports");
    }

    public Resource reportData() {
        return new Resource(session, "leave/reports/data");
    }
}
