package api.clients;

import api.core.ApiSession;
import api.core.Resource;

/** Posts, shares, comments and likes. */
public class BuzzApi {
    private final ApiSession session;

    public BuzzApi(ApiSession session) {
        this.session = session;
    }

    public Resource feed() {
        return new Resource(session, "buzz/feed");
    }

    public Resource posts() {
        return new Resource(session, "buzz/posts");
    }

    public Resource sharesOfPost(Object postId) {
        return new Resource(session, "buzz/posts/{postId}/shares", postId);
    }

    public Resource shares() {
        return new Resource(session, "buzz/shares");
    }

    public Resource comments(Object shareId) {
        return new Resource(session, "buzz/shares/{shareId}/comments", shareId);
    }

    public Resource likes(Object shareId) {
        return new Resource(session, "buzz/shares/{shareId}/likes", shareId);
    }

    public Resource commentLikes(Object commentId) {
        return new Resource(session, "buzz/comments/{commentId}/likes", commentId);
    }

    public Resource videoLinkCheck() {
        return new Resource(session, "buzz/validation/links");
    }

    public Resource anniversaries() {
        return new Resource(session, "buzz/anniversaries");
    }
}
