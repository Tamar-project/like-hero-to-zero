package de.likeherotozero;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity

public class Country {
 @Id @Column(length=3) private String code;
 @Column(nullable=false) private String name;
 public Country() {}
 public String getCode() { return code; }
 public void setCode(String value) { this.code=value; }
 public String getName() { return name; }
 public void setName(String value) { this.name=value; }
}
