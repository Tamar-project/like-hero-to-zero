package de.likeherotozero;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"country_code","observation_year"}))
public class Emission {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="country_code",nullable=false) private Country country;
 @Column(name="observation_year",nullable=false) private Integer year;
 @Column(name="co2_mt",nullable=false,precision=18,scale=3) private BigDecimal value;
 @Column(nullable=false,length=500) private String source;
 @Column(nullable=false) private String updatedBy;
 @Column(nullable=false) private Instant updatedAt;
 @Version private Long version;
 public Emission() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public Country getCountry() { return country; }
 public void setCountry(Country value) { this.country=value; }
 public Integer getYear() { return year; }
 public void setYear(Integer value) { this.year=value; }
 public BigDecimal getValue() { return value; }
 public void setValue(BigDecimal value) { this.value=value; }
 public String getSource() { return source; }
 public void setSource(String value) { this.source=value; }
 public String getUpdatedBy() { return updatedBy; }
 public void setUpdatedBy(String value) { this.updatedBy=value; }
 public Instant getUpdatedAt() { return updatedAt; }
 public void setUpdatedAt(Instant value) { this.updatedAt=value; }
 public Long getVersion() { return version; }
 public void setVersion(Long value) { this.version=value; }
}
