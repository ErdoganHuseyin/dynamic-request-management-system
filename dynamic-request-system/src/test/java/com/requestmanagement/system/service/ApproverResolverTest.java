package com.requestmanagement.system.service;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.exception.UserNotFoundException;
import com.requestmanagement.system.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class ApproverResolverTest {
    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private ApproverResolver approverResolver;

    private AppUser requesterUser;
    private AppUser managerUser;

    @BeforeEach
    void setUp() {
        requesterUser = new AppUser();
        requesterUser.setId(1L);

        managerUser = new AppUser();
        managerUser.setId(2L);
    }


    @Test
    void resolveApprover_shouldReturnApprover_whenValidUserExistsForRole() {
        when(appUserRepository.findByRolesName(RoleName.MANAGER))
                .thenReturn(List.of(managerUser));

        AppUser result = approverResolver.resolveApprover(requesterUser, RoleName.MANAGER);

        assertNotNull(result);
        assertEquals(2L, result.getId());
        verify(appUserRepository).findByRolesName(RoleName.MANAGER);
    }
    @Test
    void resolveApprover_shouldFilterOutRequester_whenRequesterHasTheSameRole() {
        AppUser requesterWithRole = new AppUser();
        requesterWithRole.setId(1L);

        when(appUserRepository.findByRolesName(RoleName.MANAGER))
                .thenReturn(List.of(requesterWithRole, managerUser));

        AppUser result = approverResolver.resolveApprover(requesterUser, RoleName.MANAGER);

        assertNotNull(result);
        assertEquals(2L, result.getId());
    }

    @Test
    void resolveApprover_shouldThrowUserNotFoundException_whenNoUserFoundForRole() {
        when(appUserRepository.findByRolesName(RoleName.MANAGER))
                .thenReturn(List.of());

        assertThrows(UserNotFoundException.class, () -> {
            approverResolver.resolveApprover(requesterUser, RoleName.MANAGER);
        });
    }
}