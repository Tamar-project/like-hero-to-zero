package de.likeherotozero;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.security.Principal;
@Controller
public class WebController {
 private final CountryRepository countries;private final EmissionRepository emissions;private final EmissionService service;
 public WebController(CountryRepository c,EmissionRepository e,EmissionService s){countries=c;emissions=e;service=s;}
 @ModelAttribute public void common(Model m){m.addAttribute("countries",countries.findAllByOrderByNameAsc());}
 @GetMapping("/") public String home(@RequestParam(defaultValue="DEU") String country,Model m){
  m.addAttribute("selected",country);m.addAttribute("country",countries.findById(country).orElse(null));
  m.addAttribute("latest",emissions.findFirstByCountryCodeOrderByYearDesc(country).orElse(null));
  m.addAttribute("history",emissions.findByCountryCodeOrderByYearDesc(country));return "index";
 }
 @GetMapping("/login") public String login(){return "login";}
 @GetMapping("/admin") public String admin(@RequestParam(defaultValue="DEU") String country,Model m){m.addAttribute("selected",country);m.addAttribute("records",emissions.findByCountryCodeOrderByYearDesc(country));return "admin";}
 @GetMapping("/admin/new") public String create(Model m){m.addAttribute("form",new EmissionForm());m.addAttribute("action","/admin/new");m.addAttribute("heading","Emissionswert hinzufügen");return "form";}
 @GetMapping("/admin/edit/{id}") public String edit(@PathVariable Long id,Model m){
  Emission e=emissions.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  EmissionForm f=new EmissionForm();f.setCountryCode(e.getCountry().getCode());f.setYear(e.getYear());f.setValue(e.getValue());f.setSource(e.getSource());f.setVersion(e.getVersion());
  m.addAttribute("form",f);m.addAttribute("action","/admin/edit/"+id);m.addAttribute("heading","Emissionswert korrigieren");return "form";
 }
 @PostMapping("/admin/new") public String add(@Valid @ModelAttribute("form") EmissionForm f,BindingResult b,Principal user,Model m,RedirectAttributes r){return persist(null,f,b,user,m,r);}
 @PostMapping("/admin/edit/{id}") public String update(@PathVariable Long id,@Valid @ModelAttribute("form") EmissionForm f,BindingResult b,Principal user,Model m,RedirectAttributes r){return persist(id,f,b,user,m,r);}
 private String persist(Long id,EmissionForm f,BindingResult b,Principal user,Model m,RedirectAttributes r){
  if(!b.hasErrors()) try{service.save(id,f,user.getName());r.addFlashAttribute("success","Der Datensatz wurde gespeichert.");r.addAttribute("country",f.getCountryCode());return "redirect:/admin";}
  catch(IllegalArgumentException ex){b.reject("rule",ex.getMessage());}
  catch(DataIntegrityViolationException | OptimisticLockingFailureException ex){b.reject("conflict","Speicherkonflikt. Bitte die Übersicht neu öffnen und den Datensatz prüfen.");}
  m.addAttribute("action",id==null?"/admin/new":"/admin/edit/"+id);m.addAttribute("heading",id==null?"Emissionswert hinzufügen":"Emissionswert korrigieren");return "form";
 }
}
