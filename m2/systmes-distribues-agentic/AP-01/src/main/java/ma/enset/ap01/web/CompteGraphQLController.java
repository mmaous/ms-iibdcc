package ma.enset.ap01.web;

import ma.enset.ap01.dto.CompteRequestDTO;
import ma.enset.ap01.dto.CompteResponseDTO;
import ma.enset.ap01.services.CompteService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class CompteGraphQLController {

  private final CompteService compteService;

  public CompteGraphQLController(CompteService compteService) {
    this.compteService = compteService;
  }

  @QueryMapping
  public List<CompteResponseDTO> comptesList() {
    return compteService.getAllComptes();
  }

  @QueryMapping
  public CompteResponseDTO compteById(@Argument Long id) {
    return compteService.getCompte(id);
  }

  @MutationMapping
  public CompteResponseDTO addCompte(@Argument CompteRequestDTO compte) {
    return compteService.saveCompte(compte);
  }

  @MutationMapping
  public CompteResponseDTO updateCompte(@Argument Long id, @Argument CompteRequestDTO compte) {
    return compteService.updateCompte(id, compte);
  }

  @MutationMapping
  public Boolean deleteCompte(@Argument Long id) {
    compteService.deleteCompte(id);
    return true;
  }
}