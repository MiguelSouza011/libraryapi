package com.miguelsouza.libraryapi.controller;

import com.miguelsouza.libraryapi.security.CustomAuthentication;
import com.miguelsouza.libraryapi.security.SecurityService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
@Hidden
public class LoginViewController {

    private final SecurityService securityService;

    @GetMapping("/")
    @ResponseBody
    public String paginaHome() {

        var usuario = securityService.obterUsuarioLogado();

        return "Olá, " + usuario.getLogin();
    }
}