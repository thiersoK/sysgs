package cd.elshaddai.sysgs.user.mappers;

import cd.elshaddai.sysgs.user.dtos.responses.PermissionResponse;
import cd.elshaddai.sysgs.user.entities.Permission;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PermissionMapper {

    public PermissionResponse toResponse(Permission permission) {
        if (permission == null) {
            return null;
        }
        return PermissionResponse.builder()
                .id(permission.getId())
                .code(permission.getCode())
                .description(permission.getDescription())
                .module(permission.getModule())
                .build();
    }

    public List<PermissionResponse> toResponseList(List<Permission> permissions) {
        if (permissions == null) {
            return Collections.emptyList();
        }
        return permissions.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}