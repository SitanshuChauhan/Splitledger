package com.splitledger.user;

/** The JSON we send back. We never return the entity itself: we choose exactly what leaves the server. */
public record UserResponse(Long id, String name, String email) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
