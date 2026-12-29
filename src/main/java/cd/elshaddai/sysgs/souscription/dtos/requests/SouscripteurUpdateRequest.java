package cd.elshaddai.sysgs.souscription.dtos.requests;

import cd.elshaddai.sysgs.souscription.enums.TypePieceIdentite;
import cd.elshaddai.sysgs.souscription.enums.TypeSouscripteur;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SouscripteurUpdateRequest {

    @NotNull(message = "Le type de souscripteur est obligatoire")
    private TypeSouscripteur typeSouscripteur;

    // Personne Physique
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String nom;

    @Size(max = 100, message = "Le postnom ne doit pas dépasser 100 caractères")
    private String postnom;

    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères")
    private String prenom;

    private LocalDate dateNaissance;

    @Size(max = 120, message = "Le lieu de naissance ne doit pas dépasser 120 caractères")
    private String lieuNaissance;

    private TypePieceIdentite typePieceIdentite;

    @Size(max = 80, message = "Le numéro de pièce d'identité ne doit pas dépasser 80 caractères")
    private String numeroPieceIdentite;

    @Size(max = 120, message = "La profession ne doit pas dépasser 120 caractères")
    private String profession;

    // Personne Morale
    @Size(max = 180, message = "La raison sociale ne doit pas dépasser 180 caractères")
    private String raisonSociale;

    @Size(max = 80, message = "La forme juridique ne doit pas dépasser 80 caractères")
    private String formeJuridique;

    @Size(max = 80, message = "Le RCCM ne doit pas dépasser 80 caractères")
    private String rccm;

    @Size(max = 80, message = "Le numéro d'impôt ne doit pas dépasser 80 caractères")
    private String numeroImpot;

    @Size(max = 150, message = "Le représentant légal ne doit pas dépasser 150 caractères")
    private String representantLegal;

    @Size(max = 120, message = "La fonction du représentant ne doit pas dépasser 120 caractères")
    private String fonctionRepresentant;

    // Coordonnées (alignées sur SouscripteurCreateRequest et openapi_2.json)
    @NotBlank(message = "Le numéro de téléphone est obligatoire")
    @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Format de téléphone invalide")
    private String telephone;

    @Email(message = "Format d'email invalide")
    @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
    private String email;

    @NotBlank(message = "L'adresse physique est obligatoire")
    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    private String adresse;

    @Valid
    private List<AyantDroitDTO> ayantsDroit;
}