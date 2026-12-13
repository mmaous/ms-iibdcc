package ma.enset.ap01.entities;

import ma.enset.ap01.entities.TypeCompte;
import org.springframework.data.rest.core.config.Projection;

@Projection(types = Compte.class, name = "p1")
public interface CompteProjection {
    Long getId();
    Double getSolde();
    TypeCompte getType();
}