package com.requestmanagement.system.service;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.Company;
import com.requestmanagement.system.entity.Department;
import com.requestmanagement.system.entity.Role;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.exception.UserNotFoundException;
import com.requestmanagement.system.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApproverResolverScopeTest {

    @Mock private AppUserRepository appUserRepository;;

    @InjectMocks private ApproverResolver approverResolver;

    private Company acme;
    private Company otherCo;
    private Department requesterDept;
    private Department otherDept;
    private AppUser requester;

    @BeforeEach
    void setUp() {
        acme = new Company(); acme.setId(1L); acme.setName("Acme");
        otherCo = new Company(); otherCo.setId(2L); otherCo.setName("Other");

        requesterDept = new Department(); requesterDept.setId(10L); requesterDept.setName("Eng"); requesterDept.setCompany(acme);
        otherDept = new Department();     otherDept.setId(20L);     otherDept.setName("Sales"); otherDept.setCompany(otherCo);

        requester = new AppUser();
        requester.setId(1L);
        requester.setActive(true);
        requester.setDepartment(requesterDept);
    }

    @Test
    void resolveApprover_shouldPreferSameDepartment_whenMultipleCandidatesExist() {
        AppUser sameDept = hr(3L, requesterDept, true);
        AppUser otherDeptHr = hr(5L, otherDept, true);

        when(appUserRepository.findByRolesName(RoleName.HR_SPECIALIST))
                .thenReturn(List.of(otherDeptHr, sameDept));

        AppUser result = approverResolver.resolveApprover(requester, RoleName.HR_SPECIALIST);
        assertEquals(3L, result.getId(), "Aynı departmandaki HR tercih edilmeli");
    }

    @Test
    void resolveApprover_shouldFilterOutDifferentCompany() {
        AppUser otherCompanyHr = hr(7L, otherDept, true);
        when(appUserRepository.findByRolesName(RoleName.HR_SPECIALIST))
                .thenReturn(List.of(otherCompanyHr));

        assertThrows(UserNotFoundException.class,
                () -> approverResolver.resolveApprover(requester, RoleName.HR_SPECIALIST));
    }

    @Test
    void resolveApprover_shouldFilterOutInactiveCandidate() {
        AppUser inactive = hr(7L, requesterDept, false);
        when(appUserRepository.findByRolesName(RoleName.HR_SPECIALIST))
                .thenReturn(List.of(inactive));

        assertThrows(UserNotFoundException.class,
                () -> approverResolver.resolveApprover(requester, RoleName.HR_SPECIALIST));
    }

    @Test
    void resolveApprover_shouldFilterOutRequester_evenIfHasRole() {
        AppUser requesterAsHr = hr(requester.getId(), requesterDept, true);
        when(appUserRepository.findByRolesName(RoleName.HR_SPECIALIST))
                .thenReturn(List.of(requesterAsHr));

        assertThrows(UserNotFoundException.class,
                () -> approverResolver.resolveApprover(requester, RoleName.HR_SPECIALIST));
    }

    @Test
    void resolveApprover_shouldBeDeterministic_whenNoSameDeptCandidate() {
        AppUser hr1 = hr(11L, otherDept, true);
        AppUser hr2 = hr(7L,  requesterDept, true);
        when(appUserRepository.findByRolesName(RoleName.HR_SPECIALIST))
                .thenReturn(List.of(hr1, hr2));


        AppUser result = approverResolver.resolveApprover(requester, RoleName.HR_SPECIALIST);
        assertEquals(7L, result.getId());
    }


    private AppUser hr(Long id, Department dept, boolean active) {
        AppUser u = new AppUser();
        u.setId(id);
        u.setActive(active);
        u.setDepartment(dept);
        Role role = new Role();
        role.setName(RoleName.HR_SPECIALIST);
        u.setRoles(new HashSet<>(List.of(role)));
        return u;
    }
}
