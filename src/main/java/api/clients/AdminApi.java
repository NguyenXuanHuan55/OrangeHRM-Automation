package api.clients;

import api.core.ApiSession;
import api.core.Resource;

/** Accounts, job catalogues, the organization, languages and the configuration. */
public class AdminApi {
    private final ApiSession session;

    public AdminApi(ApiSession session) {
        this.session = session;
    }

    public Resource users() {
        return new Resource(session, "admin/users");
    }

    public Resource usernameCheck() {
        return new Resource(session, "admin/validation/user-name");
    }

    public Resource jobTitles() {
        return new Resource(session, "admin/job-titles");
    }

    public Resource jobSpecification(Object id) {
        return new Resource(session, "admin/job-titles/{id}/specification", id);
    }

    public Resource payGrades() {
        return new Resource(session, "admin/pay-grades");
    }

    public Resource payGradeCurrencies(Object payGradeId) {
        return new Resource(session, "admin/pay-grades/{payGradeId}/currencies", payGradeId);
    }

    public Resource allowedCurrencies(Object payGradeId) {
        return new Resource(session, "admin/pay-grades/{payGradeId}/currencies/allowed", payGradeId);
    }

    public Resource employmentStatuses() {
        return new Resource(session, "admin/employment-statuses");
    }

    public Resource jobCategories() {
        return new Resource(session, "admin/job-categories");
    }

    public Resource workShifts() {
        return new Resource(session, "admin/work-shifts");
    }

    public Resource workShiftEmployees() {
        return new Resource(session, "admin/work-shifts/employees");
    }

    public Resource organization() {
        return new Resource(session, "admin/organization");
    }

    public Resource locations() {
        return new Resource(session, "admin/locations");
    }

    public Resource subunits() {
        return new Resource(session, "admin/subunits");
    }

    public Resource skills() {
        return new Resource(session, "admin/skills");
    }

    public Resource educations() {
        return new Resource(session, "admin/educations");
    }

    public Resource licenses() {
        return new Resource(session, "admin/licenses");
    }

    public Resource languages() {
        return new Resource(session, "admin/languages");
    }

    public Resource memberships() {
        return new Resource(session, "admin/memberships");
    }

    public Resource nationalities() {
        return new Resource(session, "admin/nationalities");
    }

    public Resource theme() {
        return new Resource(session, "admin/theme");
    }

    public Resource themePreview() {
        return new Resource(session, "admin/theme/preview");
    }

    public Resource emailConfiguration() {
        return new Resource(session, "admin/email-configuration");
    }

    public Resource emailSubscriptions() {
        return new Resource(session, "admin/email-subscriptions");
    }

    public Resource subscribers(Object subscriptionId) {
        return new Resource(session, "admin/email-subscriptions/{subscriptionId}/subscribers", subscriptionId);
    }

    public Resource localization() {
        return new Resource(session, "admin/localization");
    }

    public Resource i18nGroups() {
        return new Resource(session, "admin/i18n/groups");
    }

    public Resource languagePackages() {
        return new Resource(session, "admin/i18n/languages");
    }

    public Resource translations(Object languageId) {
        return new Resource(session, "admin/i18n/languages/{languageId}/translations", languageId);
    }

    public Resource translationsBulk(Object languageId) {
        return new Resource(session, "admin/i18n/languages/{languageId}/translations/bulk", languageId);
    }

    public Resource translationErrors(Object languageId) {
        return new Resource(session, "admin/i18n/languages/{languageId}/translations/errors", languageId);
    }

    public Resource translationImport(Object languageId) {
        return new Resource(session, "admin/i18n/languages/{languageId}/import", languageId);
    }

    public Resource translationCheck(Object langStringId) {
        return new Resource(session, "admin/i18n/translation/{langStringId}/validate", langStringId);
    }

    public Resource modules() {
        return new Resource(session, "admin/modules");
    }

    public Resource oauthClients() {
        return new Resource(session, "admin/oauth-clients");
    }

    public Resource ldapConfig() {
        return new Resource(session, "admin/ldap-config");
    }

    public Resource ldapTestConnection() {
        return new Resource(session, "admin/ldap-test-connection");
    }

    public Resource ldapSync() {
        return new Resource(session, "admin/ldap/user-sync");
    }

    public Resource openIdProviders() {
        return new Resource(session, "auth/openid-providers");
    }

    public Resource passwordCheck() {
        return new Resource(session, "auth/public/validation/password");
    }
}
