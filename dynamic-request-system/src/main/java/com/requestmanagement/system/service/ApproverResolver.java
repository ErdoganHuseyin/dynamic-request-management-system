package com.requestmanagement.system.service;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.exception.UserNotFoundException;
import com.requestmanagement.system.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Set;


@Component
@RequiredArgsConstructor
public class ApproverResolver {

    private final AppUserRepository appUserRepository;

    public AppUser resolveApprover(AppUser requester, RoleName requiredRole) {
        if (requiredRole == RoleName.MANAGER) {
            return resolveDepartmentManager(requester);
        }
        return resolveCompanyScopedApprover(requester, requiredRole);
    }

    private AppUser resolveDepartmentManager(AppUser requester) {
        if (requester.getDepartment() == null || requester.getDepartment().getManager() == null) {
            throw new UserNotFoundException(
                    "Kullanıcının bağlı olduğu departman veya departman yöneticisi bulunamadı");
        }
        AppUser manager = requester.getDepartment().getManager();
        validateCandidate(manager, requester, "Yönetici aktif değil veya talep sahibi ile aynı kişi");
        return manager;
    }

    private AppUser resolveCompanyScopedApprover(AppUser requester, RoleName role) {

        Long requesterCompanyId = requester.getDepartment() != null
                && requester.getDepartment().getCompany() != null
                ? requester.getDepartment().getCompany().getId()
                : null;

        List<AppUser> candidates = appUserRepository.findByRolesName(role);

        return candidates.stream()
                .filter(c -> isActive(c))
                .filter(c -> isNotRequester(c, requester))
                .filter(c -> isInSameCompany(c, requesterCompanyId))

                .min(Comparator
                        .comparing((AppUser c) -> !isInSameDepartment(c, requester))
                        .thenComparing(AppUser::getId))
                .orElseThrow(() -> new UserNotFoundException(
                        role + " rolüne sahip uygun, aktif ve aynı şirket kapsamında bir onaycı bulunamadı"));
    }



    private boolean isActive(AppUser c) {
        return Boolean.TRUE.equals(c.getActive());
    }

    private boolean isNotRequester(AppUser c, AppUser requester) {
        return !c.getId().equals(requester.getId());
    }

    private boolean isInSameCompany(AppUser c, Long requesterCompanyId) {
        if (requesterCompanyId == null) return true;
        return c.getDepartment() != null
                && c.getDepartment().getCompany() != null
                && requesterCompanyId.equals(c.getDepartment().getCompany().getId());
    }

    private boolean isInSameDepartment(AppUser c, AppUser requester) {
        if (requester.getDepartment() == null) return false;
        return c.getDepartment() != null
                && requester.getDepartment().getId().equals(c.getDepartment().getId());
    }

    private void validateCandidate(AppUser candidate, AppUser requester, String message) {
        if (!isActive(candidate) || !isNotRequester(candidate, requester)) {
            throw new UserNotFoundException(message);
        }
    }


    @SuppressWarnings("unused")
    private static final Set<RoleName> SCOPED_ROLES = Set.of(
            RoleName.HR_SPECIALIST, RoleName.FINANCE_APPROVER, RoleName.IT_ADMIN);
}
