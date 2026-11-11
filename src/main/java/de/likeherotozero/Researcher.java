package de.likeherotozero;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="researcher_account")
public class Researcher {
 @Id private String username;
 @Column(nullable=false) private String passwordHash;
 public Researcher() {}
 public String getUsername() { return username; }
 public void setUsername(String value) { this.username=value; }
 public String getPasswordHash() { return passwordHash; }
 public void setPasswordHash(String value) { this.passwordHash=value; }
}
