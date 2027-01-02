package com.splitledger.group;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.splitledger.common.exception.ConflictException;
import com.splitledger.common.exception.ForbiddenException;
import com.splitledger.common.exception.NotFoundException;
import com.splitledger.user.User;
import com.splitledger.user.UserRepository;

/**
 * Business logic for groups. The controller handles HTTP; this class handles the rules.
 * @Transactional: every database call inside one method succeeds or fails together.
 */
@Service
public class GroupService {

    private final ExpenseGroupRepository groups;
    private final GroupMemberRepository members;
    private final UserRepository users;
    private final InviteCodeGenerator inviteCodes;
    private final Clock clock;

    public GroupService(ExpenseGroupRepository groups, GroupMemberRepository members, UserRepository users,
                        InviteCodeGenerator inviteCodes, Clock clock) {
        this.groups = groups;
        this.members = members;
        this.users = users;
        this.inviteCodes = inviteCodes;
        this.clock = clock;
    }

    @Transactional
    public GroupResponse create(Long userId, CreateGroupRequest request) {
        User creator = findUser(userId);
        String code;
        do {
            code = inviteCodes.newCode();
        } while (groups.findByInviteCode(code).isPresent());   // practically never repeats, but be safe

        Instant now = Instant.now(clock);
        ExpenseGroup group = groups.save(new ExpenseGroup(request.name().trim(), code, creator, now));
        members.save(new GroupMember(group, creator, now));    // the creator is the first member
        return toResponse(group);
    }

    @Transactional
    public GroupResponse join(Long userId, JoinGroupRequest request) {
        User user = findUser(userId);
        String code = request.inviteCode().trim().toUpperCase(Locale.ROOT);
        ExpenseGroup group = groups.findByInviteCode(code)
                .orElseThrow(() -> new NotFoundException("No group has invite code " + code));
        if (members.existsByGroupIdAndUserId(group.getId(), userId)) {
            throw new ConflictException("You are already a member of this group");
        }
        members.save(new GroupMember(group, user, Instant.now(clock)));
        return toResponse(group);
    }

    @Transactional(readOnly = true)
    public List<GroupSummaryResponse> myGroups(Long userId) {
        return members.findGroupsOfUser(userId).stream()
                .map(group -> new GroupSummaryResponse(group.getId(), group.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public GroupResponse get(Long groupId, Long userId) {
        return toResponse(requireMember(groupId, userId));
    }

    /**
     * The group-level permission check used by every group feature:
     * 404 if the group doesn't exist, 403 if the caller isn't a member.
     */
    @Transactional(readOnly = true)
    public ExpenseGroup requireMember(Long groupId, Long userId) {
        ExpenseGroup group = groups.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group " + groupId + " not found"));
        if (!members.existsByGroupIdAndUserId(groupId, userId)) {
            throw new ForbiddenException("You are not a member of this group");
        }
        return group;
    }

    private User findUser(Long userId) {
        return users.findById(userId).orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
    }

    private GroupResponse toResponse(ExpenseGroup group) {
        List<MemberResponse> memberList = members.findMembersOfGroup(group.getId()).stream()
                .map(member -> new MemberResponse(member.getUser().getId(), member.getUser().getName()))
                .toList();
        return new GroupResponse(group.getId(), group.getName(), group.getInviteCode(), memberList);
    }
}
