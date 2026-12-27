package api.clients;

import api.core.ApiSession;
import api.core.Resource;

/** Customers, projects, timesheets and attendance. */
public class TimeApi {
    private final ApiSession session;

    public TimeApi(ApiSession session) {
        this.session = session;
    }

    public Resource customers() {
        return new Resource(session, "time/customers");
    }

    public Resource customerNameCheck() {
        return new Resource(session, "time/validation/customer-name");
    }

    public Resource projects() {
        return new Resource(session, "time/projects");
    }

    public Resource projectNameCheck() {
        return new Resource(session, "time/validation/project-name");
    }

    public Resource projectAdmins() {
        return new Resource(session, "time/project-admins");
    }

    public Resource activities(Object projectId) {
        return new Resource(session, "time/project/{projectId}/activities", projectId);
    }

    public Resource activityNameCheck(Object projectId) {
        return new Resource(session, "time/validation/activity-name/{projectId}", projectId);
    }

    public Resource copyActivities(Object toProjectId, Object fromProjectId) {
        return new Resource(session, "time/projects/{toProjectId}/activities/copy/{fromProjectId}", toProjectId, fromProjectId);
    }

    public Resource timesheetPeriod() {
        return new Resource(session, "time/time-sheet-period");
    }

    public Resource timeFormat() {
        return new Resource(session, "time/config/time-format");
    }

    public Resource myTimesheets() {
        return new Resource(session, "time/timesheets");
    }

    public Resource defaultTimesheet() {
        return new Resource(session, "time/timesheets/default");
    }

    public Resource myEntries(Object timesheetId) {
        return new Resource(session, "time/timesheets/{timesheetId}/entries", timesheetId);
    }

    public Resource entryComment(Object timesheetId) {
        return new Resource(session, "time/timesheets/{timesheetId}/entries/comment", timesheetId);
    }

    public Resource commentOfEntry(Object timesheetId, Object id) {
        return new Resource(session, "time/timesheets/{timesheetId}/entries/{id}/comment", timesheetId, id);
    }

    public Resource actionLogs(Object timesheetId) {
        return new Resource(session, "time/timesheets/{timesheetId}/action-logs", timesheetId);
    }

    public Resource employeeTimesheets(Object empNumber) {
        return new Resource(session, "time/employees/{empNumber}/timesheets", empNumber);
    }

    public Resource employeeEntries(Object timesheetId) {
        return new Resource(session, "time/employees/timesheets/{timesheetId}/entries", timesheetId);
    }

    public Resource employeeTimesheetList() {
        return new Resource(session, "time/employees/timesheets/list");
    }

    public Resource timesheetActivityCheck(Object timesheetId) {
        return new Resource(session, "time/validation/{timesheetId}/project-activity", timesheetId);
    }

    public Resource reports() {
        return new Resource(session, "time/reports");
    }

    public Resource reportData() {
        return new Resource(session, "time/reports/data");
    }

    public Resource attendanceConfig() {
        return new Resource(session, "attendance/configs");
    }

    public Resource currentDateTime() {
        return new Resource(session, "attendance/current-datetime");
    }

    public Resource timezones() {
        return new Resource(session, "attendance/timezones");
    }

    public Resource myRecords() {
        return new Resource(session, "attendance/records");
    }

    public Resource latestRecord() {
        return new Resource(session, "attendance/records/latest");
    }

    public Resource employeeRecords(Object empNumber) {
        return new Resource(session, "attendance/employees/{empNumber}/records", empNumber);
    }

    public Resource attendanceSummary() {
        return new Resource(session, "attendance/employees/summary");
    }

    public Resource punchInOverlaps() {
        return new Resource(session, "attendance/punch-in/overlaps");
    }

    public Resource punchOutOverlaps() {
        return new Resource(session, "attendance/punch-out/overlaps");
    }

    public Resource editPunchInOverlaps() {
        return new Resource(session, "attendance/records/punch-in-overlaps");
    }

    public Resource editPunchOutOverlaps() {
        return new Resource(session, "attendance/records/punch-out-overlaps");
    }
}
