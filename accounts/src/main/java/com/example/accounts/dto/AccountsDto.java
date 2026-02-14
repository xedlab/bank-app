package com.example.accounts.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(
  name = "Accounts",
  description = "Schema to hold Account information"
)
public class AccountsDto {

  @Schema(description = "Account Number of KaerBank account", example = "3454433243")
  @NotBlank(message = "Account number can not be a null or empty")
  @Pattern(regexp = "(^|[0-9]{10})", message = "Mobile number must be 10 digits")
  private Long accountNumber;

  @Schema(description = "Account type of KaerBank account", example = "Savings")
  @NotBlank(message = "AccountType can not be a null or empty")
  private String accountType;

  @Schema(description = "KaerBank branch address", example = "123 NewYork")
  @NotBlank(message = "BranchAddress can not be a null or empty")
  private String branchAddress;

}
