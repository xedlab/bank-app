package com.example.accounts.controller;

import com.example.accounts.constats.AccountsConstants;
import com.example.accounts.dto.CustomerDto;
import com.example.accounts.dto.ErrorResponseDto;
import com.example.accounts.dto.ResponseDto;
import com.example.accounts.properties.AccountsContactInfoProperties;
import com.example.accounts.service.AccountsService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;

@Tag(name = "CRUD REST APIs for Accounts in KaerBank",
  description = "CRUD REST APIs for Accounts in Bank to CREATE, READ, UPDATE and DELETE account details")
@Validated
@RestController
@RequestMapping(value = "/api/", produces = {MediaType.APPLICATION_JSON_VALUE})
@RequiredArgsConstructor
public class AccountsController {

  @Value("${build.version}")
  private String buildVersion;

  private final Environment environment;
  private final AccountsContactInfoProperties accountsContactInfoProperties;
  private final AccountsService accountsService;

  @Operation(
    summary = "Create Account REST API",
    description = "REST API to create new Customer &  Account inside KaerBank")
  @ApiResponses({
    @ApiResponse(
      responseCode = "201",
      description = "HTTP Status CREATED"),
    @ApiResponse(
      responseCode = "500",
      description = "HTTP Status Internal Server Error",
      content = @Content(
        schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  @PostMapping("/create")
  public ResponseEntity<ResponseDto> createAccount(@Valid @RequestBody CustomerDto customerDto) {
    accountsService.createAccount(customerDto);
    return ResponseEntity.status(CREATED)
      .body(new ResponseDto(AccountsConstants.STATUS_201, AccountsConstants.MESSAGE_201));
  }

  @Operation(
    summary = "Fetch Account Details REST API",
    description = "REST API to fetch Customer &  Account details based on a mobile number")
  @ApiResponses({
    @ApiResponse(
      responseCode = "200",
      description = "HTTP Status OK"),
    @ApiResponse(
      responseCode = "500",
      description = "HTTP Status Internal Server Error",
      content = @Content(
        schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  @GetMapping("/fetch")
  public ResponseEntity<CustomerDto> fetchAccountDetails(
    @Pattern(regexp = "(^|[0-9]{10})", message = "Mobile number must be 10 digits")
    @RequestParam String mobileNumber) {
    CustomerDto account = accountsService.fetchAccount(mobileNumber);
    return ResponseEntity.ok().body(account);
  }

  @Operation(
    summary = "Update Account Details REST API",
    description = "REST API to update Customer &  Account details based on a account number"
  )
  @ApiResponses({
    @ApiResponse(
      responseCode = "200",
      description = "HTTP Status OK"),
    @ApiResponse(
      responseCode = "417",
      description = "Expectation Failed"
    ),
    @ApiResponse(
      responseCode = "500",
      description = "HTTP Status Internal Server Error",
      content = @Content(
        schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  @PutMapping("/update")
  public ResponseEntity<ResponseDto> updateAccountDetails(@Valid @RequestBody CustomerDto customerDto) {
    boolean isUpdated = accountsService.updateAccount(customerDto);
    if (isUpdated) {
      return ResponseEntity.ok()
        .body(new ResponseDto(AccountsConstants.STATUS_200, AccountsConstants.MESSAGE_200));
    } else {
      return ResponseEntity.internalServerError()
        .body(new ResponseDto(AccountsConstants.STATUS_417, AccountsConstants.MESSAGE_417_UPDATE));
    }
  }

  @Operation(
    summary = "Delete Account & Customer Details REST API",
    description = "REST API to delete Customer &  Account details based on a mobile number")
  @ApiResponses({
    @ApiResponse(
      responseCode = "200",
      description = "HTTP Status OK"),
    @ApiResponse(
      responseCode = "417",
      description = "Expectation Failed"),
    @ApiResponse(
      responseCode = "500",
      description = "HTTP Status Internal Server Error",
      content = @Content(
        schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  @DeleteMapping("/delete")
  public ResponseEntity<ResponseDto> deleteAccountDetails(
    @Pattern(regexp = "(^|[0-9]{10})", message = "Mobile number must be 10 digits")
    @RequestParam String mobileNumber) {
    boolean isDeleted = accountsService.deleteAccount(mobileNumber);
    if (isDeleted) {
      return ResponseEntity.ok()
        .body(new ResponseDto(AccountsConstants.STATUS_200, AccountsConstants.MESSAGE_200));
    } else {
      return ResponseEntity.internalServerError()
        .body(new ResponseDto(AccountsConstants.STATUS_417, AccountsConstants.MESSAGE_417_DELETE));
    }
  }

  @Operation(
    summary = "Get Build information",
    description = "Get build information about accounts microservice")
  @ApiResponses({
    @ApiResponse(
      responseCode = "200",
      description = "HTTP Status OK"),
    @ApiResponse(
      responseCode = "500",
      description = "HTTP Status Internal Server Error",
      content = @Content(
        schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  @GetMapping("build-info")
  public ResponseEntity<String> getBuildInfo() {
    return ResponseEntity.ok().body(buildVersion);
  }

  @Operation(
    summary = "Get Java version",
    description = "Get Java versions details that is installed into accounts microservice")
  @ApiResponses({
    @ApiResponse(
      responseCode = "200",
      description = "HTTP Status OK"),
    @ApiResponse(
      responseCode = "500",
      description = "HTTP Status Internal Server Error",
      content = @Content(
        schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  @GetMapping("java-version")
  public ResponseEntity<String> getJavaVersion() {
    return ResponseEntity.ok().body(environment.getProperty("JAVA_HOME"));
  }

  @Operation(
    summary = "Get Contact Info",
    description = "Contact Info details that can be reached out in case of any issues")
  @ApiResponses({
    @ApiResponse(
      responseCode = "200",
      description = "HTTP Status OK"),
    @ApiResponse(
      responseCode = "500",
      description = "HTTP Status Internal Server Error",
      content = @Content(
        schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  @GetMapping("contact-info")
  public ResponseEntity<AccountsContactInfoProperties> getContactInfo() {
    return ResponseEntity.ok().body(accountsContactInfoProperties);
  }

}
