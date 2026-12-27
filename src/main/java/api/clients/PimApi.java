package api.clients;

import api.core.ApiSession;
import api.core.Resource;

/** Employees, their files and the PIM settings. */
public class PimApi {
    private final ApiSession session;

    public PimApi(ApiSession session) {
        this.session = session;
    }

    public Resource employees() {
        return new Resource(session, "pim/employees");
    }

    public Resource employeeCount() {
        return new Resource(session, "pim/employees/count");
    }

    public Resource personalDetails(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/personal-details", empNumber);
    }

    public Resource contactDetails(Object empNumber) {
        return new Resource(session, "pim/employee/{empNumber}/contact-details", empNumber);
    }

    public Resource workEmailCheck(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/contact-details/validation/work-emails", empNumber);
    }

    public Resource otherEmailCheck(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/contact-details/validation/other-emails", empNumber);
    }

    public Resource picture(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/picture", empNumber);
    }

    public Resource emergencyContacts(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/emergency-contacts", empNumber);
    }

    public Resource dependents(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/dependents", empNumber);
    }

    public Resource immigrations(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/immigrations", empNumber);
    }

    public Resource jobDetails(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/job-details", empNumber);
    }

    public Resource contract(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/employment-contract", empNumber);
    }

    public Resource terminations(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/terminations", empNumber);
    }

    public Resource salaryComponents(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/salary-components", empNumber);
    }

    public Resource supervisors(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/supervisors", empNumber);
    }

    public Resource subordinates(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/subordinates", empNumber);
    }

    public Resource allowedReportTo(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/report-to/allowed", empNumber);
    }

    public Resource workExperiences(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/work-experiences", empNumber);
    }

    public Resource educations(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/educations", empNumber);
    }

    public Resource skills(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/skills", empNumber);
    }

    public Resource allowedSkills(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/skills/allowed", empNumber);
    }

    public Resource languages(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/languages", empNumber);
    }

    public Resource allowedLanguages(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/languages/allowed", empNumber);
    }

    public Resource fluencies(Object empNumber, Object languageId) {
        return new Resource(session, "pim/employees/{empNumber}/languages/{languageId}/fluencies", empNumber, languageId);
    }

    public Resource licenses(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/licenses", empNumber);
    }

    public Resource allowedLicenses(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/licenses/allowed", empNumber);
    }

    public Resource memberships(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/memberships", empNumber);
    }

    public Resource taxExemption(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/tax-exemption", empNumber);
    }

    public Resource workShift(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/work-shift", empNumber);
    }

    public Resource attachments(Object empNumber, Object screen) {
        return new Resource(session, "pim/employees/{empNumber}/screen/{screen}/attachments", empNumber, screen);
    }

    public Resource employeeCustomFields(Object empNumber) {
        return new Resource(session, "pim/employees/{empNumber}/custom-fields", empNumber);
    }

    public Resource customFields() {
        return new Resource(session, "pim/custom-fields");
    }

    public Resource optionalFields() {
        return new Resource(session, "pim/optional-field");
    }

    public Resource reportingMethods() {
        return new Resource(session, "pim/reporting-methods");
    }

    public Resource terminationReasons() {
        return new Resource(session, "pim/termination-reasons");
    }

    public Resource csvImport() {
        return new Resource(session, "pim/csv-import");
    }

    public Resource definedReports() {
        return new Resource(session, "pim/reports/defined");
    }

    public Resource reports() {
        return new Resource(session, "pim/reports");
    }

    public Resource reportData() {
        return new Resource(session, "pim/reports/data");
    }

    public Resource myself() {
        return new Resource(session, "pim/myself");
    }

    public Resource updatePassword() {
        return new Resource(session, "pim/update-password");
    }
}
