package com.grc.platform.org;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class BusinessUnitDto {

    private BusinessUnitDto() {}

    public record Request(
            UUID parentId,
            @NotBlank @Size(max = 50) String code,
            @NotBlank @Size(max = 300) String nameAr,
            @NotBlank @Size(max = 300) String nameEn,
            @NotNull DefenceLine defenceLine) {}

    public record Response(UUID id, UUID parentId, String code, String nameAr, String nameEn,
                           DefenceLine defenceLine, long version) {

        static Response of(BusinessUnit u) {
            return new Response(u.getId(), u.getParentId(), u.getCode(), u.getNameAr(), u.getNameEn(),
                    u.getDefenceLine(), u.getVersion());
        }
    }
}
