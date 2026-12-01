package com.ianes.ianes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EstoqueController {
    @GetMapping("/Estoque/estoque")
    public String estoque(){
        return "Estoque/estoque";
    }
}