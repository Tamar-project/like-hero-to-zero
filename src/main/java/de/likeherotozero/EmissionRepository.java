package de.likeherotozero;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface EmissionRepository extends JpaRepository<Emission,Long> {
 Optional<Emission> findFirstByCountryCodeOrderByYearDesc(String code);
 List<Emission> findByCountryCodeOrderByYearDesc(String code);
 boolean existsByCountryCodeAndYear(String code,Integer year);
}
