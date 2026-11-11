package de.likeherotozero;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public class EmissionForm {
 @NotBlank private String countryCode;
 @NotNull @Min(1750) private Integer year;
 @NotNull @DecimalMin("0.0") @Digits(integer=15,fraction=3) private BigDecimal value;
 @NotBlank @Size(max=500) private String source;
 private Long version;
 public String getCountryCode(){return countryCode;} public void setCountryCode(String v){countryCode=v;}
 public Integer getYear(){return year;} public void setYear(Integer v){year=v;}
 public BigDecimal getValue(){return value;} public void setValue(BigDecimal v){value=v;}
 public String getSource(){return source;} public void setSource(String v){source=v;}
 public Long getVersion(){return version;} public void setVersion(Long v){version=v;}
}
