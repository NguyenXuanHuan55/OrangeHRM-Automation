package orangehrm;

import api.clients.AdminApi;
import api.clients.BuzzApi;
import api.clients.ClaimApi;
import api.clients.GeneralApi;
import api.clients.LeaveApi;
import api.clients.PerformanceApi;
import api.clients.PimApi;
import api.clients.RecruitmentApi;
import api.clients.TimeApi;
import api.core.ApiSession;

/** The API of each module, as the administrator. The API tests check it; the UI tests prepare their data with it. */
public interface Clients {
    default ApiSession admin() {
        return ApiSession.admin();
    }

    default PimApi pim() {
        return new PimApi(admin());
    }

    default AdminApi administration() {
        return new AdminApi(admin());
    }

    default LeaveApi leave() {
        return new LeaveApi(admin());
    }

    default TimeApi time() {
        return new TimeApi(admin());
    }

    default RecruitmentApi recruitment() {
        return new RecruitmentApi(admin());
    }

    default PerformanceApi performance() {
        return new PerformanceApi(admin());
    }

    default ClaimApi claim() {
        return new ClaimApi(admin());
    }

    default BuzzApi buzz() {
        return new BuzzApi(admin());
    }

    default GeneralApi general() {
        return new GeneralApi(admin());
    }
}
