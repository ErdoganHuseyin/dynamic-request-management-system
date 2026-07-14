package com.requestmanagement.system.entity;

import com.requestmanagement.system.entity.enums.ApprovalAction;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "request_approvals")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RequestApproval {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "approver_id",nullable = false)
    private User approver;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "request_id",nullable = false)
    private Request request;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private ApprovalAction action;


    @Column(name ="sequence_no", nullable = false)
    private Integer sequence;

    @Column(length = 1000)
    private String comment;


    @CreationTimestamp
    @Column(name = "created_at",updatable = false)
    private LocalDateTime createdAt;

}
