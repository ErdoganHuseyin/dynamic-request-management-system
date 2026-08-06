    package com.requestmanagement.system.service;

    import com.requestmanagement.system.entity.AppUser;
    import com.requestmanagement.system.entity.Department;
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
        private Department department;

        @BeforeEach
        void setUp() {
            managerUser = new AppUser();
            managerUser.setId(2L);
            managerUser.setActive(true);

            department = new Department();
            department.setId(10L);
            department.setManager(managerUser);

            requesterUser = new AppUser();
            requesterUser.setId(1L);
            requesterUser.setActive(true);
            requesterUser.setDepartment(department);
        }

        @Test
        void resolveApprover_shouldReturnDepartmentManager_whenRoleIsManager() {
            AppUser result = approverResolver.resolveApprover(requesterUser, RoleName.MANAGER);
            assertNotNull(result);
            assertEquals(2L, result.getId());
        }

        @Test
        void resolveApprover_shouldThrowException_whenDepartmentHasNoManager() {
            requesterUser.getDepartment().setManager(null);

            UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {
                approverResolver.resolveApprover(requesterUser, RoleName.MANAGER);
            });
            assertTrue(exception.getMessage().contains("yöneticisi bulunamadı"));
        }

        @Test
        void resolveApprover_shouldReturnDeterministicApprover_whenRoleIsNotManager() {
            AppUser hr1 = new AppUser(); hr1.setId(5L); hr1.setActive(true);
            AppUser hr2 = new AppUser(); hr2.setId(3L); hr2.setActive(true);

            when(appUserRepository.findByRolesName(RoleName.HR_SPECIALIST))
                    .thenReturn(List.of(hr1, hr2));

            AppUser result = approverResolver.resolveApprover(requesterUser, RoleName.HR_SPECIALIST);

            assertNotNull(result);
            assertEquals(3L, result.getId());
            verify(appUserRepository).findByRolesName(RoleName.HR_SPECIALIST);
        }

        @Test
        void resolveApprover_shouldFilterOutRequester_whenResolvingByRole() {
            AppUser hrRequester = new AppUser(); hrRequester.setId(1L); hrRequester.setActive(true);
            AppUser hrOther = new AppUser(); hrOther.setId(4L); hrOther.setActive(true);

            when(appUserRepository.findByRolesName(RoleName.HR_SPECIALIST))
                    .thenReturn(List.of(hrRequester, hrOther));

            AppUser result = approverResolver.resolveApprover(requesterUser, RoleName.HR_SPECIALIST);

            assertNotNull(result);
            assertEquals(4L, result.getId());
        }

        @Test
        void resolveApprover_shouldThrowException_whenNoValidApproverFound() {
            when(appUserRepository.findByRolesName(RoleName.FINANCE_APPROVER))
                    .thenReturn(List.of());

            UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {
                approverResolver.resolveApprover(requesterUser, RoleName.FINANCE_APPROVER);
            });

            assertTrue(exception.getMessage().contains("bulunamadı"));
        }
    }