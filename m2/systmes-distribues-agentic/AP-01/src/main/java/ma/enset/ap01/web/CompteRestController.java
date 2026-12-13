package ma.enset.ap01.web;

import ma.enset.ap01.dto.CompteRequestDTO;
import ma.enset.ap01.dto.CompteResponseDTO;
import ma.enset.ap01.services.CompteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CompteRestController {

    private final CompteService compteService;

    public CompteRestController(CompteService compteService) {
        this.compteService = compteService;
    }

    @GetMapping("/comptes")
    public List<CompteResponseDTO> getAllComptes() {
        return compteService.getAllComptes();
    }

    @GetMapping("/comptes/{id}")
    public CompteResponseDTO getCompte(@PathVariable Long id) {
        return compteService.getCompte(id);
    }

    @PostMapping("/comptes")
    public CompteResponseDTO saveCompte(@RequestBody CompteRequestDTO requestDTO) {
        return compteService.saveCompte(requestDTO);
    }

    @PutMapping("/comptes/{id}")
    public CompteResponseDTO updateCompte(@PathVariable Long id, @RequestBody CompteRequestDTO requestDTO) {
        return compteService.updateCompte(id, requestDTO);
    }

    @DeleteMapping("/comptes/{id}")
    public void deleteCompte(@PathVariable Long id) {
        compteService.deleteCompte(id);
    }
}