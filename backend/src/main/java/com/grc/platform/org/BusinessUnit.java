package com.grc.platform.org;

import com.grc.platform.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "business_unit")
public class BusinessUnit extends BaseEntity {

    @Column(name = "parent_id")
    private UUID parentId;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(name = "name_ar", nullable = false, length = 300)
    private String nameAr;

    @Column(name = "name_en", nullable = false, length = 300)
    private String nameEn;

    @Enumerated(EnumType.STRING)
    @Column(name = "defence_line", nullable = false, length = 10)
    private DefenceLine defenceLine;

    protected BusinessUnit() {}

    public BusinessUnit(UUID parentId, String code, String nameAr, String nameEn, DefenceLine defenceLine) {
        update(parentId, code, nameAr, nameEn, defenceLine);
    }

    public void update(UUID parentId, String code, String nameAr, String nameEn, DefenceLine defenceLine) {
        this.parentId = parentId;
        this.code = code;
        this.nameAr = nameAr;
        this.nameEn = nameEn;
        this.defenceLine = defenceLine;
    }

    public UUID getParentId() { return parentId; }
    public String getCode() { return code; }
    public String getNameAr() { return nameAr; }
    public String getNameEn() { return nameEn; }
    public DefenceLine getDefenceLine() { return defenceLine; }
}
