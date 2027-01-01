package cd.elshaddai.sysgs.souscription.dtos.requests;

import cd.elshaddai.sysgs.souscription.enums.TypePieceIdentite;
import cd.elshaddai.sysgs.souscription.enums.TypeSouscripteur;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SouscripteurCreateRequest {

    @NotNull(message = "Le type de souscripteur est obligatoire")
    private TypeSouscripteur typeSouscripteur;

    // Personne Physique
    private String nom;
    private String postnom;
    private String prenom;
    private LocalDate dateNaissance;
    private String lieuNaissance;
    private TypePieceIdentite typePieceIdentite;
    private String numeroPieceIdentite;
    private String profession;

    // Personne Morale
    private String raisonSociale;
    private String formeJuridique;
    private String rccm;
    private String numeroImpot;
    private String representantLegal;
    private String fonctionRepresentant;

    // Coordonnées
    @NotBlank(message = "Le numéro de téléphone est obligatoire")
    @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Format de téléphone invalide")
    private String telephone;

    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "L'adresse physique est obligatoire")
    private String adresse;

    private List<AyantDroitDTO> ayantsDroit;
}

