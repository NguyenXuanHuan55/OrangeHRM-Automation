package api.clients;

import api.core.ApiSession;
import api.core.Resource;

/** Dashboard, directory, maintenance and the parts every module uses. */
public class GeneralApi {
    private final ApiSession session;

    public GeneralApi(ApiSession session) {
        this.session = session;
    }

    public Resource shortcuts() {
        return new Resource(session, "dashboard/shortcuts");
    }

    public Resource actionSummary() {
        return new Resource(session, "dashboard/employees/action-summary");
    }

    public Resource onLeaveToday() {
        return new Resource(session, "dashboard/employees/leaves");
    }

    public Resource onLeaveConfig() {
        return new Resource(session, "dashboard/config/employee-on-leave-today");
    }

    public Resource bySubunit() {
        return new Resource(session, "dashboard/employees/subunit");
    }

    public Resource byLocation() {
        return new Resource(session, "dashboard/employees/locations");
    }

    public Resource timeAtWork() {
        return new Resource(session, "dashboard/employees/time-at-work");
    }

    public Resource directory() {
        return new Resource(session, "directory/employees");
    }

    public Resource purgeEmployee() {
        return new Resource(session, "maintenance/purge");
    }

    public Resource purgeCandidates() {
        return new Resource(session, "maintenance/candidates/purge");
    }

    public Resource purgeableCandidates() {
        return new Resource(session, "maintenance/candidates");
    }

    public Resource about() {
        return new Resource(session, "core/about");
    }

    public Resource version() {
        return new Resource(session, "core/public/version");
    }

    public Resource dataGroups() {
        return new Resource(session, "core/data-groups");
    }

    public Resource uniqueCheck() {
        return new Resource(session, "core/validation/unique");
    }

    public Resource systemCheck() {
        return new Resource(session, "core/system-check");
    }

    public Resource mobileMenu() {
        return new Resource(session, "mobile/menus");
    }
}
