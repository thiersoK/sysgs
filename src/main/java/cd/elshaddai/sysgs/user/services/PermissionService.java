package cd.elshaddai.sysgs.user.services;

import cd.elshaddai.sysgs.user.dtos.requests.PermissionCreateRequest;
import cd.elshaddai.sysgs.user.dtos.requests.PermissionUpdateRequest;
import cd.elshaddai.sysgs.user.dtos.responses.PermissionResponse;

import java.util.List;
import java.util.UUID;

public interface PermissionService {
    PermissionResponse createPermission(PermissionCreateRequest request);
    PermissionResponse updatePermission(UUID id, PermissionUpdateRequest request);
    PermissionResponse getPermissionById(UUID id);
    List<PermissionResponse> getAllPermissions();
    void deletePermission(UUID id);
}