package api.clients;

import api.core.ApiSession;
import api.core.Resource;

/** Vacancies, candidates, interviews and their files. */
public class RecruitmentApi {
    private final ApiSession session;

    public RecruitmentApi(ApiSession session) {
        this.session = session;
    }

    public Resource vacancies() {
        return new Resource(session, "recruitment/vacancies");
    }

    public Resource publicVacancies() {
        return new Resource(session, "recruitment/public/vacancies");
    }

    public Resource hiringManagers() {
        return new Resource(session, "recruitment/hiring-managers");
    }

    public Resource interviewers() {
        return new Resource(session, "recruitment/interviewers");
    }

    public Resource vacancyFiles(Object vacancyId) {
        return new Resource(session, "recruitment/vacancies/{vacancyId}/attachments", vacancyId);
    }

    public Resource addVacancyFile() {
        return new Resource(session, "recruitment/vacancy/attachments");
    }

    public Resource candidates() {
        return new Resource(session, "recruitment/candidates");
    }

    public Resource candidateStatuses() {
        return new Resource(session, "recruitment/candidates/statuses");
    }

    public Resource allowedActions(Object candidateId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/actions/allowed", candidateId);
    }

    public Resource shortlist(Object candidateId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/shortlist", candidateId);
    }

    public Resource reject(Object candidateId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/reject", candidateId);
    }

    public Resource hire(Object candidateId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/hire", candidateId);
    }

    public Resource offer(Object candidateId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/job/offer", candidateId);
    }

    public Resource declineOffer(Object candidateId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/job/decline", candidateId);
    }

    public Resource scheduleInterview(Object candidateId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/shedule-interview", candidateId);
    }

    public Resource interviews(Object candidateId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/interviews", candidateId);
    }

    public Resource passInterview(Object candidateId, Object interviewId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/interviews/{interviewId}/pass", candidateId, interviewId);
    }

    public Resource failInterview(Object candidateId, Object interviewId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/interviews/{interviewId}/fail", candidateId, interviewId);
    }

    public Resource history(Object candidateId) {
        return new Resource(session, "recruitment/candidates/{candidateId}/history", candidateId);
    }

    public Resource addCandidateFile() {
        return new Resource(session, "recruitment/candidate/attachments");
    }

    public Resource candidateFile(Object candidateId) {
        return new Resource(session, "recruitment/candidate/{candidateId}/attachment", candidateId);
    }

    public Resource interviewFiles(Object interviewId) {
        return new Resource(session, "recruitment/interviews/{interviewId}/attachments", interviewId);
    }
}
