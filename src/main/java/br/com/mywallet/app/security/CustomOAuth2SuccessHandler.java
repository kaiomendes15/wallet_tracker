package br.com.mywallet.app.security;

import br.com.mywallet.app.domain.enums.UserRole;
import br.com.mywallet.app.domain.model.Usuario.AuthProvider;
import br.com.mywallet.app.domain.model.Usuario.Usuario;
import br.com.mywallet.app.domain.service.CategoriaService;
import br.com.mywallet.app.domain.service.TokenService;
import br.com.mywallet.app.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
// http://localhost:8080/login/oauth2/code/google
@Component
@RequiredArgsConstructor
public class CustomOAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UsuarioRepository usuarioRepository;
    private final TokenService tokenService; // Seu serviço que gera o JWT
    private final CategoriaService categoriaService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        // 1. Pegar os dados do usuário do Google
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String nome = oAuth2User.getAttribute("name");

        // 2. Verificar se existe ou Salvar novo
        Usuario usuario = usuarioRepository.findByEmail(email).orElseGet(() -> {
            Usuario novo = Usuario.builder()
                    .nome(nome)
                    .email(email)
                    .hashSenha(null) // Sem senha!
                    .provider(AuthProvider.GOOGLE)
                    .role(UserRole.USER) // Defina a role padrão
                    .build();


            Usuario novoUsuario =  usuarioRepository.save(novo);
            categoriaService.criarCategoriasPadrao(novoUsuario);
            return novoUsuario;
        });

        // 3. Gerar o SEU Token JWT (da MyWallet)
        String token = tokenService.generateToken(usuario);

        // 4. Redirecionar para o Front-end com o token
        // Em produção, isso seria a URL do seu Front (React/Angular)
        // Passamos o token via Query Param para o front capturar
        String targetUrl = "http://localhost:8080/home?token=" + token;

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
