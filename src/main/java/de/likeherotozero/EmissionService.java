package de.likeherotozero;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.Objects;
@Service
public class EmissionService {
 private final EmissionRepository emissions; private final CountryRepository countries;
 public EmissionService(EmissionRepository e,CountryRepository c){emissions=e;countries=c;}
 @Transactional
 public void save(Long id,EmissionForm f,String username){
  if(f.getYear()>Year.now().getValue()) throw new IllegalArgumentException("Das Bezugsjahr darf nicht in der Zukunft liegen.");
  Country c=countries.findById(f.getCountryCode()).orElseThrow(()->new IllegalArgumentException("Unbekanntes Land."));
  Emission e=id==null?new Emission():emissions.findById(id).orElseThrow(()->new IllegalArgumentException("Datensatz nicht gefunden."));
  if(id!=null && !Objects.equals(f.getVersion(),e.getVersion())) throw new IllegalArgumentException("Der Datensatz wurde inzwischen geändert. Bitte neu öffnen.");
  boolean changed=id==null || !e.getCountry().getCode().equals(c.getCode()) || !e.getYear().equals(f.getYear());
  if(changed && emissions.existsByCountryCodeAndYear(c.getCode(),f.getYear())) throw new IllegalArgumentException("Für dieses Land und Jahr existiert bereits ein Wert. Bitte diesen bearbeiten.");
  e.setCountry(c);e.setYear(f.getYear());e.setValue(f.getValue());e.setSource(f.getSource().trim());e.setUpdatedBy(username);e.setUpdatedAt(Instant.now());
  emissions.saveAndFlush(e);
 }
}
