package com.splitledger.group;

import java.util.List;

public record GroupResponse(Long id, String name, String inviteCode, List<MemberResponse> members) {
}
