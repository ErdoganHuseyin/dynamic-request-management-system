package com.requestmanagement.system.dto.request;

import com.requestmanagement.system.entity.enums.ItemType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EquipmentRequestCreateDto  {
    private ItemType itemType;
    private String reason;

}
