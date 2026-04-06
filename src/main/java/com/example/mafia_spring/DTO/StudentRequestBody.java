package com.example.mafia_spring.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentRequestBody {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Branch is required")
    private String branch;
}
