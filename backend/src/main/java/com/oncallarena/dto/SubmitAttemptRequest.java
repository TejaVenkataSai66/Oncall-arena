package com.oncallarena.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SubmitAttemptRequest(
        @NotNull Long causeOptionId,
        @NotNull Long fixOptionId,
        @NotNull @Size(max = 3) List<Long> clueIds,
        @NotBlank String explanation
) {}