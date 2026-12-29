package cd.elshaddai.sysgs.user.services;

import cd.elshaddai.sysgs.user.dtos.requests.RoleCreateRequest;
import cd.elshaddai.sysgs.user.dtos.requests.RoleUpdateRequest;
import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;

import java.util.List;
import java.util.UUID;

public interface RoleService {
    RoleResponse createRole(RoleCreateRequest request);
    RoleResponse updateRole(UUID id, RoleUpdateRequest request);
    RoleResponse getRoleById(UUID id);
    List<RoleResponse> getAllRoles();
    void deleteRole(UUID id);
}