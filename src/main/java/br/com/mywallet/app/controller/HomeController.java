package br.com.mywallet.app.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/home")
    public String home(@RequestParam("token") String token) {
        // Isso é só para teste! Em produção, o front-end pegaria isso.
        return "<h1>Login com Sucesso! 🚀</h1>" +
                "<p>Copie seu token abaixo e use no Postman:</p>" +
                "<br>" +
                "<textarea cols='100' rows='10'>" + token + "</textarea>";
    }
}
