package com.miguelsouza.libraryapi.controller;

import com.miguelsouza.libraryapi.security.CustomAuthentication;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Hidden
@Controller
public class LoginViewController {


    @GetMapping("/")
    @ResponseBody
    public String paginaHome(Authentication authentication) {

        if (authentication instanceof CustomAuthentication customAuth) {
            return "Olá, " + customAuth.getUsuario().getLogin();
        }

        return "Olá, " + authentication.getName();
    }
}