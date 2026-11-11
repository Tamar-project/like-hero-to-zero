package de.likeherotozero;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:tests;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
@Transactional
class HeroTests {
 @Autowired MockMvc mvc; @Autowired EmissionRepository records; @Autowired EmissionService service; @Autowired ResearcherRepository users;
 @Test void publicLatestAndMissing() throws Exception {
  mvc.perform(get("/").param("country","DEU")).andExpect(status().isOk()).andExpect(model().attributeExists("latest"));
  assertThat(records.findFirstByCountryCodeOrderByYearDesc("DEU").orElseThrow().getYear()).isEqualTo(2024);
  mvc.perform(get("/").param("country","INVALID")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("keine Emissionsdaten")));
 }
 @Test void protectedAndLogin() throws Exception {
  mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
  mvc.perform(formLogin().user("wissenschaft").password("Hero-Lokal-2026!")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin"));
  mvc.perform(formLogin().user("wissenschaft").password("wrong")).andExpect(redirectedUrl("/login?error"));
  assertThat(users.findById("wissenschaft").orElseThrow().getPasswordHash()).doesNotContain("Hero-Lokal");
 }
 @Test @WithMockUser(roles="SCIENTIST") void viewsAndCsrf() throws Exception {
  mvc.perform(get("/admin")).andExpect(status().isOk());
  mvc.perform(get("/admin/new")).andExpect(status().isOk());
  Long id=records.findFirstByCountryCodeOrderByYearDesc("DEU").orElseThrow().getId();
  mvc.perform(get("/admin/edit/"+id)).andExpect(status().isOk());
  mvc.perform(post("/admin/new")).andExpect(status().isForbidden());
 }
 @Test @WithMockUser(roles="SCIENTIST") void validationAndSuccessfulSave() throws Exception {
  mvc.perform(post("/admin/new").with(csrf()).param("countryCode","DEU").param("year","2025").param("value","-1").param("source","Test"))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form","value"));
  mvc.perform(post("/admin/new").with(csrf()).param("countryCode","DEU").param("year","2025").param("value","123.456").param("source","Fiktiver Integrationstest"))
   .andExpect(status().is3xxRedirection());
  assertThat(records.findFirstByCountryCodeOrderByYearDesc("DEU").orElseThrow().getValue()).isEqualByComparingTo("123.456");
 }
 private EmissionForm form(int year){EmissionForm f=new EmissionForm();f.setCountryCode("DEU");f.setYear(year);f.setValue(new BigDecimal("123.456"));f.setSource("Fiktiver Integrationstest");return f;}
 @Test void duplicateAndFutureRejected(){
  assertThatThrownBy(()->service.save(null,form(2024),"test")).isInstanceOf(IllegalArgumentException.class);
  assertThatThrownBy(()->service.save(null,form(2999),"test")).isInstanceOf(IllegalArgumentException.class);
 }
 @Test void correctionAndStaleVersion(){
  Emission e=records.findFirstByCountryCodeOrderByYearDesc("DEU").orElseThrow();EmissionForm f=form(2024);f.setVersion(e.getVersion());
  service.save(e.getId(),f,"test");
  assertThat(records.findById(e.getId()).orElseThrow().getValue()).isEqualByComparingTo("123.456");
  assertThatThrownBy(()->service.save(e.getId(),f,"test")).isInstanceOf(IllegalArgumentException.class);
 }
}
