package cd.elshaddai.sysgs.auth.service; // Package de service d'authentification

import cd.elshaddai.sysgs.auth.dto.JwtResponse; // DTO de reponse JWT
import cd.elshaddai.sysgs.auth.dto.LoginRequest; // DTO de requête de connexion
import cd.elshaddai.sysgs.auth.dto.RefreshTokenRequest; // DTO de requête de rafraichissement

public interface AuthService { // Interface definissant les operations du service d'authentification

    JwtResponse login(LoginRequest loginRequest); // Methode de connexion d'un utilisateur

    JwtResponse refreshToken(RefreshTokenRequest refreshTokenRequest); // Methode pour rafraichir un jeton d'accès expire
} // Fin AuthService
