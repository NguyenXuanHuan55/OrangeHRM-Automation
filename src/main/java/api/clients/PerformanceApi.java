package api.clients;

import api.core.ApiSession;
import api.core.Resource;

/** KPIs, reviews, evaluations and trackers. */
public class PerformanceApi {
    private final ApiSession session;

    public PerformanceApi(ApiSession session) {
        this.session = session;
    }

    public Resource kpis() {
        return new Resource(session, "performance/kpis");
    }

    public Resource manageReviews() {
        return new Resource(session, "performance/manage/reviews");
    }

    public Resource myReviews() {
        return new Resource(session, "performance/reviews");
    }

    public Resource employeeReviews() {
        return new Resource(session, "performance/employees/reviews");
    }

    public Resource reviewKpis(Object reviewId) {
        return new Resource(session, "performance/reviews/{reviewId}/kpis", reviewId);
    }

    public Resource allowedActions(Object reviewId) {
        return new Resource(session, "performance/reviews/{reviewId}/actions/allowed", reviewId);
    }

    public Resource selfEvaluation(Object reviewId) {
        return new Resource(session, "performance/reviews/{reviewId}/evaluation/employee", reviewId);
    }

    public Resource supervisorEvaluation(Object reviewId) {
        return new Resource(session, "performance/reviews/{reviewId}/evaluation/supervisor", reviewId);
    }

    public Resource finalEvaluation(Object reviewId) {
        return new Resource(session, "performance/reviews/{reviewId}/evaluation/final", reviewId);
    }

    public Resource supervisors() {
        return new Resource(session, "performance/supervisors");
    }

    public Resource configTrackers() {
        return new Resource(session, "performance/config/trackers");
    }

    public Resource myTrackers() {
        return new Resource(session, "performance/trackers");
    }

    public Resource trackerReviewers() {
        return new Resource(session, "performance/trackers/reviewers");
    }

    public Resource employeeTrackers() {
        return new Resource(session, "performance/employees/trackers");
    }

    public Resource trackerLogs(Object trackerId) {
        return new Resource(session, "performance/trackers/{trackerId}/logs", trackerId);
    }
}
