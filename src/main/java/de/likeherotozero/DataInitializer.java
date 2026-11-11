package de.likeherotozero;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.core.io.ClassPathResource;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.time.Instant;
@Component
public class DataInitializer implements CommandLineRunner {
 private final CountryRepository countries;private final EmissionRepository emissions;private final ResearcherRepository users;private final PasswordEncoder encoder;
 public DataInitializer(CountryRepository c,EmissionRepository e,ResearcherRepository u,PasswordEncoder p){countries=c;emissions=e;users=u;encoder=p;}
 @Override @Transactional public void run(String... args) throws Exception {
  if(!users.existsById("wissenschaft")){Researcher u=new Researcher();u.setUsername("wissenschaft");u.setPasswordHash(encoder.encode("Hero-Lokal-2026!"));users.save(u);}
  if(countries.count()>0) return;
  try(var reader=new BufferedReader(new InputStreamReader(new ClassPathResource("data/emissions.tsv").getInputStream(),StandardCharsets.UTF_8))){
   reader.readLine();String line;
   while((line=reader.readLine())!=null){String[] v=line.split("\t",-1);
    Country c=countries.findById(v[0]).orElseGet(()->{Country x=new Country();x.setCode(v[0]);x.setName(v[1]);return countries.save(x);});
    Emission e=new Emission();e.setCountry(c);e.setYear(Integer.valueOf(v[2]));e.setValue(new BigDecimal(v[3]));e.setSource("Global Carbon Budget / Our World in Data – CO₂-Datensatz");e.setUpdatedBy("Datenimport");e.setUpdatedAt(Instant.now());emissions.save(e);
   }
  }
 }
}
