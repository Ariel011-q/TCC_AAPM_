package com.ianes.ianes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {
    @org.springframework.beans.factory.annotation.Autowired private com.ianes.ianes.service.FinanceiroService financeiro;
    @GetMapping("/Home/home")
    public String home(org.springframework.ui.Model model){
        financeiro.preencher(model);
        return "Home/home";
    }
    @GetMapping("/")
    public String index(){
        return "Home/index";
    }
}
