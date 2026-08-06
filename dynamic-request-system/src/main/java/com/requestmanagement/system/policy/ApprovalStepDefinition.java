package com.requestmanagement.system.policy;

import com.requestmanagement.system.entity.enums.RoleName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApprovalStepDefinition {
    private RoleName role;
}
