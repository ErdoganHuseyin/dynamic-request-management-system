package com.requestmanagement.system.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RejectRequestDto {
    @NotBlank(message = "Red açıklaması boş bırakılamaz.")
    private String comment;
}
