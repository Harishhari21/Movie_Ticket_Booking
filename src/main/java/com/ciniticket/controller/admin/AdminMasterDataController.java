package com.ciniticket.controller.admin;

import com.ciniticket.entity.City;
import com.ciniticket.entity.Genre;
import com.ciniticket.entity.Language;
import com.ciniticket.service.CityService;
import com.ciniticket.service.MasterDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/master")
public class AdminMasterDataController {

    @Autowired
    private CityService cityService;

    @Autowired
    private MasterDataService masterDataService;

    @GetMapping("/cities")
    public String manageCities(Model model) {
        List<City> cities = cityService.getAllCities();
        model.addAttribute("cities", cities);
        return "admin/cities";
    }

    @PostMapping("/cities/add")
    public String addCity(@RequestParam("cityName") String cityName,
                          @RequestParam("stateName") String stateName,
                          RedirectAttributes redirectAttributes) {
        try {
            cityService.createCity(cityName, stateName);
            redirectAttributes.addFlashAttribute("successMessage", "City added successfully!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/master/cities";
    }

    @PostMapping("/cities/{id}/toggle")
    public String toggleCity(@PathVariable("id") Long cityId, RedirectAttributes redirectAttributes) {
        cityService.toggleCityStatus(cityId);
        redirectAttributes.addFlashAttribute("successMessage", "City status updated.");
        return "redirect:/admin/master/cities";
    }

    @GetMapping("/genres")
    public String manageGenres(Model model) {
        List<Genre> genres = masterDataService.getAllGenres();
        model.addAttribute("genres", genres);
        return "admin/genres";
    }

    @PostMapping("/genres/add")
    public String addGenre(@RequestParam("genreName") String genreName, RedirectAttributes redirectAttributes) {
        try {
            masterDataService.createGenre(genreName);
            redirectAttributes.addFlashAttribute("successMessage", "Genre added successfully!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/master/genres";
    }

    @GetMapping("/languages")
    public String manageLanguages(Model model) {
        List<Language> languages = masterDataService.getAllLanguages();
        model.addAttribute("languages", languages);
        return "admin/languages";
    }

    @PostMapping("/languages/add")
    public String addLanguage(@RequestParam("languageName") String languageName, RedirectAttributes redirectAttributes) {
        try {
            masterDataService.createLanguage(languageName);
            redirectAttributes.addFlashAttribute("successMessage", "Language added successfully!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/master/languages";
    }
}
