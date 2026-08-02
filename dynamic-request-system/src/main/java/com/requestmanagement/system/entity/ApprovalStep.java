package com.requestmanagement.system.entity;

import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "approval_steps")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApprovalStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_approver_id")
    private AppUser assignedApprover;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "request_id",nullable = false)
    private Request request;

    @Enumerated(EnumType.STRING)
    @Column(name = "required_role", nullable = false, length = 30)
    private RoleName requiredRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    @Builder.Default
    private ApprovalStepStatus status = ApprovalStepStatus.PENDING;


    @Column(name ="sequence_no", nullable = false)
    private Integer sequence;

    @Column(length = 1000)
    private String comment;


    @CreationTimestamp
    @Column(name = "created_at",updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "acted_at")
    private LocalDateTime actedAt;

    @Version
    private Long version;

}
