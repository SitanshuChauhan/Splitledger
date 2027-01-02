package com.splitledger.group;

import jakarta.validation.constraints.NotBlank;

public record JoinGroupRequest(@NotBlank String inviteCode) {
}
