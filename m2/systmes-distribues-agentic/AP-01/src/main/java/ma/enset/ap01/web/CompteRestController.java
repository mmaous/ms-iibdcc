package ma.enset.ap01.web;

import ma.enset.ap01.entities.Compte;
import ma.enset.ap01.repositories.CompteRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CompteRestController {

    private final CompteRepository compteRepository;

    public CompteRestController(CompteRepository compteRepository) {
        this.compteRepository = compteRepository;
    }

    @GetMapping("/comptes")
    public List<Compte> getAllComptes() {
        return compteRepository.findAll();
    }

    @GetMapping("/comptes/{id}")
    public Compte getCompte(@PathVariable Long id) {
        return compteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Compte not found"));
    }

    @PostMapping("/comptes")
    public Compte saveCompte(@RequestBody Compte compte) {
        return compteRepository.save(compte);
    }

    @PutMapping("/comptes/{id}")
    public Compte updateCompte(
            @PathVariable Long id,
            @RequestBody Compte compte) {

        Compte existingCompte = compteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Compte not found"));

        existingCompte.setSolde(compte.getSolde());
        existingCompte.setDateCreation(compte.getDateCreation());
        existingCompte.setType(compte.getType());

        return compteRepository.save(existingCompte);
    }

    @DeleteMapping("/comptes/{id}")
    public void deleteCompte(@PathVariable Long id) {
        compteRepository.deleteById(id);
    }
}
