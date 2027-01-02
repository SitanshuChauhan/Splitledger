package com.splitledger.group;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * Who is calling? Until Block 6 adds login, the caller says who they are in the X-User-Id header.
 * (Anyone could pretend to be anyone - that is exactly the problem Block 6 fixes.)
 */
@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse create(@RequestHeader("X-User-Id") Long userId,
                                @Valid @RequestBody CreateGroupRequest request) {
        return groupService.create(userId, request);
    }

    @GetMapping
    public List<GroupSummaryResponse> myGroups(@RequestHeader("X-User-Id") Long userId) {
        return groupService.myGroups(userId);
    }

    @GetMapping("/{groupId}")
    public GroupResponse get(@RequestHeader("X-User-Id") Long userId, @PathVariable("groupId") Long groupId) {
        return groupService.get(groupId, userId);
    }

    @PostMapping("/join")
    public GroupResponse join(@RequestHeader("X-User-Id") Long userId,
                              @Valid @RequestBody JoinGroupRequest request) {
        return groupService.join(userId, request);
    }
}
